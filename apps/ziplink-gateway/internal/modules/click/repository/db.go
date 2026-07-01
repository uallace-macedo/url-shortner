package repository

import (
	"context"

	"github.com/jackc/pgx/v5"
	"github.com/jackc/pgx/v5/pgxpool"
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/infra/logger"
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/modules/click"
)

type Repository struct {
	logger *logger.Logger
	db     *pgxpool.Pool
}

func NewRepository(logger *logger.Logger, db *pgxpool.Pool) *Repository {
	return &Repository{
		logger: logger,
		db:     db,
	}
}

func (d *Repository) SaveClicksBatch(ctx context.Context, clicks []click.Model) error {
	if len(clicks) == 0 {
		return nil
	}

	tx, err := d.db.Begin(ctx)
	if err != nil {
		return err
	}

	defer tx.Rollback(ctx)

	rows := [][]any{}
	for _, c := range clicks {
		rows = append(rows, []any{c.URLID, c.Referrer, c.Country, c.CreatedAt})
	}

	_, err = tx.CopyFrom(
		ctx,
		pgx.Identifier{"clicks"},
		[]string{"url_id", "referrer", "country", "created_at"},
		pgx.CopyFromRows(rows),
	)

	if err != nil {
		d.logger.Errorf("Error on clicks batch insert: %+v", err)
		return err
	}

	for _, c := range clicks {
		_, err = tx.Exec(ctx, "UPDATE urls SET click_count = click_count + 1 WHERE id = $1", c.URLID)
		if err != nil {
			d.logger.Errorf("Could not update clicks count from %s: %+v", c.URLID, err)
			return err
		}
	}

	return tx.Commit(ctx)
}
