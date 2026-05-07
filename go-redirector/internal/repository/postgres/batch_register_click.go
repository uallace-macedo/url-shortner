package postgres

import (
	"context"

	"github.com/uallace-macedo/url-shortner/go-redirector/internal/model"
)

func (r *postgresRepository) BatchInsertClick(ctx context.Context, clicks []model.ClickModel, counts map[int64]int) error {
	tx, err := r.db.Beginx()
	if err != nil {
		return err
	}

	defer tx.Rollback()

	queryInsert := `
		INSERT INTO clicks (clicked_at, country, ip_address, referrer, url_id)
        VALUES (:clicked_at, :country, :ip_address, :referrer, :url_id)
	`
	if _, err := tx.NamedExecContext(ctx, queryInsert, clicks); err != nil {
		return err
	}

	queryUpdate := `UPDATE urls SET click_count = click_count + $1 WHERE id = $2`
	for urlID, total := range counts {
		if _, err := tx.ExecContext(ctx, queryUpdate, total, urlID); err != nil {
			return err
		}
	}

	return tx.Commit()
}
