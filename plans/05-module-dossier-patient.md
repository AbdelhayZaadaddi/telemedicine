# Plan 05 — Module Dossier patient

**Goal:** the doctor finds their patients, opens a medical record, completes it, writes the
consultation report and adds documents. The patient reads their own record.

**Trello list:** "5. Module Dossier patient"

Every service follows the access rule of [docs/security.md](../docs/security.md): a doctor only
opens the record of a patient who has an appointment with them (cancelled ones do not count).

---

## Card 1 — Doctor screen "Dossiers patients"

List of the doctor's patients, search by name.

## Card 2 — Record screen (screen 4)

Header (name, sex, age, birth date, city) and tabs: Résumé, Consultations, Documents.
The "Ordonnances" tab comes with module 6.

## Card 3 — Edit the medical information

Blood group, history, allergies, current treatments. Doctor only.

## Card 4 — Consultation: diagnosis and report

Written during or after the consultation, by the doctor who holds it.

## Card 5 — Documents: upload and download

PDF or image, 5 MB at most. Files on disk, outside the web folder; the download checks the rights.

## Card 6 — Patient screen "Mon dossier médical"

The same information, read only.
