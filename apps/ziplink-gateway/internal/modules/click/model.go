package click

import "time"

type Model struct {
	URLID     string
	Referrer  string
	Country   string
	CreatedAt time.Time
}
