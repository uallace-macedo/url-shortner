CREATE TABLE clicks (
    id BIGSERIAL PRIMARY KEY,
    url_id UUID NOT NULL,
    referrer VARCHAR(255),
    country VARCHAR(100),
    created_at TIMESTAMPTZ,

    CONSTRAINT fk_click_url FOREIGN KEY (url_id) REFERENCES urls(id) ON DELETE CASCADE
);

CREATE INDEX idx_click_url_id ON clicks(url_id);