# Demo walkthrough

About 10 minutes. Every account has the password `Demo1234`.

## Before

1. Start the database, WildFly and the application (see the [README](../README.md)).
2. For clean data: `docker compose down -v && docker compose up -d` (this erases the database).
3. Run `python3 tests/prepare_demo.py` **just before starting**: the appointment is 5 minutes later.
4. Open two browsers that do not share cookies (e.g. one normal window and one private window):
   the patient in one, the doctor in the other.

## 1. Patient: booking

| Step | Screen | What to show |
|------|--------|--------------|
| Log in as `i.tazi@mail.com` | Login | One menu per role |
| Search a doctor by specialty, then book a free slot | Rechercher un médecin | Only free slots are offered |
| Open "Mes rendez-vous" | Mes rendez-vous | Status badges, cancel and reschedule |

## 2. Waiting room and consultation

| Who | Step | What to show |
|-----|------|--------------|
| Doctor `k.benali@telemed.ma` | Agenda: **Confirmer** today's appointment | Life cycle of an appointment |
| Patient | "Rejoindre la salle d'attente" | Position in the queue |
| Doctor | Agenda: the patient appears, **Appeler** | Real time (WebSocket) |
| Patient | "Rejoindre la consultation" | Video link |
| Doctor | Open the patient's record | Allergies, history, documents |
| Doctor | Write the diagnosis and report | Consultation |

To show a document, upload a PDF during the demo: the example document of the test data has
no file and its download answers "not found".

## 3. Prescription

| Who | Step | What to show |
|-----|------|--------------|
| Doctor | New prescription, add a medicine, **Signer et émettre** | Allergy reminder, number, 30 days, SHA-256 |
| Doctor | Agenda: **Terminer** | Appointment finished |
| Patient | "Mes ordonnances", download the PDF | Same content as on screen |

## 4. Administration

Log in as `admin@telemed.ma`: users (add a doctor, deactivate an account), specialties,
medicines. Show that a specialty that is used cannot be deleted.

## 5. Security (if asked)

- While logged in as a patient, type `/medecin/agenda.xhtml` in the address bar: access refused.
- `python3 tests/scenario.py` plays the whole flow and the refusals in a few seconds.

Screenshots of the main screens are in [screenshots/](screenshots/), in case something does
not work on the day.
