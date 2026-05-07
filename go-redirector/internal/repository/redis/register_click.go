package redis

import (
	"context"
	"encoding/json"
	"log"
	"strconv"

	"github.com/go-redis/redis/v8"
	"github.com/uallace-macedo/url-shortner/go-redirector/internal/model"
)

func (r *redisRepository) RegisterClick(ctx context.Context, clickModel *model.ClickModel) error {
	client := r.rc
	registerAnalyticsClick(ctx, client, clickModel.ID)

	data, err := json.Marshal(clickModel)
	if err != nil {
		log.Printf("could not parse clickModel: %v\n", err)
		return err
	}

	registerAnalyticsClickInfo(ctx, client, data)
	return nil
}

func registerAnalyticsClick(ctx context.Context, client *redis.Client, id int64) {
	key := "analytics:click:" + strconv.Itoa(int(id))
	client.Incr(ctx, key)
}

func registerAnalyticsClickInfo(ctx context.Context, client *redis.Client, jsonData []byte) {
	key := "analytics:queue"
	client.LPush(ctx, key, jsonData)
}
