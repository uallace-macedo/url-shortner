package repository

import (
	"context"
	"database/sql"
	"errors"

	"github.com/jackc/pgx/v5/pgxpool"
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/infra/logger"
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/modules/url"
)

type DatabaseRepository struct {
	logger *logger.Logger
	db     *pgxpool.Pool
}

func NewDatabaseRepository(logger *logger.Logger, db *pgxpool.Pool) *DatabaseRepository {
	return &DatabaseRepository{
		logger: logger,
		db:     db,
	}
}

func (d *DatabaseRepository) GetBySlug(ctx context.Context, slug string) *url.Model {
	query := `
		SELECT
			id, url, slug, click_count, max_click_count
	 	FROM urls
		WHERE slug = $1
	`

	var found url.Model
	err := d.db.QueryRow(ctx, query, slug).Scan(
		&found.Id,
		&found.Url,
		&found.Slug,
		&found.ClickCount,
		&found.MaxClickCount,
	)

	if err != nil {
		if errors.Is(err, sql.ErrNoRows) {
			d.logger.Infof("url not found on database: %s", slug)
			return nil
		}
	}

	return &found
}
