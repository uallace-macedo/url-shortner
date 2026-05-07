package worker

import (
	"context"
	"time"

	"github.com/uallace-macedo/url-shortner/go-redirector/internal/config"
	"github.com/uallace-macedo/url-shortner/go-redirector/internal/services/analytics"
)

func StartAnalyticsWorker(ctx context.Context, log *config.Logger, analyticsService analytics.AnalyticsService) {
	ticker := time.NewTicker(1 * time.Minute)
	defer ticker.Stop()

	for {
		select {
		case <-ctx.Done():
			return
		case <-ticker.C:
			err := analyticsService.ProcessClickBatch(ctx)
			if err != nil {
				log.Errorf("error while processing click batch: %v", err)
			}
		}
	}
}
