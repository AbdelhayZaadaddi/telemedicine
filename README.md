# Télémédecine simplifiée

EMSI project (Programmation avancée). Jakarta EE 10 application on **WildFly 42**
with a **PostgreSQL** database (Docker).

Modules: appointments, virtual waiting room, patient record, digital prescription.

- Design: [conception/](conception/)
- Plans: [plans/](plans/)
- Folder structure: [docs/project-structure.md](docs/project-structure.md)
- Trello board: https://trello.com/b/0RcgxwON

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
- [ ] Step 8 — Repositories génériques + compteurs dans `/api/health`
- [ ] Step 9 — Mise en page JSF commune (layout, menu latéral, pastilles de statut)
- [ ] Step 10 — Close the phase (README setup section, Trello cards to "Terminé")

### 2. Sécurité & utilisateurs

- [ ] Authentification Jakarta Security (rôles PATIENT, MEDECIN, ADMIN)
- [ ] Inscription patient (création automatique du dossier médical)
- [ ] Contrôle d'accès aux données (chacun ne voit que ses données)
- [ ] Écran Mon profil (modifier infos, changer mot de passe)

### 3. Module Rendez-vous

- [ ] Médecin : gérer ses disponibilités (écran « Mes disponibilités »)
- [ ] Rechercher un médecin (spécialité, date, nom)
- [ ] Calcul des créneaux libres
- [ ] Prendre rendez-vous (écran 1 + récapitulatif)
- [ ] Cycle de vie du rendez-vous (machine à états)
- [ ] Patient : écran « Mes rendez-vous » (annuler / reporter)
- [ ] Médecin : agenda du jour (écran 3, partie gauche)

### 4. Module Salle d'attente

- [ ] Service salle d'attente : rejoindre / position / quitter
- [ ] Appeler le patient (médecin) → démarrage de la consultation
- [ ] WebSocket temps réel pour la salle d'attente
- [ ] Écran patient « Salle d'attente virtuelle » (écran 2)
- [ ] Panneau médecin « Salle d'attente » (écran 3, partie droite)

### 5. Module Dossier patient

- [ ] Écran médecin « Dossiers patients » (liste + recherche)
- [ ] Écran Dossier patient (écran 4) : en-tête + onglets
- [ ] Modifier les informations médicales du dossier
- [ ] Consultation : saisir diagnostic et compte rendu
- [ ] Documents médicaux : upload, stockage, téléchargement
- [ ] Patient : écran « Mon dossier médical » (lecture seule)

### 6. Module Ordonnance numérique

- [ ] Écran « Nouvelle ordonnance » (écran 5) : lignes de prescription
- [ ] Signer et émettre l'ordonnance (numéro + SHA-256)
- [ ] Annuler une ordonnance + vérifier l'intégrité
- [ ] Génération PDF de l'ordonnance + téléchargement patient
- [ ] Écran médecin « Ordonnances » (historique)

### 7. Administration

- [ ] Admin : gérer les utilisateurs
- [ ] Admin : gérer les spécialités
- [ ] Admin : gérer le catalogue des médicaments

### 8. Tests, docs & livraison

- [ ] Gestion des erreurs et validation homogènes
- [ ] Tests unitaires des règles métier
- [ ] Tests d'intégration / scénarios de bout en bout
- [ ] Mettre à jour le README et la documentation
- [ ] Préparer la démo et la soutenance
