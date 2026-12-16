# Télémédecine simplifiée

EMSI project (Programmation avancée). Jakarta EE 10 application on **WildFly 42**
with a **PostgreSQL** database (Docker).

Modules: appointments, virtual waiting room, patient record, digital prescription.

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

| URL | What you get |
|-----|--------------|
| <http://localhost:8080/telemedicine/> | Home page (JSF layout) |
| <http://localhost:8080/telemedicine/login.xhtml> | Login page |
| <http://localhost:8080/telemedicine/inscription.xhtml> | Patient sign-up |
| <http://localhost:8080/telemedicine/compte/profil.xhtml> | Mon profil (logged in) |
| <http://localhost:8080/telemedicine/patient/rechercher.xhtml> | Rechercher un médecin (patient) |
| <http://localhost:8080/telemedicine/medecin/disponibilites.xhtml> | Mes disponibilités (doctor) |
| <http://localhost:8080/telemedicine/api/medecin/disponibilites> | Doctor slots as JSON (GET/POST/PUT/DELETE, doctor logged in) |
| <http://localhost:8080/telemedicine/api/health> | `{"status":"ok","patients":2,"medecins":2,"rendezVous":3}` |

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
- [ ] Tests unitaires des règles métier
- [ ] Tests d'intégration / scénarios de bout en bout
- [ ] Mettre à jour le README et la documentation
- [ ] Préparer la démo et la soutenance
