-- V2__Create_courts_table.sql
CREATE TYPE surface_type AS ENUM ('CLAY', 'GRASS', 'HARD_COURT', 'SYNTHETIC', 'CARPET');

CREATE TABLE courts (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    surface_type surface_type NOT NULL,
    is_active BOOLEAN DEFAULT true,
    hourly_rate DECIMAL(10,2),
    image_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_courts_active ON courts(is_active);
CREATE INDEX idx_courts_surface_type ON courts(surface_type);
CREATE INDEX idx_courts_rate ON courts(hourly_rate);

CREATE TRIGGER update_courts_updated_at BEFORE UPDATE ON courts
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
