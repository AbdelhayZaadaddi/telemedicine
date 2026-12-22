# Télémédecine simplifiée

EMSI project (Programmation avancée). Jakarta EE 10 application on **WildFly 42**
with a **PostgreSQL** database (Docker).

Modules: appointments, virtual waiting room, patient record, digital prescription.

- **The project explained, with screenshots: [docs/presentation.html](docs/presentation.html)** (open it in a browser)
- The REST API explained (resource folder): [docs/resources.html](docs/resources.html)
- Authentication, security and roles explained: [docs/authentication.html](docs/authentication.html)
- The security explained: [docs/security-code.html](docs/security-code.html)
- The business rules explained (service folder): [docs/services.html](docs/services.html)
- The waiting room real time explained: [docs/websocket.html](docs/websocket.html)
- Design: [conception/](conception/)
- Plans: [plans/](plans/)
- Folder structure: [docs/project-structure.md](docs/project-structure.md)
- Security and access rules: [docs/security.md](docs/security.md)
- Trello board: <https://trello.com/b/0RcgxwON>

---

## How to run the project

### Prerequisites

- JDK 21
- WildFly 42 (in `~/Documents/servers/wildfly-42.0.0.Final`)
- Docker Desktop

### 1. Start the database

```bash
docker compose up -d
```

PostgreSQL 17 on **port 5433** (5432 is used by the PostgreSQL installed on the Mac).
Database `telemedicine`, user `telemedicine`. The first start runs
[db/telemedicine.sql](db/telemedicine.sql): it creates the tables and loads the test data.
To start again from a clean database: `docker compose down -v && docker compose up -d`.

A database created before the last changes can be updated without losing its data: run the
scripts of [db/migrations/](db/migrations/) in order (the command is at the top of each file).
A new database does not need them.

### 2. Start WildFly (with JDK 21)

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
~/Documents/servers/wildfly-42.0.0.Final/bin/standalone.sh
```

### 3. Configure WildFly (only once)

With WildFly and the database running:

```bash
WILDFLY_HOME=~/Documents/servers/wildfly-42.0.0.Final ./wildfly/setup-datasource.sh
WILDFLY_HOME=~/Documents/servers/wildfly-42.0.0.Final ./wildfly/setup-security.sh
```

- `setup-datasource.sh` installs the PostgreSQL driver and creates `java:jboss/datasources/TelemedicineDS`.
- `setup-security.sh` lets the application use Jakarta Security (`integrated-jaspi=false`).

### 4. Build and deploy

```bash
./mvnw clean package
~/Documents/servers/wildfly-42.0.0.Final/bin/jboss-cli.sh --connect \
  --command="deploy target/telemedicine.war --name=telemedicine --runtime-name=telemedicine.war --force"
```

(Or use the IntelliJ run configuration. Use one way only, not both.)

### 5. Open the application

<http://localhost:8080/telemedicine/>. Health check:
<http://localhost:8080/telemedicine/api/health> → `{"status":"ok","patients":2,"medecins":2,"rendezVous":3}`

### Test accounts

Every test account has the password **`Demo1234`**.

| Email | Role | Home page |
|-------|------|-----------|
| `y.idrissi@mail.com` | Patient | `/patient/accueil.xhtml` |
| `i.tazi@mail.com` | Patient | `/patient/accueil.xhtml` |
| `k.benali@telemed.ma` | Médecin | `/medecin/accueil.xhtml` |
| `s.alaoui@telemed.ma` | Médecin | `/medecin/accueil.xhtml` |
| `admin@telemed.ma` | Admin | `/admin/accueil.xhtml` |

---

## Screens

| Who | Page | What it does |
|-----|------|--------------|
| Everybody | `login.xhtml`, `inscription.xhtml` | Login, patient sign-up |
| Logged in | `compte/profil.xhtml` | Edit my information, change my password |
| Patient | `patient/rechercher.xhtml`, `reserver.xhtml` | Find a doctor, book a free slot |
| Patient | `patient/rendez-vous.xhtml`, `reporter.xhtml` | My appointments, cancel, reschedule |
| Patient | `patient/salle-attente.xhtml` | Virtual waiting room, video link |
| Patient | `patient/dossier.xhtml`, `ordonnances.xhtml` | My medical record, my prescriptions (PDF) |
| Doctor | `medecin/disponibilites.xhtml` | My weekly slots |
| Doctor | `medecin/agenda.xhtml` | Today's appointments and waiting room |
| Doctor | `medecin/dossiers.xhtml`, `dossier.xhtml` | My patients and their medical records |
| Doctor | `medecin/consultation.xhtml` | Diagnosis and report |
| Doctor | `medecin/ordonnance.xhtml`, `ordonnances.xhtml`, `ordonnance-detail.xhtml` | Write, sign, check and cancel prescriptions |
| Admin | `admin/utilisateurs.xhtml`, `specialites.xhtml`, `medicaments.xhtml` | Users, specialties, medicines |

## REST API and other addresses

All paths start with `http://localhost:8080/telemedicine`. They use the same login session as the pages.

| Address | Who | What it does |
|---------|-----|--------------|
| `GET /api/health` | Everybody | Application and database status |
| `GET, POST /api/medecin/disponibilites` | Doctor | List and add weekly slots |
| `PUT, DELETE /api/medecin/disponibilites/{id}` | Doctor | Change and remove a slot |
| `POST /api/rendez-vous` | Patient | Book: `{"medecinId":1,"dateHeure":"2026-12-21T09:40","motif":"Toux"}` |
| `GET /documents?id=` | Patient, doctor | Download a medical document |
| `GET /ordonnances/pdf?id=` | Patient, doctor | Prescription as PDF |
| `ws /ws/attente` | Patient, doctor | Live updates of the waiting room |

## Tests

```bash
./mvnw test                  # unit tests of the business rules
python3 tests/scenario.py    # end to end, application and database running
```

[tests/scenario.py](tests/scenario.py) creates a test patient and goes from sign-up to the PDF of
the prescription, then checks the refusals. It deletes what it created. It expects Dr Benali's
Monday 09:40 slot to be free and no other appointment to confirm today.

## Known limits

- The video link is an example address: the application does not provide video.
- The SHA-256 fingerprint detects a modified prescription; it is not a legal electronic signature.
- The example document of the test data has no file, so its download answers "not found".

---

## Task tracker

Tick a box (`- [x]`) when a task is done, tested and committed.

### 1. Socle & modèle de données — [plan 01](plans/01-socle-modele-de-donnees.md)

- [x] Step 0 — Clean the project for WildFly (pom, RestApplication, HealthResource, beans.xml)
- [x] Step 1 — PostgreSQL with Docker (schema + test data, port 5433)
- [x] Step 2 — WildFly datasource `TelemedicineDS` + `persistence.xml`
- [x] Step 3 — Créer les 6 énumérations Java
- [x] Step 4 — Entités Utilisateur / Patient / Medecin (héritage JOINED) + Specialite
- [x] Step 5 — Entités Disponibilite, RendezVous, SalleAttente
- [x] Step 6 — Entités DossierMedical, Consultation, DocumentMedical
- [x] Step 7 — Entités Medicament, Ordonnance, LigneOrdonnance
- [x] Step 8 — Repositories génériques + compteurs dans `/api/health`
- [x] Step 9 — Mise en page JSF commune (layout, menu latéral, pastilles de statut)
- [x] Step 10 — Close the phase (README setup section, Trello cards to "Terminé")

### 2. Sécurité & utilisateurs — [plan 02](plans/02-securite-utilisateurs.md)

- [x] Authentification Jakarta Security (rôles PATIENT, MEDECIN, ADMIN)
- [x] Inscription patient (création automatique du dossier médical)
- [x] Contrôle d'accès aux données (chacun ne voit que ses données)
- [x] Écran Mon profil (modifier infos, changer mot de passe)

### 3. Module Rendez-vous — [plan 03](plans/03-module-rendez-vous.md)

- [x] Médecin : gérer ses disponibilités (écran « Mes disponibilités »)
- [x] Rechercher un médecin (spécialité, date, nom)
- [x] Calcul des créneaux libres
- [x] Prendre rendez-vous (écran 1 + récapitulatif)
- [x] Cycle de vie du rendez-vous (machine à états)
- [x] Patient : écran « Mes rendez-vous » (annuler / reporter)
- [x] Médecin : agenda du jour (écran 3, partie gauche)

### 4. Module Salle d'attente — [plan 04](plans/04-module-salle-attente.md)

- [x] Service salle d'attente : rejoindre / position / quitter
- [x] Appeler le patient (médecin) → démarrage de la consultation
- [x] WebSocket temps réel pour la salle d'attente
- [x] Écran patient « Salle d'attente virtuelle » (écran 2)
- [x] Panneau médecin « Salle d'attente » (écran 3, partie droite)

### 5. Module Dossier patient — [plan 05](plans/05-module-dossier-patient.md)

- [x] Écran médecin « Dossiers patients » (liste + recherche)
- [x] Écran Dossier patient (écran 4) : en-tête + onglets
- [x] Modifier les informations médicales du dossier
- [x] Consultation : saisir diagnostic et compte rendu
- [x] Documents médicaux : upload, stockage, téléchargement
- [x] Patient : écran « Mon dossier médical » (lecture seule)

### 6. Module Ordonnance numérique — [plan 06](plans/06-module-ordonnance.md)

- [x] Écran « Nouvelle ordonnance » (écran 5) : lignes de prescription
- [x] Signer et émettre l'ordonnance (numéro + SHA-256)
- [x] Annuler une ordonnance + vérifier l'intégrité
- [x] Génération PDF de l'ordonnance + téléchargement patient
- [x] Écran médecin « Ordonnances » (historique)

### 7. Administration — [plan 07](plans/07-administration.md)

- [x] Admin : gérer les utilisateurs
- [x] Admin : gérer les spécialités
- [x] Admin : gérer le catalogue des médicaments

### 8. Tests, docs & livraison — [plan 08](plans/08-tests-docs.md)

- [x] Gestion des erreurs et validation homogènes
- [x] Tests unitaires des règles métier
- [x] Tests d'intégration / scénarios de bout en bout
- [x] Mettre à jour le README et la documentation
- [x] Préparer la démo et la soutenance
