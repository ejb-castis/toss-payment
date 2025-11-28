-- TossPayments API 서버용 H2 스키마
-- 결제 이력 테이블
CREATE TABLE payment_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_id VARCHAR(64) NOT NULL,
    payment_key VARCHAR(64),
    order_id VARCHAR(64) NOT NULL,
    payment_method VARCHAR(32),
    card_company VARCHAR(32),
    card_type VARCHAR(32),
    amount INTEGER NOT NULL,
    status VARCHAR(16) NOT NULL,
    approved_at TIMESTAMP,
    approval_number VARCHAR(64),
    result_code VARCHAR(16),
    result_message VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 인덱스 생성
CREATE INDEX idx_order_id ON payment_history(order_id);
CREATE INDEX idx_payment_key ON payment_history(payment_key);
CREATE INDEX idx_status ON payment_history(status);
CREATE INDEX idx_payment_method ON payment_history(payment_method);
CREATE INDEX idx_card_company ON payment_history(card_company);
CREATE INDEX idx_created_at ON payment_history(created_at);
CREATE INDEX idx_approved_at ON payment_history(approved_at);