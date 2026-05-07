package redis

import (
	"context"
)

func (r *redisRepository) GetAndClearQueue(ctx context.Context, key string) ([]string, error) {
	data, err := r.rc.LRange(ctx, key, 0, -1).Result()
	if err != nil {
		return nil, err
	}

	if len(data) > 0 {
		r.rc.Del(ctx, key)
	}

	return data, nil
}
