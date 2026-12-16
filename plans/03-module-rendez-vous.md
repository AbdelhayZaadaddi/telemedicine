# Plan 03 — Module Rendez-vous

**Goal:** doctors publish their weekly availability, patients find a doctor, see the free slots
and book; each appointment follows a clear life cycle; patients and doctors see their own
appointments.

**Trello list:** "3. Module Rendez-vous"

Every service follows the access rule of [docs/security.md](../docs/security.md):
the user always comes from `CurrentUser`, never from an id sent by the browser.

---

## Card 1 — Médecin : gérer ses disponibilités (écran « Mes disponibilités »)

A doctor manages their **weekly** time slots (e.g. Monday 09:00–12:00).

- `DisponibiliteRepository`: `findByMedecin`, `chevauche` (overlap check).
- `DisponibiliteService`: `mesDisponibilites`, `ajouter`, `modifier`, `supprimer`.
  - Rules: day between 1 and 7, end after start, no overlap with another slot of the same day.
  - `modifier` / `supprimer` check that the slot belongs to the logged-in doctor.
- Page `medecin/disponibilites.xhtml`: list + add/edit form + delete.
- REST `/api/medecin/disponibilites` (GET, POST, PUT /{id}, DELETE /{id}), JSON with a DTO.
  Errors: 400 (rule broken), 403 (not yours / not a doctor).

**Check:** add, edit, delete; end before start → message; overlap → message;
patient → 403; REST calls with the doctor's session.

## Card 2 — Rechercher un médecin (spécialité, date, nom)

Mockup 1 filters (specialty list, date, name) → doctor cards (initials, name, specialty, bio, fee).
Parameterized JPQL query. The date chooses which day's slots are shown (card 3).

## Card 3 — Calcul des créneaux libres

Slots of a day = availability of that weekday cut every 20 min − appointments already taken
(not ANNULE) − slots in the past. Nothing that day → "Prochain jour disponible".

## Card 4 — Prendre rendez-vous (écran 1 + récapitulatif)

Choose a slot → summary (doctor, date, time, duration, fee) + reason → appointment PLANIFIE with
a video link. Slot taken meanwhile (`uq_rdv_medecin_creneau`) → message + remaining slots.

## Card 5 — Cycle de vie du rendez-vous (machine à états)

PLANIFIE → CONFIRME → EN_COURS → TERMINE, or ANNULE / ABSENT. Methods on `RendezVous` that refuse
invalid transitions.

Decision: the **doctor** confirms an appointment by hand (from the agenda, card 7).

## Card 6 — Patient : écran « Mes rendez-vous » (annuler / reporter)

Upcoming / past appointments with status badges; cancel; move to another free slot.

## Card 7 — Médecin : agenda du jour (écran 3, partie gauche)

Day view (previous / next day): time, patient, reason, status, free slots; confirm, mark absent.
