CREATE TABLE medical_review_cases (
                                      id BIGSERIAL PRIMARY KEY,
                                      whatsapp_message_id VARCHAR(255) NOT NULL UNIQUE,
                                      sender_phone VARCHAR(20) NOT NULL,
                                      reason_code VARCHAR(50) NOT NULL,
                                      status VARCHAR(20) NOT NULL DEFAULT 'A_TRAITER',
                                      created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_medical_review_cases_status
    ON medical_review_cases(status);

CREATE INDEX idx_medical_review_cases_created_at
    ON medical_review_cases(created_at);