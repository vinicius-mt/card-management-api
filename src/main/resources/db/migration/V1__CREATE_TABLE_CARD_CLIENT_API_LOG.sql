CREATE TABLE client (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE card (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    line_identifier VARCHAR(50) NOT NULL,
    batch_number VARCHAR(50) NOT NULL,
    card_number VARCHAR(128) NOT NULL,
    card_number_last4 VARCHAR(4) NOT NULL,
    unique_id VARCHAR(100) NOT NULL,
    client_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_card_batch_line UNIQUE (batch_number, line_identifier),
    CONSTRAINT fk_card_client FOREIGN KEY (client_id) REFERENCES client (id)
);

CREATE INDEX idx_card_last4_client ON card (card_number_last4, client_id);

CREATE TABLE api_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    method VARCHAR(10) NOT NULL,
    endpoint VARCHAR(255) NOT NULL,
    status INT NOT NULL,
    client_id BIGINT NOT NULL,
    payload_summary TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_log_client FOREIGN KEY (client_id) REFERENCES client (id)
);

CREATE INDEX idx_log_client ON api_log (client_id);
