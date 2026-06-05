package database

import (
	"context"
	"time"

	"github.com/jackc/pgx/v5/pgxpool"
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/infra/logger"
)

func Connect(url string, log *logger.Logger) *pgxpool.Pool {
	conn, _ := pgxpool.New(context.Background(), url)

	var err error
	for range 5 {
		err = conn.Ping(context.Background())
		if err == nil {
			break
		}

		log.Info("trying to connect to db...")
		time.Sleep(1 * time.Second)
	}

	if err != nil {
		log.FatalErrorf("could not connect to db after 5 tries: %s", err.Error())
	}

	return conn
}
