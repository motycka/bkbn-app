CREATE TABLE IF NOT EXISTS card (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    png_url TEXT,
    status VARCHAR(20) NOT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP()
);

CREATE TABLE IF NOT EXISTS operation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP(),
    completed_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS card_operation (
    operation_id BIGINT NOT NULL,
    card_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PROCESSING',
    PRIMARY KEY (operation_id, card_id),
    CONSTRAINT fk_operation_card_operation FOREIGN KEY (operation_id) REFERENCES operation(id),
    CONSTRAINT fk_operation_card_card FOREIGN KEY (card_id) REFERENCES card(id)
);

CREATE INDEX IF NOT EXISTS idx_card_name ON card(name);
CREATE INDEX IF NOT EXISTS idx_card_status ON card(status);
CREATE INDEX IF NOT EXISTS idx_operations_status ON operation(status);
