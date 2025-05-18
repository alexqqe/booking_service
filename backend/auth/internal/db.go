package internal

import (
	"context"
	"log"

	"github.com/jackc/pgx/v5/pgxpool"
	"golang.org/x/crypto/bcrypt"
)

type Repo struct {
	Pool *pgxpool.Pool
}
type User struct {
	ID           int64
	Username     string
	PasswordHash string
	Role         string
}

func CreatePool(url string) (*Repo, error) {
	pool, err := pgxpool.New(context.Background(), url)
	if err != nil {
		return nil, err
	}

	if err := pool.Ping(context.Background()); err != nil {
		return nil, err
	}

	query := `CREATE TABLE IF NOT EXISTS users (
    id SERIAL PRIMARY KEY,
	username VARCHAR(255) NOT NULL,
	password_hash VARCHAR(255) NOT NULL,
	role VARCHAR(255) NOT NULL
	);`

	_, err = pool.Exec(context.Background(), query)
	if err != nil {
		return nil, err
	}

	return &Repo{Pool: pool}, nil
}

func (repo Repo) initAdmin(username, password string) error {
	hashedPassword, err := bcrypt.GenerateFromPassword([]byte(password), bcrypt.DefaultCost)
	if err != nil {
		return err
	}
	querty := `
	INSERT INTO users (username, password_hash, role)
	VALUES ($1, $2, $3)
	`
	_, err = repo.Pool.Exec(context.Background(), querty, username, hashedPassword, "admin")
	if err != nil {
		return err
	}
	return nil
}

func (repo Repo) closePool() {
	repo.Pool.Close()
}

func (repo Repo) Register(ctx context.Context, username, passwordHash, role string) error {
	query := `INSERT INTO users (username, password_hash, role) VALUES ($1, $2, $3)`
	_, err := repo.Pool.Exec(ctx, query, username, passwordHash, role)
	if err != nil {
		return err
	}
	log.Printf("User %s registered successfully", username)
	return nil
}
func (repo Repo) GetUserById(ctx context.Context, id int64) (*User, error) {
	query := `SELECT id, username, password_hash, role FROM users WHERE id = $1`
	row := repo.Pool.QueryRow(ctx, query, id)
	var user User
	err := row.Scan(&user.ID, &user.Username, &user.PasswordHash, &user.Role)
	if err != nil {
		return nil, err
	}
	return &User{
		ID:           user.ID,
		Username:     user.Username,
		PasswordHash: user.PasswordHash,
		Role:         user.Role,
	}, nil
}

func (repo Repo) updateUserRole(ctx context.Context, id int64, role string) error {
	query := `UPDATE users SET role = $1 WHERE id = $2`
	_, err := repo.Pool.Exec(ctx, query, role, id)
	if err != nil {
		return err
	}
	return nil
}

func (repo Repo) getUserByLogin(ctx context.Context, login string) (*User, error) {
	query := `SELECT id, username, password_hash, role FROM users WHERE username = $1`
	row := repo.Pool.QueryRow(ctx, query, login)
	var user User
	err := row.Scan(&user.ID, &user.Username, &user.PasswordHash, &user.Role)
	if err != nil {
		return nil, err
	}
	return &User{
		ID:           user.ID,
		Username:     user.Username,
		PasswordHash: user.PasswordHash,
		Role:         user.Role,
	}, nil
}
