package handler

import (
	"github.com/gin-gonic/gin"
	"github.com/jackc/pgx/v5/pgxpool"
	"github.com/redis/go-redis/v9"
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/infra/logger"
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/modules/click"
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/modules/url/repository"
)

type handler struct {
	server             *gin.Engine
	logger             *logger.Logger
	databaseRepository *repository.DatabaseRepository
	cacheRepository    *repository.CacheRepository
	clickChan          chan click.Model
}

func New(server *gin.Engine, logger *logger.Logger, db *pgxpool.Pool, cache *redis.Client, clickChan chan click.Model) *handler {
	databaseRepository := repository.NewDatabaseRepository(logger, db)
	cacheClient := repository.NewCacheRepository(logger, cache)

	return &handler{
		server:             server,
		logger:             logger,
		databaseRepository: databaseRepository,
		cacheRepository:    cacheClient,
		clickChan:          clickChan,
	}
}

func (h *handler) RegisterRoutes() {
	h.server.GET("/:slug", h.handleGet)
}
