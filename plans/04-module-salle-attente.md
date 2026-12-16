# Plan 04 — Module Salle d'attente

**Goal:** on the day of the appointment the patient joins a virtual waiting room, sees their
position, and the doctor calls them into the consultation. Both screens update in real time.

**Trello list:** "4. Module Salle d'attente"

Every service follows the access rule of [docs/security.md](../docs/security.md).

Life cycle of a waiting room entry:
`EN_ATTENTE → APPELE → EN_CONSULTATION → TERMINE`, or `ABANDON` (the patient leaves).

---

## Card 1 — Service: join / position / leave

- Join: appointment `CONFIRME`, from 15 minutes before its time until its end. One entry per
  appointment (joining again after leaving reuses it).
- Position: order of arrival among the patients waiting **today** for the same doctor
  (the view `v_file_attente` also counts older entries, so the query is written in JPQL).
  Estimated wait: 20 minutes per patient before.
- Leave: `ABANDON`.

## Card 2 — Call the patient, run the consultation

Doctor calls (`APPELE`) → patient joins (`EN_CONSULTATION`, appointment `EN_COURS`, a
`Consultation` is created) → end (`TERMINE` for both). One transaction per step.

## Card 3 — Real time (WebSocket)

Endpoint that tells the patient and doctor pages to refresh: arrival, departure, call.

## Card 4 — Patient screen "Salle d'attente virtuelle" (screen 2)

Status, position, estimated wait, steps, leave button, camera / microphone check.

## Card 5 — Doctor panel (screen 3, right side)

Waiting list by arrival time, call button.
