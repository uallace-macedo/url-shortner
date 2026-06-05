package cache

import (
	"context"
	"time"

	"github.com/redis/go-redis/v9"
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/infra/config"
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/infra/logger"
)

func Connect(config *config.Cache, log *logger.Logger) *redis.Client {
	redis.SetLogger(silentLogger{})
	rdb := redis.NewClient(&redis.Options{
		Addr:       config.Url,
		Password:   config.Password,
		DB:         0,
		MaxRetries: -1,
	})

	var err error
	for range 5 {
		err = rdb.Ping(context.Background()).Err()
		if err == nil {
			break
		}

		log.Infof("trying to connect to cache...")
		time.Sleep(1 * time.Second)
	}

	if err != nil {
		log.Errorf("could not connect to cache after 5 attempts: %s", err.Error())
	}

	return rdb
}
