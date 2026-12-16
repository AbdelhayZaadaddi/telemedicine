# Implementation plans

One plan per phase. Each plan matches a list on the Trello board
"Télémédecine simplifiée — Implémentation" (https://trello.com/b/0RcgxwON).
The design in `conception/` (docx, SQL script, mockups PDF) is the source of truth.

| #  | Plan                                                       | Trello list                    | Status      |
|----|------------------------------------------------------------|--------------------------------|-------------|
| 01 | [Socle & modèle de données](01-socle-modele-de-donnees.md) | 1. Socle & modèle de données   | Done        |
| 02 | [Sécurité & utilisateurs](02-securite-utilisateurs.md)       | 2. Sécurité & utilisateurs     | Done        |
| 03 | [Module Rendez-vous](03-module-rendez-vous.md)               | 3. Module Rendez-vous          | Done        |
| 04 | [Module Salle d'attente](04-module-salle-attente.md)                                     | 4. Module Salle d'attente      | Done |
| 05 | [Module Dossier patient](05-module-dossier-patient.md)                               | 5. Module Dossier patient      | Done        |
| 06 | [Module Ordonnance numérique](06-module-ordonnance.md)                                 | 6. Module Ordonnance numérique | Done        |
| 07 | [Administration](07-administration.md)                                                 | 7. Administration              | Done        |
| 08 | [Tests, docs & livraison](08-tests-docs.md)                                           | 8. Tests, docs & livraison     | In progress |

Rules for every plan:

- Keep the code simple and easy to read.
- Finish one step, check it works, commit, then start the next one.
- Move the Trello card to "En cours" when you start it and to "Terminé" when it is done.
