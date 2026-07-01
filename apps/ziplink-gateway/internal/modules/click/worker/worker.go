package worker

import (
	"context"
	"time"

	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/infra/logger"
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/modules/click"
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/modules/click/repository"
)

type ClickWorker struct {
	logger *logger.Logger
	db     *repository.Repository
	ch     chan click.Model
	batch  []click.Model
	size   int
}

func NewClickWorker(log *logger.Logger, db *repository.Repository, ch chan click.Model, size int) *ClickWorker {
	return &ClickWorker{
		logger: log,
		db:     db,
		ch:     ch,
		batch:  make([]click.Model, 0, size),
		size:   size,
	}
}

func (w *ClickWorker) Start(ctx context.Context, interval time.Duration) {
	ticker := time.NewTicker(interval)
	defer ticker.Stop()

	w.logger.Info("Clicks worker initialized")

	for {
		select {
		case <-ctx.Done():
			w.flush()
			return

		case c := <-w.ch:
			w.batch = append(w.batch, c)
			if len(w.batch) >= w.size {
				w.flush()
				ticker.Reset(interval)
			}

		case <-ticker.C:
			if len(w.batch) > 0 {
				w.flush()
			}
		}
	}
}

func (w *ClickWorker) flush() {
	w.logger.Infof("Flushing %d clicks batch", len(w.batch))

	ctx, cancel := context.WithTimeout(context.Background(), 5*time.Second)
	defer cancel()

	err := w.db.SaveClicksBatch(ctx, w.batch)
	if err != nil {
		w.logger.Errorf("Could not batch save clicks: %+v", err)
	}

	w.batch = w.batch[:0]
}
