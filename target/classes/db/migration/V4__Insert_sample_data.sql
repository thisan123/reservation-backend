-- V4__Insert_sample_data.sql

-- Insert sample courts
INSERT INTO courts (name, description, surface_type, hourly_rate, is_active) VALUES
('Court 1 - Center Court', 'Premium hard court with excellent lighting and seating', 'HARD_COURT', 45.00, true),
('Court 2 - Clay Court', 'Professional clay court surface, perfect for baseline players', 'CLAY', 50.00, true),
('Court 3 - Grass Court', 'Traditional grass court, seasonal availability', 'GRASS', 60.00, true),
('Court 4 - Practice Court', 'Standard hard court for practice sessions', 'HARD_COURT', 35.00, true),
('Court 5 - Indoor Court', 'Climate-controlled indoor court with synthetic surface', 'SYNTHETIC', 40.00, true);

-- Insert a sample admin user (password: admin123)
INSERT INTO users (first_name, last_name, email, password_hash, is_active, email_verified, provider) VALUES
('Admin', 'User', 'admin@reservation.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', true, true, 'LOCAL');

-- Insert sample regular user (password: user123)
INSERT INTO users (first_name, last_name, email, password_hash, is_active, email_verified, provider, phone_number, marketing_consent) VALUES
('John', 'Doe', 'john.doe@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', true, true, 'LOCAL', '+1234567890', true),
('Jane', 'Smith', 'jane.smith@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', true, true, 'LOCAL', '+1234567891', false);
