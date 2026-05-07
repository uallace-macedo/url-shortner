package analytics

import (
	"context"

	"github.com/uallace-macedo/url-shortner/go-redirector/internal/repository/postgres"
	"github.com/uallace-macedo/url-shortner/go-redirector/internal/repository/redis"
)

type (
	AnalyticsService interface {
		ProcessClickBatch(ctx context.Context) error
	}

	analyticsService struct {
		pdRepo postgres.PostgresRepository
		rdRepo redis.RedisRepository
	}
)

func NewAnalyticsService(pdRepo postgres.PostgresRepository, rdRepo redis.RedisRepository) *analyticsService {
	return &analyticsService{pdRepo: pdRepo, rdRepo: rdRepo}
}
