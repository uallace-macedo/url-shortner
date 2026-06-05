package handler

import (
	"net/http"

	"github.com/gin-gonic/gin"
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/modules/url"
)

func (h *handler) handleGet(c *gin.Context) {
	slug := c.Param("slug")

	var url *url.Model
	if url = h.cacheRepository.GetBySlug(c, slug); url == nil {
		if url = h.databaseRepository.GetBySlug(c, slug); url == nil {
			c.AbortWithStatus(http.StatusNotFound)
			return
		}

		h.cacheRepository.AddToCache(c, url)
	}

	if url.MaxClickCount.Valid && url.ClickCount >= int(url.MaxClickCount.Int64) {
		c.AbortWithStatus(http.StatusLocked)
		return
	}

	c.Redirect(http.StatusFound, url.Url)
}
