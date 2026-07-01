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
	maxClicks := 0
	if data.MaxClickCount.Valid {
		maxClicks = int(data.MaxClickCount.Int64)
	}

	urlData := map[string]any{
		"id":            data.Id,
		"url":           data.Url,
		"clickCount":    strconv.Itoa(data.ClickCount),
		"maxClickCount": strconv.Itoa(maxClicks),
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
	var urlModel url.Model

	data, err := c.client.HGetAll(ctx, slug).Result()
	if err != nil || len(data) == 0 {
		c.logger.Infof("could not find key %s on cache", slug)
		return nil
	}

	urlModel.Slug = slug
	urlModel.Url = data["url"]
	urlModel.Id = data["id"]

	intClick, _ := strconv.Atoi(data["clickCount"])
	intMax, _ := strconv.Atoi(data["maxClickCount"])

	if data["maxClickCount"] != "" && intMax > 0 {
		urlModel.MaxClickCount = pgtype.Int8{Valid: true, Int64: int64(intMax)}
	} else {
		urlModel.MaxClickCount = pgtype.Int8{Valid: false, Int64: 0}
	}

	c.handleCache(ctx, slug)
	urlModel.ClickCount = intClick + 1

	return &urlModel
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
