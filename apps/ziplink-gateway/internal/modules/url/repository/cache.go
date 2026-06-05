package repository

import (
	"context"
	"strconv"
	"time"

	"github.com/jackc/pgx/v5/pgtype"
	"github.com/redis/go-redis/v9"
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/infra/logger"
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/modules/url"
)

type CacheRepository struct {
	logger *logger.Logger
	client *redis.Client
}

const (
	EXPIRES = 20
)

func NewCacheRepository(logger *logger.Logger, client *redis.Client) *CacheRepository {
	return &CacheRepository{
		logger: logger,
		client: client,
	}
}

// slug { url, clickCount, maxClickCount, count }
func (c *CacheRepository) AddToCache(ctx context.Context, data *url.Model) {
	urlData := map[string]any{
		"url":           data.Url,
		"clickCount":    strconv.Itoa(data.ClickCount),
		"maxClickCount": strconv.Itoa(int(data.MaxClickCount.Int64)),
		"count":         strconv.Itoa(1),
	}

	err := c.client.HSet(ctx, data.Slug, urlData).Err()
	if err != nil {
		c.logger.Infof("could not add %s key to cache", data.Slug)
	} else {
		c.client.Expire(ctx, data.Slug, (EXPIRES * time.Second))
	}
}

func (c *CacheRepository) GetBySlug(ctx context.Context, slug string) *url.Model {
	var url url.Model

	data, err := c.client.HGetAll(ctx, slug).Result()
	if err != nil || len(data) == 0 {
		c.logger.Infof("could not find key %s on cache", slug)
		return nil
	}

	url.Slug = slug
	url.Url = data["slug"]

	if data["maxClickCount"] != "nil" {
		intClick, _ := strconv.Atoi(data["clickCount"])
		intMax, _ := strconv.Atoi(data["maxClickCount"])

		url.ClickCount = intClick
		url.MaxClickCount = pgtype.Int8{Valid: true, Int64: int64(intMax)}
	}

	c.handleCache(ctx, slug)
	return &url
}

func (c *CacheRepository) handleCache(ctx context.Context, slug string) {
	err := c.client.HIncrBy(ctx, slug, "clickCount", 1).Err()
	if err != nil {
		c.logger.Errorf("could not increase %s clickCount field", slug)
	}

	val, err := c.client.HIncrBy(ctx, slug, "count", 1).Result()
	if err != nil {
		c.logger.Errorf("could not increase %s count field", slug)
	}

	if val >= 5 {
		c.client.Expire(ctx, slug, (EXPIRES * 2 * time.Second))
		c.client.HSet(ctx, slug, "count", 0)
	}
}
