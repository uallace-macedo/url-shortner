package url

import (
	"github.com/jackc/pgx/v5/pgtype"
)

type Model struct {
	Id   string `json:"id" db:"id"`
	Url  string `json:"url" db:"url"`
	Slug string `json:"slug" db:"slug"`

	ClickCount    int         `json:"click_count" db:"click_count"`
	MaxClickCount pgtype.Int8 `json:"max_click_count" db:"max_click_count"`
}
