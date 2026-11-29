-- Runs after schema.sql in every profile, so it must stay idempotent.
-- Only reference data lives here. Demo customers, policies, payments, recommendations and claims are in
-- data-dev.sql, which is loaded in the dev profile only.

INSERT INTO insurance_products
(product_code, policy_name, policy_type, policy_term_years,
 sum_insured, premium_frequency, premium_amount,
 min_entry_age, max_entry_age, active)
VALUES
('LIFE001', 'Secure Life Plan', 'LIFE', 10,
 1000000, 'MONTHLY', 850, 18, 60, TRUE),

('HEALTH001', 'Health Plus Plan', 'HEALTH', 5,
 500000, 'MONTHLY', 1200, 18, 65, TRUE),

('MOTOR001', 'Motor Shield Plan', 'MOTOR', 1,
 500000, 'MONTHLY', 1500, 18, 80, TRUE),

('HEALTH002', 'Family Health Plan', 'HEALTH', 5,
 1000000, 'MONTHLY', 2000, 18, 65, TRUE)
ON CONFLICT (product_code) DO NOTHING;
