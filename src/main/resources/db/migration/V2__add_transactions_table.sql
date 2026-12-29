CREATE TABLE transactions (
                              id BIGINT AUTO_INCREMENT PRIMARY KEY,
                              user_id BIGINT NOT NULL,
                              amount DECIMAL(15,2) NOT NULL,
                              type VARCHAR(20) NOT NULL,
                              balance_after DECIMAL(15,2) NOT NULL,
                              created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                              CONSTRAINT fk_transaction_user FOREIGN KEY (user_id) REFERENCES users(id)
);