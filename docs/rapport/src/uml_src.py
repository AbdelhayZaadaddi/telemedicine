"""Writes the PlantUML diagrams of the report into uml/ and renders them into figs/."""
import pathlib
import subprocess

ICI = pathlib.Path(__file__).parent
HEAD = """@startuml
skinparam dpi 200
skinparam shadowing false
skinparam defaultFontName Helvetica
skinparam defaultFontSize 14
"""
D = {}

D['usecase'] = """left to right direction
actor Patient as P
actor "Médecin" as M
actor Administrateur as A
rectangle "Télémédecine" {
  usecase "Prendre rendez-vous" as U1
  usecase "Annuler / reporter" as U2
  usecase "Attendre en salle virtuelle" as U3
  usecase "Consulter son dossier" as U4
  usecase "Télécharger une ordonnance" as U5
  usecase "Gérer ses disponibilités" as U6
  usecase "Appeler le patient" as U7
  usecase "Compléter le dossier" as U8
  usecase "Signer une ordonnance" as U9
  usecase "Gérer les comptes" as U10
  usecase "Gérer spécialités et médicaments" as U11
}
P -- U1
P -- U2
P -- U3
P -- U4
P -- U5
U6 -- M
U7 -- M
U8 -- M
U9 -- M
U10 -- A
U11 -- A
"""

D['classes'] = """hide methods
hide circle
skinparam nodesep 30
skinparam ranksep 40
class Utilisateur {
  nom, prenom, email
  motDePasseHash, role, actif
}
class Patient {
  dateNaissance, sexe, ville
}
class Medecin {
  numeroOrdre, tarif
}
class Specialite {
  libelle
}
class Disponibilite {
  jourSemaine
  heureDebut, heureFin
}
class RendezVous {
  dateHeure, motif
  statut, lienVisio
}
class SalleAttente {
  heureArrivee
  heureAppel, statut
}
class DossierMedical {
  groupeSanguin
  allergies, antecedents
}
class Consultation {
  debut, fin
  diagnostic
}
class DocumentMedical {
  type, nomFichier
}
class Ordonnance {
  numero, dateValidite
  statut, signatureHash
}
class LigneOrdonnance {
  posologie
  dureeJours, quantite
}
class Medicament {
  denomination
  forme, dosage
}
Utilisateur <|-- Patient
Utilisateur <|-- Medecin
Specialite "1" -- "*" Medecin
Medecin "1" -- "*" Disponibilite
Medecin "1" -- "*" RendezVous
Patient "1" -- "*" RendezVous
RendezVous "1" -- "0..1" SalleAttente
RendezVous "1" -- "0..1" Consultation
Patient "1" -- "1" DossierMedical
DossierMedical "1" -- "*" Consultation
DossierMedical "1" -- "*" DocumentMedical
Consultation "1" -- "*" Ordonnance
Ordonnance "1" *-- "1..*" LigneOrdonnance
Medicament "1" -- "*" LigneOrdonnance
"""

D['seq_rdv'] = """actor Patient
participant "Page JSF\\n(bean)" as B
participant "RendezVousService" as S
database PostgreSQL as DB
Patient -> B : choisit un créneau et un motif
B -> S : reserver(medecin, date, motif)
S -> S : vérifie le rôle et le motif
S -> DB : disponibilités et rendez-vous du jour
S -> S : le créneau existe et est libre ?
S -> DB : enregistre le rendez-vous (PLANIFIE)
alt créneau pris au même instant
  DB --> S : refus de l'index unique
  S --> B : CreneauPrisException
  B --> Patient : propose les créneaux restants
else succès
  B --> Patient : confirmation et lien visio
end
"""

D['seq_attente'] = """actor Patient
participant "Application" as App
actor "Médecin" as M
Patient -> App : rejoindre la salle d'attente
App -> App : entrée EN_ATTENTE
App -> M : WebSocket « actualiser »
M -> App : appeler le patient
App -> App : entrée APPELE\\nrendez-vous EN_COURS\\nconsultation créée
App -> Patient : WebSocket « actualiser »
Patient -> App : rejoindre la consultation
App --> Patient : lien de la visio
M -> App : terminer
App -> App : TERMINE
"""

D['architecture'] = """skinparam componentStyle rectangle
node "Navigateur" {
  [Pages et JavaScript] as N
}
node "WildFly 42 (Jakarta EE 10)" {
  [web : beans JSF et servlets] as W
  [resource : API REST] as R
  [websocket : temps réel] as S
  [service : règles métier] as SV
  [repository + entity : JPA] as RP
  W --> SV
  R --> SV
  S --> SV
  SV --> RP
}
database "PostgreSQL 17\\n(Docker)" as DB
N --> W
N --> R
N <--> S
RP --> DB
"""

D['etats'] = """hide empty description
left to right direction
[*] --> PLANIFIE
PLANIFIE --> CONFIRME : confirmer
CONFIRME --> EN_COURS : démarrer
EN_COURS --> TERMINE : terminer
PLANIFIE --> ANNULE : annuler
CONFIRME --> ANNULE
PLANIFIE --> ABSENT : absent
CONFIRME --> ABSENT
"""

for name, body in D.items():
    (ICI / 'uml' / f'{name}.puml').write_text(HEAD + body + '@enduml\n')
subprocess.run(['plantuml', '-tpng', '-o', str(ICI.resolve() / 'figs')] +
               [str(ICI / 'uml' / f'{n}.puml') for n in D], check=True)
