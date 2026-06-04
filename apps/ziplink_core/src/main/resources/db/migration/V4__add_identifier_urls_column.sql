ALTER TABLE urls ADD
    COLUMN identifier VARCHAR(255) NOT NULL,
    ADD CONSTRAINT uk_user_id_identifier UNIQUE(user_id, identifier);