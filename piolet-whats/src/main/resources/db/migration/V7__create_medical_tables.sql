-- Configuration WhatsApp du médecin
CREATE TABLE medical_whatsapp_config (
                                         id BIGSERIAL PRIMARY KEY,
                                         professional_phone VARCHAR(20) NOT NULL,
                                         phone_number_id VARCHAR(100) NOT NULL,
                                         updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Patients
CREATE TABLE medical_patients (
                                  id BIGSERIAL PRIMARY KEY,
                                  full_name VARCHAR(150) NOT NULL,
                                  phone_number VARCHAR(20) NOT NULL UNIQUE,
                                  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Ordonnances PDF
CREATE TABLE medical_prescriptions (
                                       id BIGSERIAL PRIMARY KEY,
                                       patient_id BIGINT NOT NULL REFERENCES medical_patients(id),
                                       analysis_reference VARCHAR(100) NOT NULL,
                                       stored_filename VARCHAR(255) NOT NULL UNIQUE,
                                       original_filename VARCHAR(255) NOT NULL,
                                       content_type VARCHAR(100) NOT NULL,
                                       size_bytes BIGINT NOT NULL,
                                       authorized BOOLEAN NOT NULL DEFAULT FALSE,
                                       authorized_at TIMESTAMP,
                                       authorized_by VARCHAR(100),
                                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Journal des envois WhatsApp
CREATE TABLE medical_send_logs (
                                   id BIGSERIAL PRIMARY KEY,
                                   prescription_id BIGINT REFERENCES medical_prescriptions(id),
                                   recipient_phone VARCHAR(20) NOT NULL,
                                   status VARCHAR(30) NOT NULL,
                                   whatsapp_message_id VARCHAR(255),
                                   error_message TEXT,
                                   sent_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);