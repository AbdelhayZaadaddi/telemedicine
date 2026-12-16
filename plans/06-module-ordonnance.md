# Plan 06 — Module Ordonnance numérique

**Goal:** during or after a consultation the doctor writes a prescription, signs it, and the
patient downloads it as a PDF. Any change to a signed prescription can be detected.

**Trello list:** "6. Module Ordonnance numérique"

Every service follows the access rule of [docs/security.md](../docs/security.md).

---

## Card 1 — Screen "Nouvelle ordonnance" (screen 5)

Patient and consultation, allergy banner, medicines from the catalogue, one line each
(dosage, days, quantity, instructions). Only the doctor of the consultation.

## Card 2 — Sign and issue

At least one line. Number `ORD-AAAA-NNNNNN` from a database sequence, valid 30 days,
SHA-256 of the content saved in `signature_hash`.

## Card 3 — Cancel and verify

Cancel (`ANNULEE`, kept in the history). Verification computes the SHA-256 again and compares.
Note: a fingerprint detects accidental or partial changes; it is not a legal electronic signature.

## Card 4 — PDF and patient screen

PDF with doctor, patient, number, dates, lines and fingerprint. The patient lists and
downloads their prescriptions.

## Card 5 — Doctor screen "Ordonnances"

History of the prescriptions written by the doctor.
