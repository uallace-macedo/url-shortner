package config

import (
	"fmt"
	"os"

	"github.com/joho/godotenv"
)

func init() {
	godotenv.Load()
}

type (
	API struct {
		Port string
	}

	Database struct {
		Url string

		user     string
		password string
		db       string
		host     string // <-- Adicionado o campo host
		port     string
	}

	Cache struct {
		Url      string
		Password string

		host string
		port string
	}

	Config struct {
		API      *API
		Database *Database
		Cache    *Cache
	}
)

func New() *Config {
	api := &API{
		Port: os.Getenv("GATEWAY_PORT"),
	}

	dbHost := os.Getenv("DB_HOST")
	if dbHost == "" {
		dbHost = "localhost"
	}

	dbPort := os.Getenv("DB_PORT")
	if dbPort == "" {
		dbPort = "5432"
	}

	database := &Database{
		user:     os.Getenv("POSTGRES_USER"),
		password: os.Getenv("POSTGRES_PASSWORD"),
		db:       os.Getenv("POSTGRES_DB"),
		host:     dbHost,
		port:     dbPort,
	}

	cache := &Cache{
		Password: os.Getenv("REDIS_PASSWORD"),
		host:     os.Getenv("REDIS_HOST"),
		port:     os.Getenv("REDIS_PORT"),
	}

	cache.Url = fmt.Sprintf("%s:%s", cache.host, cache.port)

	database.Url = fmt.Sprintf(
		"postgres://%s:%s@%s:%s/%s",
		database.user,
		database.password,
		database.host,
		database.port,
		database.db,
	)

	return &Config{
		API:      api,
		Database: database,
		Cache:    cache,
	}
}
