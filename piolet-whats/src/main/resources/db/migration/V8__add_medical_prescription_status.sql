ALTER TABLE medical_prescriptions
    ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'PRETE';

CREATE INDEX idx_medical_prescriptions_status
    ON medical_prescriptions(status);