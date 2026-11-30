-- 1. Sequence for generating JC-... codes
CREATE SEQUENCE IF NOT EXISTS job_card_seq START 1;

-- 2. Job Cards Table
CREATE TABLE IF NOT EXISTS job_cards (
    id SERIAL PRIMARY KEY,
    code VARCHAR(50) UNIQUE,
    customer_id INTEGER NOT NULL REFERENCES customers(id),
    vehicle_reg_no VARCHAR(20) NOT NULL,
    vehicle_make VARCHAR(50),
    vehicle_model VARCHAR(50),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'IN_PROGRESS', 'COMPLETED')),
    notes TEXT,
    created_by INTEGER REFERENCES users(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP
);

-- 3. Job Card Services Mapping Table
CREATE TABLE IF NOT EXISTS job_card_services (
    job_card_id INTEGER NOT NULL REFERENCES job_cards(id) ON DELETE CASCADE,
    service_id INTEGER NOT NULL REFERENCES services(id) ON DELETE RESTRICT,
    service_name VARCHAR(100) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (job_card_id, service_id)
);