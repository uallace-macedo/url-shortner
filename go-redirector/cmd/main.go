package main

import (
	"context"
	"time"

	"github.com/gin-gonic/gin"
	"github.com/uallace-macedo/url-shortner/go-redirector/internal/config"
	urlHandl "github.com/uallace-macedo/url-shortner/go-redirector/internal/handler/url"
	"github.com/uallace-macedo/url-shortner/go-redirector/internal/middleware"
	pgRepo "github.com/uallace-macedo/url-shortner/go-redirector/internal/repository/postgres"
	rdRepo "github.com/uallace-macedo/url-shortner/go-redirector/internal/repository/redis"
	analyticsServ "github.com/uallace-macedo/url-shortner/go-redirector/internal/services/analytics"
	clickServ "github.com/uallace-macedo/url-shortner/go-redirector/internal/services/click"
	urlServ "github.com/uallace-macedo/url-shortner/go-redirector/internal/services/url"
	"github.com/uallace-macedo/url-shortner/go-redirector/internal/worker"

	health "github.com/uallace-macedo/url-shortner/go-redirector/internal/handler/health"
)

func main() {
	logger := config.NewLogger("")
	cfg := config.Load()

	pgDb, rDb := cfg.GetDatabases(*logger)

	pgRepo := pgRepo.NewPostgresRepository(pgDb)
	rdRepo := rdRepo.NewRedisRepository(rDb)

	urlServ := urlServ.NewUrlService(pgRepo, rdRepo, rDb)
	clickServ := clickServ.NewClickService(rdRepo)
	analyticsServ := analyticsServ.NewAnalyticsService(pgRepo, rdRepo)

	rateLimiter := middleware.NewRateLimiter(
		&middleware.RateLimiter{
			Client: rDb,
			Limit:  3,
			Window: 10 * time.Second,
		},
	)

	gin.SetMode(gin.DebugMode)
	r := gin.Default()

	healthHandler := health.NewUrlHandler(r)
	healthHandler.RouteList(rateLimiter)

	urlHandl := urlHandl.NewUrlHandler(r, logger, urlServ, clickServ, analyticsServ)
	urlHandl.RouteList(rateLimiter)

	go worker.StartAnalyticsWorker(context.Background(), logger, analyticsServ)
	logger.Info("analytics worker started")
	r.Run(":" + cfg.APIPort)
}
