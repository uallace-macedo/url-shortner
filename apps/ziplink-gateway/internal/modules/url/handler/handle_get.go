package handler

import (
	"net/http"
	"time"

	"github.com/gin-gonic/gin"
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/modules/click"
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
		c.Header("Cache-Control", "no-store, no-cache, must-revalidate, proxy-revalidate")
		c.Header("Pragma", "no-cache")
		c.Header("Expires", "0")

		c.AbortWithStatus(http.StatusForbidden)
		return
	}

	referrer := c.Request.Referer()
	if referrer == "" {
		referrer = "Direct"
	}

	cl := click.Model{
		URLID:     url.Id,
		Referrer:  referrer,
		Country:   "Unknown",
		CreatedAt: time.Now(),
	}

	select {
	case h.clickChan <- cl:
	default:
		h.logger.Warning("queue is full.")
	}

	c.Redirect(http.StatusFound, url.Url)
}
