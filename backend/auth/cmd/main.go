package main

import (
	"auth/internal"
	"log"
)

func main() {
	server, err := internal.NewServer()
	if err != nil {
		log.Fatalf("failed to create server: %v", err)
	}
	if err := server.Start(); err != nil {
		log.Fatalf("server problem: %v", err)
	}
}
