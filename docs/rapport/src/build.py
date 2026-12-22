"""Builds the project report: python build.py figs ../Rapport_Telemedecine.docx"""
import sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from lib import *

FIG = sys.argv[1]; OUTFILE = sys.argv[2]
R = Report(FIG)
d = R.d
C = WD_ALIGN_PARAGRAPH.CENTER

def chapitre(titre):
    R.br()
    R.chap += 1; R.fig = 0; R.tab = 0
    R.h(1, f"Chapitre {R.chap} : {titre}")

def capture(nom, legende, largeur=11.3):
    R.figure(nom, legende, largeur)

# =================================================================== COVER
R.cover_page(os.path.join(FIG, "garde.png"))

# =================================================================== FRONT MATTER
sec = R.new_section("lowerRoman", 1)
R.header_footer(sec, "Rapport de projet - Télémédecine")

R.front_title("Dédicace")
for t_ in ["À nos chers parents,", "pour leurs sacrifices, leur patience et leur soutien.",
           "À nos frères et sœurs,", "pour leurs encouragements constants.",
           "À nos amis et camarades de l'EMSI,", "avec qui nous avons partagé ces moments de travail.",
           "Nous dédions ce modeste travail."]:
    R.p(t_, align=C, size=14, italic=True, space_after=2)
R.front_title("Remerciements")
for t_ in ["Avant tout, nous remercions Dieu le Tout-Puissant de nous avoir donné la force et la patience d'accomplir ce travail.",
           "Nous remercions Pr. Hanae SBAI, qui a encadré ce projet, pour sa disponibilité et ses conseils tout au long de ce travail.",
           "Nous adressons nos remerciements au corps professoral et administratif de l'École Marocaine des Sciences de l'Ingénieur pour la qualité de la formation, ainsi qu'aux membres du jury qui ont accepté d'évaluer ce travail."]:
    R.p(t_, align=C, size=14, italic=True, space_after=8)
R.br()

R.front_title("Résumé")
R.p("Ce rapport présente la conception et la réalisation d'une application web de **télémédecine simplifiée**, dans le cadre du module de programmation avancée. Un patient prend rendez-vous avec un médecin, attend dans une salle d'attente virtuelle, puis retrouve son dossier médical et son ordonnance numérique. Le médecin gère ses disponibilités, appelle ses patients, complète le dossier et signe les ordonnances. L'administrateur gère les comptes, les spécialités et les médicaments.")
R.p("L'application est développée en Jakarta EE 10 (JSF, CDI, JPA, JTA, REST, WebSocket, Jakarta Security), déployée sur WildFly 42, avec une base PostgreSQL 17 exécutée dans Docker.")
R.p("**Mots clés :** télémédecine, Jakarta EE, WildFly, PostgreSQL, JPA, WebSocket, ordonnance numérique.", italic=True)
R.front_title("Abstract")
R.p("This report describes the design and implementation of a **simplified telemedicine** web application. A patient books an appointment with a doctor, waits in a virtual waiting room, then finds their medical record and digital prescription. The doctor manages their availability, calls patients, completes records and signs prescriptions. The administrator manages accounts, specialties and medicines.")
R.p("The application is built with Jakarta EE 10, deployed on WildFly 42, with a PostgreSQL 17 database running in Docker.")
R.p("**Keywords:** telemedicine, Jakarta EE, WildFly, PostgreSQL, JPA, WebSocket, digital prescription.", italic=True)
R.br()

R.front_title("Table des matières")
R.field(d.add_paragraph(), 'TOC \\o "1-2" \\h \\z \\u', "Clic droit → « Mettre à jour les champs ».")
R.br()
R.front_title("Liste des figures")
R.field(d.add_paragraph(), 'TOC \\h \\z \\t "FigureCaption,1"', "Clic droit → « Mettre à jour les champs ».")
R.front_title("Glossaire")
gl = [("API REST", "Interface web appelée avec des requêtes HTTP"), ("CDI", "Contexts and Dependency Injection : création et injection des objets"),
      ("JPA", "Jakarta Persistence : correspondance entre classes Java et tables"), ("JPQL", "Langage de requêtes sur les entités JPA"),
      ("JSF", "Jakarta Faces : pages web côté serveur"), ("JTA", "Jakarta Transactions : une opération réussit ou échoue en entier"),
      ("PBKDF2", "Algorithme de hachage des mots de passe"), ("SHA-256", "Empreinte d'un contenu, utilisée pour l'ordonnance"),
      ("WAR", "Web Application Archive : le fichier déployé"),
      ("WebSocket", "Connexion ouverte permettant au serveur d'envoyer des messages")]
R.table(None, ["Terme", "Signification"], [[f"**{a}**", b] for a, b in gl], widths=[3.5, 12.5])

# =================================================================== INTRODUCTION
sec = R.new_section("decimal", 1)
R.header_footer(sec, "Rapport de projet - Télémédecine")
R.h(1, "Introduction générale")
R.p("La télémédecine permet à un patient de consulter un médecin sans se déplacer. Elle demande cependant d'organiser plusieurs étapes : trouver un médecin disponible, réserver un créneau, attendre son tour, consulter, puis conserver une trace de la consultation et de la prescription.")
R.p("Ce projet consiste à réaliser une application web qui couvre ce parcours de bout en bout. Notre travail a porté sur :")
R.bullets(["l'analyse du besoin et la conception (cas d'utilisation, classes, base de données) ;",
           "le développement des modules rendez-vous, salle d'attente, dossier patient, ordonnance et administration ;",
           "la sécurité : authentification, rôles et accès limité à ses propres données ;",
           "les tests, la documentation et la préparation de la démonstration."])
R.p("Le rapport est organisé en quatre chapitres : le contexte du projet, l'analyse et la conception, les aspects techniques, puis la mise en œuvre.")

# =================================================================== CHAPTER 1
chapitre("Contexte général du projet")
R.h(2, "1.1 Cadre et problématique")
R.p("Ce projet est réalisé à l'EMSI, dans la filière Ingénierie Informatique et Réseaux, pour le module de programmation avancée. La problématique est la suivante : **comment offrir un parcours de consultation à distance simple, où chacun n'accède qu'à ses propres données ?**")
R.p("Sans outil adapté, les rendez-vous se prennent par téléphone, avec un risque de doubles réservations ; le patient ne sait pas quand son tour arrive ; le dossier est dispersé et une ordonnance papier peut être modifiée sans que cela se voie.")
R.h(2, "1.2 Solution proposée et objectifs")
R.table("Problèmes et réponses de l'application", ["Problème", "Réponse"],
        [["Doubles réservations", "Créneaux calculés par le serveur et index unique dans la base"],
         ["Attente sans visibilité", "Salle d'attente virtuelle avec position et mise à jour en direct"],
         ["Dossier dispersé", "Un dossier unique : antécédents, consultations, documents"],
         ["Ordonnance falsifiable", "Numéro unique et empreinte SHA-256 vérifiable"],
         ["Confidentialité", "Rôles et contrôle du propriétaire dans les services"]], widths=[4.5, 11.5])
R.p("Le périmètre est volontairement limité : le paiement en ligne, la messagerie et le flux vidéo sont exclus. Seul un lien de visioconférence est enregistré.")
R.h(2, "1.3 Démarche de travail")
R.p("Le travail a été découpé en phases. Chaque phase dispose d'un plan écrit, ses tâches sont suivies sur un tableau Trello, et le code est versionné avec Git sur GitHub. Une phase est terminée lorsque ses fonctions sont testées.")
R.table("Phases du projet", ["Phases", "Contenu"],
        [["1 et 2 : socle, sécurité", "Base de données, entités, connexion, rôles, profil"],
         ["3 et 4 : rendez-vous, salle d'attente", "Créneaux, agenda, file d'attente en temps réel"],
         ["5 et 6 : dossier, ordonnance", "Consultations, documents, signature, PDF"],
         ["7 et 8 : administration, livraison", "Comptes, catalogue, tests, documentation"]], widths=[6.5, 9.5])

# =================================================================== CHAPTER 2
chapitre("Analyse et conception")
R.h(2, "2.1 Besoins fonctionnels")
R.table("Besoins fonctionnels par module", ["Module", "Fonctions"],
        [["Comptes", "Inscription du patient, connexion, profil, mot de passe"],
         ["Rendez-vous", "Disponibilités, recherche d'un médecin, réservation, annulation, report"],
         ["Salle d'attente", "Rejoindre, position, quitter, appeler le patient"],
         ["Dossier patient", "Informations médicales, diagnostic, compte rendu, documents"],
         ["Ordonnance", "Rédaction, signature, annulation, vérification, PDF"],
         ["Administration", "Utilisateurs, spécialités, catalogue des médicaments"]], widths=[4.0, 12.0])
R.h(2, "2.2 Besoins non fonctionnels")
R.bullets(["**Sécurité :** mots de passe hachés et accès limité selon le rôle et le propriétaire ;",
           "**Cohérence :** une opération est enregistrée en entier ou pas du tout (transaction) ;",
           "**Simplicité :** un même menu sur tous les écrans et un code facile à lire ;",
           "**Réactivité :** la salle d'attente se met à jour sans action de l'utilisateur."])
R.h(2, "2.3 Règles de gestion")
R.bullets(["Un médecin ne peut pas avoir deux rendez-vous au même instant.",
           "Un patient possède un seul dossier médical, créé à son inscription.",
           "Un rendez-vous a au plus une entrée en salle d'attente et une consultation.",
           "Une ordonnance contient au moins une ligne et n'est visible du patient qu'après signature.",
           "Une ordonnance annulée reste dans l'historique."])
R.h(2, "2.4 Acteurs et cas d'utilisation")
R.p("Trois acteurs utilisent l'application : le **patient**, le **médecin** et l'**administrateur**. Tous doivent s'authentifier ; seul le patient peut créer lui-même son compte.")
R.figure("usecase.png", "Diagramme de cas d'utilisation", 7.8)
R.h(2, "2.5 Scénarios principaux")
R.p("**Prendre rendez-vous.** Le patient choisit un médecin et un créneau libre, puis saisit le motif. Le serveur vérifie de nouveau que le créneau est libre. Si deux patients réservent au même instant, la base refuse le second.")
R.figure("seq_rdv.png", "Diagramme de séquence : prise de rendez-vous", 11.5)
R.p("**Salle d'attente.** La salle ouvre 15 minutes avant l'heure du rendez-vous. Le patient la rejoint et voit sa position ; lorsque le médecin l'appelle, le rendez-vous passe en cours et la consultation est créée.")
R.figure("seq_attente.png", "Diagramme de séquence : salle d'attente virtuelle", 7.5)
R.p("**Émettre une ordonnance.** Pendant ou après la consultation, le médecin ajoute des médicaments du catalogue avec la posologie, la durée et la quantité. À la signature, l'application génère le numéro et l'empreinte, et le patient peut télécharger le PDF.")
R.h(2, "2.6 Cycle de vie d'un rendez-vous")
R.p("Un rendez-vous change d'état selon des règles précises ; toute autre transition est refusée par l'entité elle-même.")
R.figure("etats.png", "Diagramme d'états d'un rendez-vous", 15.0)
R.h(2, "2.7 Diagramme de classes")
R.p("Le modèle compte 13 entités. Patient et Médecin héritent d'Utilisateur : les informations communes sont enregistrées une seule fois.")
R.figure("classes.png", "Diagramme de classes (entités principales et attributs essentiels)", 12.0)
# =================================================================== CHAPTER 3
chapitre("Aspects techniques")
R.h(2, "3.1 Architecture")
R.p("L'application est un seul fichier WAR déployé sur WildFly. Elle est organisée en couches : chaque couche n'appelle que celle située en dessous.")
R.figure("architecture.png", "Architecture de l'application", 10.0)
R.table("Rôle de chaque paquetage", ["Paquetage", "Rôle"],
        [["web", "Classes reliées aux pages (admin, medecin, patient, commun)"], ["resource", "Adresses REST"],
         ["websocket", "Messages en temps réel de la salle d'attente"], ["service", "Règles de gestion et transactions"],
         ["repository", "Requêtes vers la base"], ["entity", "Classes Java correspondant aux tables"],
         ["security", "Connexion et utilisateur courant"]], widths=[3.5, 12.5])
R.h(2, "3.2 Technologies utilisées")
R.table("Technologies", ["Technologie", "Utilisation"],
        [["Java 21, Maven", "Langage et construction du projet"], ["Jakarta EE 10", "JSF, CDI, JPA, JTA, REST, WebSocket, Security"],
         ["WildFly 42", "Serveur d'application"], ["PostgreSQL 17, Docker", "Base de données et son conteneur"],
         ["OpenPDF", "Génération du PDF de l'ordonnance"], ["JUnit 5, Python", "Tests unitaires et scénario de bout en bout"],
         ["Git, GitHub, Trello", "Versions et suivi des tâches"]], widths=[4.5, 11.5])
R.h(2, "3.3 Sécurité")
R.p("La connexion utilise **Jakarta Security** avec un formulaire. Seuls les comptes actifs sont acceptés et les mots de passe sont conservés sous forme de hachage **PBKDF2**. La sécurité s'applique ensuite à deux niveaux.")
R.bullets(["**Les pages :** un dossier par rôle (/patient, /medecin, /admin), protégé dans web.xml.",
           "**Les données :** les services utilisent l'utilisateur connecté, jamais un identifiant envoyé par le navigateur, et vérifient le propriétaire avant de répondre."])
R.p("Il existe trois rôles. Le patient crée seul son compte (le serveur impose le rôle PATIENT) ; le médecin est créé uniquement par l'administrateur ; l'administrateur existe dans la base. Après la connexion, chacun arrive sur l'accueil de son rôle et ne voit que le menu de son rôle. L'adresse racine de l'application ouvre directement la page de connexion.")
R.p("Exemple : un patient obtient uniquement ses propres rendez-vous, car son identifiant vient de la connexion.")
R.code("""
public List<RendezVous> mesRendezVous() {
    currentUser.exigerPatient();
    return rendezVousRepository.findByPatient(currentUser.getId());
}
""")
R.p("Les documents déposés sont limités aux formats PDF, PNG et JPEG de 5 Mo au maximum, reconnus par leur contenu, et stockés hors de l'application web.")
R.h(2, "3.4 Calcul des créneaux libres")
R.p("La disponibilité du jour est découpée en créneaux de 20 minutes. Les créneaux passés sont retirés, et ceux qui chevauchent un rendez-vous non annulé sont marqués occupés. Ce calcul n'utilise pas la base, ce qui permet de le tester seul.")
R.h(2, "3.5 Signature de l'ordonnance")
R.p("Le numéro, le médecin, le patient, les dates et toutes les lignes, toujours triées dans le même ordre, sont réunis en un texte dont on calcule l'empreinte SHA-256. Recalculer cette empreinte permet de savoir si l'ordonnance a été modifiée. À chaque affichage, l'application recalcule l'empreinte : si elle correspond, la page indique « Contenu vérifié ». Il s'agit d'un contrôle d'intégrité et non d'une signature électronique légale.")
R.h(2, "3.6 Temps réel")
R.p("Les pages de la salle d'attente ouvrent une connexion WebSocket. Après chaque changement enregistré, le serveur envoie seulement le message « actualiser » : la page recharge alors ses données avec les contrôles habituels. Aucune donnée médicale ne circule dans ce message.")

# =================================================================== CHAPTER 4
chapitre("Mise en œuvre")
R.h(2, "4.1 Interfaces de l'application")
R.p("Les captures suivantes utilisent des données de test fictives. Le menu latéral reste fixe pendant le défilement de la page.")
R.p("**Connexion.** Chaque utilisateur est dirigé vers l'accueil correspondant à son rôle.")
capture("01-connexion.png", "Page de connexion")
R.p("**Recherche d'un médecin.** Le patient filtre par spécialité, date ou nom.")
capture("02-recherche-medecin.png", "Recherche d'un médecin")
R.p("**Salle d'attente.** Le patient suit sa position et son temps d'attente estimé.")
capture("03-salle-attente.png", "Salle d'attente virtuelle du patient")
R.p("**Agenda du médecin.** Il voit ses rendez-vous du jour et appelle le patient suivant.")
capture("04-agenda-medecin.png", "Agenda et file d'attente du médecin")
R.p("**Dossier patient.** Les informations médicales, consultations et documents sont réunis.")
capture("05-dossier-patient.png", "Dossier médical d'un patient")
R.p("**Nouvelle ordonnance.** Le médecin ajoute les lignes de prescription.")
capture("06-nouvelle-ordonnance.png", "Rédaction d'une ordonnance")
capture("07-ordonnance.png", "Ordonnance signée")
R.p("**Administration.** L'administrateur gère les comptes des utilisateurs.")
capture("08-administration.png", "Gestion des utilisateurs")
R.h(2, "4.2 Tests")
R.p("Les règles de gestion sont vérifiées par **24 tests unitaires** JUnit. Un scénario automatique parcourt ensuite l'application déployée, de l'inscription au PDF de l'ordonnance, puis contrôle les refus d'accès.")
R.table("Tests réalisés", ["Test", "Ce qui est vérifié"],
        [["Créneaux", "Découpage, créneaux passés et occupés"], ["Rendez-vous et salle d'attente", "Changements d'état autorisés et heure d'ouverture"],
         ["Ordonnance", "Règles de prescription et empreinte"], ["Documents", "Type et nom des fichiers"],
         ["Scénario complet", "Parcours patient et médecin, puis refus"]], widths=[5.0, 11.0])
R.h(2, "4.3 Déploiement")
R.p("La base démarre avec Docker, qui crée les tables et charge les données de test. WildFly est configuré une seule fois (source de données et sécurité), puis le projet est construit et déployé.")
R.code("""
docker compose up -d
./wildfly/setup-datasource.sh      # une seule fois
./wildfly/setup-security.sh        # une seule fois
./mvnw clean package
jboss-cli.sh --connect --command="deploy target/telemedicine.war"
""")
R.p("L'application est alors accessible à l'adresse http://localhost:8080/telemedicine/.")
R.h(2, "4.4 Documentation")
R.p("Le dossier docs contient des pages HTML qui expliquent le projet : présentation avec captures, entités, API REST, sécurité et rôles, règles métier des services et temps réel de la salle d'attente.")

# =================================================================== CONCLUSION
R.br()
R.h(1, "Conclusion générale et perspectives")
R.p("Ce projet a permis de réaliser une application de télémédecine qui couvre le parcours complet : prise de rendez-vous, salle d'attente, consultation, dossier médical et ordonnance numérique, avec un espace d'administration.")
R.p("Il nous a permis de mettre en pratique Jakarta EE : l'organisation en couches, la persistance avec JPA, les transactions, la sécurité par rôles et le temps réel avec WebSocket. La principale leçon est que protéger les pages ne suffit pas : chaque service doit vérifier à qui appartiennent les données.")
R.p("L'application présente des limites : la visioconférence n'est pas intégrée (seul un lien d'exemple est enregistré) et l'empreinte de l'ordonnance n'est pas une signature légale. Les perspectives sont :")
R.bullets(["intégrer un service de visioconférence ;", "envoyer des rappels de rendez-vous par e-mail ;",
           "utiliser une signature électronique certifiée ;", "ajouter le paiement en ligne et une application mobile ;",
           "héberger l'application en HTTPS sur un serveur."])
R.h(2, "Webographie")
R.numbered(["Jakarta EE 10, spécifications : https://jakarta.ee/specifications/",
            "Documentation de WildFly : https://docs.wildfly.org/",
            "Documentation de PostgreSQL 17 : https://www.postgresql.org/docs/17/",
            "OpenPDF : https://github.com/LibrePDF/OpenPDF",
            "JUnit 5 : https://junit.org/junit5/"])

R.update_fields_on_open()
d.core_properties.title = "Rapport de projet - Télémédecine"
d.core_properties.author = "Abdelhay ZAADADDI, Oussama CHECKROUN"
d.save(OUTFILE)
print(OUTFILE)
