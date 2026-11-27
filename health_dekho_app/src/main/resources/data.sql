-- Runs after Hibernate has created/updated the tables (spring.jpa.defer-datasource-initialization=true).
-- Everything here is idempotent so it can run on every startup, in every profile.
-- Demo customers (with a known password) live in data-dev.sql and are loaded in the dev profile only.

-- Sequence behind human-readable policy numbers (HDP-<year>-<0001>)
CREATE SEQUENCE IF NOT EXISTS policy_number_seq START WITH 1 INCREMENT BY 1;

-- Business rule: at most one ACTIVE policy per customer and product (Hibernate cannot declare partial indexes)
CREATE UNIQUE INDEX IF NOT EXISTS uq_customer_policy_active_product
    ON customer_policy (customer_id, product_id) WHERE status = 'ACTIVE';

-- Sample insurance products (PDF section 5.5.2; age_range split into min/max entry age)
INSERT INTO insurance_product (product_id, product_code, policy_name, policy_type, term_months, premium_frequency, premium_amount, sum_insured, min_entry_age, max_entry_age, active) VALUES
    (201, 'HD-TERM-001',   'HealthDekho Secure Term',  'TERM',    240, 'MONTHLY',   1250.00, 5000000.00, 18, 60, TRUE),
    (202, 'HD-HEALTH-001', 'HealthDekho Family Health', 'HEALTH',   12, 'YEARLY',   18000.00, 1000000.00, 18, 65, TRUE),
    (203, 'HD-SAV-001',    'HealthDekho Smart Savings', 'SAVINGS', 120, 'QUARTERLY', 7500.00, 1500000.00, 21, 55, TRUE)
ON CONFLICT DO NOTHING;

-- Keep the identity sequence ahead of the explicitly seeded ids
SELECT setval(pg_get_serial_sequence('insurance_product', 'product_id'), (SELECT MAX(product_id) FROM insurance_product));
