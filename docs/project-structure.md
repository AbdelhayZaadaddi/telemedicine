# Project structure

This page explains how the project folders are organized and what goes in each one.

## Overview

```text
telemedicine/
├── conception/
├── plans/
├── docs/
├── db/
├── wildfly/
├── tests/
└── src/
    ├── main/
    │   ├── java/com/auto/telemedicine/
    │   │   ├── entity/
    │   │   │   └── enums/
    │   │   ├── repository/    (utilisateur, rendezvous, dossier, ordonnance)
    │   │   ├── service/       (admin, utilisateur, rendezvous, salleattente, dossier, ordonnance)
    │   │   ├── resource/
    │   │   ├── web/           (admin, medecin, patient, commun)
    │   │   ├── security/
    │   │   └── websocket/
    │   ├── resources/
    │   │   └── META-INF/
    │   └── webapp/
    │       ├── WEB-INF/
    │       │   └── templates/
    │       ├── resources/
    │       │   └── css/
    │       ├── patient/
    │       ├── medecin/
    │       └── admin/
    └── test/
        └── java/com/auto/telemedicine/
```

## Project root

| Folder        | Role                                                                                       |
|---------------|--------------------------------------------------------------------------------------------|
| `conception/` | Design documents: design report (docx), SQL script and screen mockups (PDF). This is the reference for everything else. |
| `plans/`      | Implementation plans, one per phase (they match the lists on the Trello board).            |
| `docs/`       | Project documentation (this page, setup guides, decisions).                                |
| `tests/`      | End to end scenario run against the running application.                                   |
| `db/`         | SQL script that creates the tables and loads the test data. Docker runs it on first start. |
| `wildfly/`    | Scripts that configure WildFly (PostgreSQL driver and the `TelemedicineDS` datasource).    |

## Java code — `src/main/java/com/auto/telemedicine/`

| Package        | Role                                                                                                    | Examples                                     |
|----------------|---------------------------------------------------------------------------------------------------------|----------------------------------------------|
| `entity/`      | JPA entities: one class per database table.                                                             | `Patient`, `Medecin`, `RendezVous`           |
| `entity/enums/`| The enums used by the entities, with the same values as the SQL types.                                  | `Role`, `StatutRdv`, `StatutAttente`         |
| `repository/`  | Database access only: find, save, delete, queries. Uses the `EntityManager`.                            | `GenericRepository`, `PatientRepository`     |
| `service/`     | Business rules: checks and actions of the application. Calls the repositories.                          | `RendezVousService` (book a slot, cancel)    |
| `resource/`    | REST endpoints under `/api/...` (JAX-RS). Receive the request, call a service, return JSON.             | `HealthResource`, `RendezVousResource`       |
| `web/`         | JSF beans used by the `.xhtml` pages: hold the form data and call the services.                         | `ReservationBean`, `DossierBean`                |
| `security/`    | Login, password hashing and roles (PATIENT, MEDECIN, ADMIN).                                            | `SecurityConfig`, `CurrentUser`              |
| `websocket/`   | Real-time updates for the virtual waiting room (the doctor calls the next patient).                     | `SalleAttenteEndpoint`                         |

### Sub-folders

`web/` is split by who uses the screen, like the pages in `webapp/`:

| Folder        | Content                                                                        |
|---------------|--------------------------------------------------------------------------------|
| `web/admin/`  | Users, specialties, medicines                                                  |
| `web/medecin/`| Agenda, slots, records, consultation, prescriptions                            |
| `web/patient/`| Search and booking, my appointments, waiting room, my record and prescriptions |
| `web/commun/` | Login, sign-up, profile, error page, file and PDF downloads, shared helpers    |

`service/` and `repository/` are split by module:

| Folder           | Service (rules)                      | Repository (database)                      |
|------------------|--------------------------------------|--------------------------------------------|
| `admin/`         | Management by the administrator      | (uses the repositories of the other modules) |
| `utilisateur/`   | Sign-up, profile                     | Users, patients, doctors, specialties      |
| `rendezvous/`    | Slots, booking, agenda               | Slots, appointments, waiting room          |
| `salleattente/`  | Virtual waiting room                 | (in `rendezvous/`)                         |
| `dossier/`       | Medical record, consultation, files  | Records, consultations, documents          |
| `ordonnance/`    | Prescription, signature, PDF         | Prescriptions, medicines                   |

`GenericRepository` stays at the root of `repository/`: the others extend it.

The application root also holds `RestApplication.java` (`@ApplicationPath("/api")`).

### How the layers talk to each other

```text
 .xhtml page ──> web/ ───┐
                         ├──> service/ ──> repository/ ──> entity/ ──> database
 REST client ──> resource/┘
```

Each layer only calls the layer below it:

- `web/` and `resource/` never use the `EntityManager` directly: they go through `service/`.
- `service/` holds the rules (e.g. "a doctor cannot have two appointments at the same time").
- `repository/` only reads and writes data, without business rules.

## Configuration — `src/main/resources/`

| Folder      | Role                                                                        |
|-------------|-----------------------------------------------------------------------------|
| `META-INF/` | `persistence.xml`: the JPA unit `telemedicinePU` linked to `TelemedicineDS`. |

## Web pages — `src/main/webapp/`

| Folder                | Role                                                                                 |
|-----------------------|--------------------------------------------------------------------------------------|
| `WEB-INF/`            | Web configuration: `web.xml` (JSF, security, error pages), `beans.xml` (CDI). Its files cannot be opened from the browser. |
| `WEB-INF/templates/`  | `layout.xhtml`: the common layout (header, side menu) used by every page.            |
| `resources/css/`      | `app.css`: page style and status badges (PLANIFIE, CONFIRME, ANNULE...).             |
| `patient/`            | Pages for patients: book an appointment, my appointments, waiting room, my prescriptions. |
| `medecin/`            | Pages for doctors: schedule, waiting room queue, consultation, patient record, write a prescription. |
| `admin/`              | Pages for the admin: users, specialties, medicines.                                  |

The pages are split by role so that each folder can be protected for one role only
(e.g. `/medecin/*` reserved to MEDECIN).

## Tests — `src/test/java/com/auto/telemedicine/`

Unit tests (JUnit 5), with the same packages as the main code
(e.g. `service/rendezvous/CalculCreneauxTest` tests `service/rendezvous/CalculCreneaux`).
