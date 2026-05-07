package click

import (
	"github.com/gin-gonic/gin"
	"github.com/uallace-macedo/url-shortner/go-redirector/internal/repository/redis"
)

type (
	ClickService interface {
		RegisterClick(urlId int64, c *gin.Context)
	}

	clickService struct {
		rdb redis.RedisRepository
	}
)

func NewClickService(rdb redis.RedisRepository) *clickService {
	return &clickService{rdb: rdb}
}
