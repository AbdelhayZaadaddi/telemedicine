-- Numbers of the prescriptions (ORD-2026-000002, ...).
-- For an existing database:
--   docker exec -i telemedicine-postgres psql -U telemedicine -d telemedicine < db/migrations/002-sequence-ordonnance.sql
CREATE SEQUENCE IF NOT EXISTS ordonnance_numero_seq;

-- Start after the numbers already used
SELECT setval('ordonnance_numero_seq',
              COALESCE((SELECT MAX(RIGHT(numero, 6)::INT) FROM ordonnance), 0) + 1,
              false);
