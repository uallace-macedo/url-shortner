CREATE TABLE urls (
    id UUID PRIMARY KEY,
    url TEXT NOT NULL,
    slug VARCHAR(6) NOT NULL UNIQUE,
    click_count INT NOT NULL DEFAULT 0,
    max_click_count INT,
    created_at TIMESTAMPTZ,
    last_clicked_at TIMESTAMPTZ,
    user_id UUID NOT NULL,

    CONSTRAINT fk_url_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX idx_url_user_id ON urls(user_id);