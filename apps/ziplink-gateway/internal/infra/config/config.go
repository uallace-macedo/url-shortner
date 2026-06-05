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

	database := &Database{
		user:     os.Getenv("POSTGRES_USER"),
		password: os.Getenv("POSTGRES_PASSWORD"),
		db:       os.Getenv("POSTGRES_DB"),
		port:     os.Getenv("POSTGRES_PORT"),
	}

	cache := &Cache{
		Password: os.Getenv("REDIS_PASSWORD"),
		host:     os.Getenv("REDIS_HOST"),
		port:     os.Getenv("REDIS_PORT"),
	}

	cache.Url = fmt.Sprintf("%s:%s", cache.host, cache.port)

	database.Url = fmt.Sprintf(
		"postgres://%s:%s@localhost:%s/%s",
		database.user,
		database.password,
		database.port,
		database.db,
	)

	return &Config{
		API:      api,
		Database: database,
		Cache:    cache,
	}
}
