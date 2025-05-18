package internal

import (
	pb "auth/api"
	"context"

	"golang.org/x/crypto/bcrypt"
	"google.golang.org/grpc/codes"
	"google.golang.org/grpc/status"
)

type AuthService struct {
	pb.UnimplementedAuthServiceServer
	Repo *Repo
	JWT  *JWT
}

func NewAuthService(repo *Repo, jwt *JWT) *AuthService {
	return &AuthService{
		Repo: repo,
		JWT:  jwt,
	}
}

func (s *AuthService) Register(ctx context.Context, req *pb.RegisterRequest) (*pb.RegisterResponse, error) {
	if req.Username == "" || req.Password == "" {
		return &pb.RegisterResponse{Id: -1}, status.Error(codes.InvalidArgument, "username and password are required")
	}

	existingUser, err := s.Repo.getUserByLogin(ctx, req.Username)
	if err == nil && existingUser != nil {
		return nil, status.Error(codes.AlreadyExists, "username already exists")
	}

	hashedPassword, err := bcrypt.GenerateFromPassword([]byte(req.Password), bcrypt.DefaultCost)
	if err != nil {
		return &pb.RegisterResponse{Id: -1}, status.Error(codes.Internal, "failed to hash password")
	}

	err = s.Repo.Register(ctx, req.Username, string(hashedPassword), "user")
	if err != nil {
		return &pb.RegisterResponse{Id: -1}, err
	}

	// Можно вернуть ID, если нужно (например, через SELECT id FROM users WHERE username = $1)
	return &pb.RegisterResponse{Id: 0}, nil
}

func (s *AuthService) Login(ctx context.Context, req *pb.LoginRequest) (*pb.LoginResponse, error) {
	if req.Username == "" || req.Password == "" {
		return nil, status.Error(codes.InvalidArgument, "username and password are required")
	}
	user, err := s.Repo.getUserByLogin(ctx, req.Username)
	if err != nil {
		return nil, status.Error(codes.NotFound, "user not found")
	}
	if err := bcrypt.CompareHashAndPassword([]byte(user.PasswordHash), []byte(req.Password)); err != nil {
		return nil, status.Error(codes.Unauthenticated, "invalid password")
	}

	token, err := s.JWT.GenerateToken(user.ID, user.Username, user.Role)
	if err != nil {
		return nil, status.Error(codes.Internal, "failed to generate token")
	}
	return &pb.LoginResponse{
		Token: token,
	}, nil
}

func (s *AuthService) ValidateToken(ctx context.Context, req *pb.ValidateTokenRequest) (*pb.ValidateTokenResponse, error) {
	claims, err := s.JWT.ValidateToken(req.Token)
	if err != nil {
		return &pb.ValidateTokenResponse{Valid: false}, status.Error(codes.Unauthenticated, "invalid token")
	}
	return &pb.ValidateTokenResponse{
		Id:       claims.UserID,
		Username: claims.Login,
		Role:     claims.Role,
		Valid:    true,
	}, nil
}

func (s *AuthService) AddAdmin(ctx context.Context, req *pb.AddAdminRequest) (*pb.AddAdminResponse, error) {
	claims, err := s.JWT.ValidateToken(req.Token)
	if err != nil {
		return &pb.AddAdminResponse{Success: false}, status.Error(codes.Unauthenticated, "invalid token")
	}
	if claims.Role != "admin" {
		return &pb.AddAdminResponse{Success: false}, status.Error(codes.PermissionDenied, "only admin can add admins")
	}

	if err := s.Repo.updateUserRole(ctx, req.Id, "admin"); err != nil {
		return &pb.AddAdminResponse{Success: false}, status.Error(codes.Internal, "failed to add admin")
	}
	return &pb.AddAdminResponse{
		Success: true,
	}, nil
}
