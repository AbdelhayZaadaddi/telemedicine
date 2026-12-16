-- A cancelled appointment must free its slot.
-- Run this once on a database created before this change:
--   docker exec -i telemedicine-postgres psql -U telemedicine -d telemedicine < db/migrations/001-creneau-unique-hors-annule.sql
ALTER TABLE rendez_vous DROP CONSTRAINT IF EXISTS uq_rdv_medecin_creneau;
CREATE UNIQUE INDEX IF NOT EXISTS uq_rdv_medecin_creneau
    ON rendez_vous (medecin_id, date_heure) WHERE statut <> 'ANNULE';
