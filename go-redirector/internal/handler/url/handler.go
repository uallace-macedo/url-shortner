package url

import (
	"github.com/gin-gonic/gin"
	"github.com/uallace-macedo/url-shortner/go-redirector/internal/config"
	"github.com/uallace-macedo/url-shortner/go-redirector/internal/services/analytics"
	"github.com/uallace-macedo/url-shortner/go-redirector/internal/services/click"
	"github.com/uallace-macedo/url-shortner/go-redirector/internal/services/url"
)

const (
	shortUrlParam = "shortUrl"
)

type urlHandler struct {
	api              *gin.Engine
	service          url.UrlService
	clickService     click.ClickService
	analyticsService analytics.AnalyticsService
}

func NewUrlHandler(api *gin.Engine, log *config.Logger, service url.UrlService, clickService click.ClickService, analyticsService analytics.AnalyticsService) *urlHandler {
	return &urlHandler{
		api:              api,
		service:          service,
		clickService:     clickService,
		analyticsService: analyticsService,
	}
}

func (h *urlHandler) RouteList(rateLimiter gin.HandlerFunc) {
	h.api.Use(rateLimiter)
	h.api.GET("/:"+shortUrlParam, h.redirect)
}
