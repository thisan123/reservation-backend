-- V3__Create_reservations_table.sql
CREATE TYPE reservation_status AS ENUM ('PENDING', 'CONFIRMED', 'CANCELLED', 'COMPLETED', 'NO_SHOW');

CREATE TABLE reservations (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    court_id BIGINT NOT NULL REFERENCES courts(id) ON DELETE CASCADE,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    status reservation_status DEFAULT 'CONFIRMED',
    total_amount DECIMAL(10,2),
    notes TEXT,
    cancelled_at TIMESTAMP,
    cancellation_reason VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_reservations_user_id ON reservations(user_id);
CREATE INDEX idx_reservations_court_id ON reservations(court_id);
CREATE INDEX idx_reservations_start_time ON reservations(start_time);
CREATE INDEX idx_reservations_status ON reservations(status);
CREATE INDEX idx_reservations_court_time ON reservations(court_id, start_time, end_time);

-- Constraint to prevent overlapping reservations for the same court
CREATE UNIQUE INDEX idx_reservations_no_overlap 
ON reservations(court_id, start_time, end_time) 
WHERE status IN ('CONFIRMED', 'PENDING');

-- Check constraint to ensure end time is after start time
ALTER TABLE reservations ADD CONSTRAINT chk_reservation_time_order 
CHECK (end_time > start_time);

-- Check constraint to ensure total_amount is positive
ALTER TABLE reservations ADD CONSTRAINT chk_reservation_amount_positive 
CHECK (total_amount >= 0);

CREATE TRIGGER update_reservations_updated_at BEFORE UPDATE ON reservations
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
