package server

import (
	"github.com/gin-gonic/gin"
	"github.com/jackc/pgx/v5/pgxpool"
	"github.com/redis/go-redis/v9"
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/infra/config"
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/infra/logger"
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/modules/click"
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/modules/url/handler"
)

type container struct {
	config    *config.Config
	logger    *logger.Logger
	db        *pgxpool.Pool
	cache     *redis.Client
	clickChan chan click.Model
}

func BuildContainer(config *config.Config, logger *logger.Logger, db *pgxpool.Pool, cache *redis.Client, clickChan chan click.Model) *container {
	return &container{
		config:    config,
		logger:    logger,
		db:        db,
		cache:     cache,
		clickChan: clickChan,
	}
}

func (c *container) RegisterRoutes(server *gin.Engine) {
	handler.New(server, c.logger, c.db, c.cache, c.clickChan).RegisterRoutes()
}
