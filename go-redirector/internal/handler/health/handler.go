package health

import "github.com/gin-gonic/gin"

type healthHandler struct {
	api *gin.Engine
}

func NewUrlHandler(api *gin.Engine) *healthHandler {
	return &healthHandler{api: api}
}

func (h *healthHandler) RouteList(rateLimiter gin.HandlerFunc) {
	h.api.Use(rateLimiter)
	h.api.GET("/api/v1/health", h.health)
}
