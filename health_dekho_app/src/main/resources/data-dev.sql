-- DEV ONLY (loaded by application-dev.properties). Never loaded in the prod profile.
-- Idempotent; runs after data.sql.

-- Sample customers (PDF section 5.5.1). Dev-only password "Password@123" for all three; stored as BCrypt hashes.
INSERT INTO customer (customer_id, email, password_hash, full_name, date_of_birth, phone, status, created_at, updated_at) VALUES
    (1001, 'aarav.sharma@example.com', '$2a$10$kx4rBZSOegea7YUIhXta8O4gFA8hLN60p2FXZNo4tJ99BqOtTCeVu', 'Aarav Sharma', DATE '1990-04-15', '9876501001', 'ACTIVE', now(), now()),
    (1002, 'meera.iyer@example.com',   '$2a$10$kx4rBZSOegea7YUIhXta8O4gFA8hLN60p2FXZNo4tJ99BqOtTCeVu', 'Meera Iyer',    DATE '1985-09-22', '9876501002', 'ACTIVE', now(), now()),
    (1003, 'rohan.verma@example.com',  '$2a$10$kx4rBZSOegea7YUIhXta8O4gFA8hLN60p2FXZNo4tJ99BqOtTCeVu', 'Rohan Verma',   DATE '2000-01-10', '9876501003', 'ACTIVE', now(), now())
ON CONFLICT DO NOTHING;

-- Keep the identity sequence ahead of the explicitly seeded ids
SELECT setval(pg_get_serial_sequence('customer', 'customer_id'), (SELECT MAX(customer_id) FROM customer));
