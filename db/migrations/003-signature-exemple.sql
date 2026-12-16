-- The example prescription had a placeholder fingerprint: the real one of its content.
-- For an existing database:
--   docker exec -i telemedicine-postgres psql -U telemedicine -d telemedicine < db/migrations/003-signature-exemple.sql
UPDATE ordonnance
SET signature_hash = 'c27952824d1d36efa9acd2082260f55351f2ec30857670a3d65c7edd3b0df475'
WHERE numero = 'ORD-2026-000001';
