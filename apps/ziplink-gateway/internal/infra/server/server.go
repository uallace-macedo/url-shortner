package server

import (
	"context"
	"time"

	"github.com/gin-contrib/cors"
	"github.com/gin-gonic/gin"
	"github.com/jackc/pgx/v5/pgxpool"
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/infra/cache"
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/infra/config"
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/infra/database"
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/infra/logger"
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/modules/click"
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/modules/click/repository"
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/modules/click/worker"
)

type server struct {
	config    *config.Config
	logger    *logger.Logger
	container *container
	db        *pgxpool.Pool
	clickChan chan click.Model
}

func Build() *server {
	config := config.New()
	logger := logger.New()

	db := database.Connect(config.Database.Url, logger)
	cache := cache.Connect(config.Cache, logger)

	clickQueue := make(chan click.Model, 1000)
	container := BuildContainer(config, logger, db, cache, clickQueue)

	return &server{
		config:    config,
		logger:    logger,
		container: container,
		db:        db,
		clickChan: clickQueue,
	}
}

func (s *server) Start() {
	ctx, cancel := context.WithCancel(context.Background())
	defer cancel()

	sv := gin.New()

	sv.Use(cors.New(cors.Config{
		AllowOrigins: []string{"*"},
		AllowMethods: []string{"GET"},
		AllowHeaders: []string{"Origin"},
		MaxAge:       5 * time.Hour,
	}))

	s.runWorkers(ctx)
	s.container.RegisterRoutes(sv)
	s.logger.Info("server built successfully!")
	sv.Run(":" + s.config.API.Port)
}

func (s *server) runWorkers(ctx context.Context) {
	clickRepository := repository.NewRepository(s.logger, s.db)
	clickWorker := worker.NewClickWorker(s.logger, clickRepository, s.clickChan, 1000)

	go clickWorker.Start(ctx, 1*time.Second)
}
