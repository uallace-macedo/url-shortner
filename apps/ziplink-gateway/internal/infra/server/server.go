package server

import (
	"time"

	"github.com/gin-contrib/cors"
	"github.com/gin-gonic/gin"
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/infra/cache"
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/infra/config"
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/infra/database"
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/infra/logger"
)

type server struct {
	config    *config.Config
	logger    *logger.Logger
	container *container
}

func Build() *server {
	config := config.New()
	logger := logger.New()

	db := database.Connect(config.Database.Url, logger)
	cache := cache.Connect(config.Cache, logger)

	container := BuildContainer(config, logger, db, cache)
	return &server{
		config:    config,
		logger:    logger,
		container: container,
	}
}

func (s *server) Start() {
	sv := gin.New()

	sv.Use(cors.New(cors.Config{
		AllowOrigins: []string{"*"},
		AllowMethods: []string{"GET"},
		AllowHeaders: []string{"Origin"},
		MaxAge:       5 * time.Hour,
	}))

	s.container.RegisterRoutes(sv)
	s.logger.Info("server built successfully!")
	sv.Run(":" + s.config.API.Port)
}
