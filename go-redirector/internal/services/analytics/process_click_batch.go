package analytics

import (
	"context"
	"encoding/json"

	"github.com/uallace-macedo/url-shortner/go-redirector/internal/model"
)

func (s *analyticsService) ProcessClickBatch(ctx context.Context) error {
	if err := s.insertClickBatch(ctx); err != nil {
		return err
	}

	return nil
}

func (s *analyticsService) insertClickBatch(ctx context.Context) error {
	raw, err := s.rdRepo.GetAndClearQueue(ctx, "analytics:queue")
	if err != nil {
		return err
	}

	if len(raw) == 0 {
		return nil
	}

	var clicks []model.ClickModel
	counts := make(map[int64]int)

	for _, r := range raw {
		var c model.ClickModel
		if err := json.Unmarshal([]byte(r), &c); err != nil {
			continue
		}

		clicks = append(clicks, c)
		counts[c.UrlId]++
	}

	return s.pdRepo.BatchInsertClick(ctx, clicks, counts)
}
