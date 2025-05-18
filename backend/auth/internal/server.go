package internal

import (
	"fmt"
	"net"
	"os"
	"os/signal"
	"syscall"

	pb "auth/api"

	"google.golang.org/grpc"
)

type Server struct {
	Repo       *Repo
	grpcServer *grpc.Server
	listener   net.Listener
}

func NewServer() (*Server, error) {
	repo, err := CreatePool(os.Getenv("DB_PATH"))
	if err != nil {
		return nil, fmt.Errorf("failed to create database pool: %w", err)
	}
	jwt, err := NewJWT()
	if err != nil {
		return nil, fmt.Errorf("failed to create JWT: %w", err)
	}
	authService := NewAuthService(repo, jwt)
	grpcServer := grpc.NewServer()
	pb.RegisterAuthServiceServer(grpcServer, authService)
	listener, err := net.Listen("tcp", os.Getenv("AUTH_PORT"))
	if err != nil {
		panic(err)
	}

	if err := repo.initAdmin(os.Getenv("ADMIN_LOGIN"), os.Getenv("ADMIN_PASSWORD")); err != nil {
		return nil, fmt.Errorf("failed to create admin: %w", err)
	}

	return &Server{
		Repo:       repo,
		grpcServer: grpcServer,
		listener:   listener,
	}, nil
}

func (s *Server) Start() error {
	serverErr := make(chan error, 1)

	go func() {
		fmt.Println("Starting server on port", os.Getenv("AUTH_PORT"))
		if err := s.grpcServer.Serve(s.listener); err != nil {
			serverErr <- err
		}
	}()

	sigChan := make(chan os.Signal, 1)
	signal.Notify(sigChan, syscall.SIGINT, syscall.SIGTERM)

	select {
	case sig := <-sigChan:
		fmt.Printf("Received signal %v, initiating graceful shutdown...\n", sig)
		s.Repo.closePool()
		s.grpcServer.GracefulStop()
		fmt.Println("Server gracefully stopped")
		return nil
	case err := <-serverErr:
		return fmt.Errorf("server error: %w", err)
	}
}
