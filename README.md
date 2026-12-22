# CreatorHub : plateforme de créateurs de contenu

Projet de fin de module **Java avancé** (EMSI, 4IIR), sujet n°21 : *Plateforme de créateurs de contenu : abonnements, pourboires, statistiques d'audience, paiements.*

- **Équipe :** Abderrahmane Zarria, Taha Hadid, Adam Ait Lahssaine
- **Encadrante :** Pr. Hanaa Sbaai
- **Technologies :** Java 17, Jakarta EE 10 (Servlets 6, JSP 3.1, JSTL 3), JPA 3.1 / Hibernate 6, Bean Validation 3, MySQL 8, Maven, Tomcat 10.1

## Présentation

Les **créateurs** publient du contenu (articles, images, vidéos, audio) gratuit ou réservé à leurs abonnés, et définissent des **plans d'abonnement** par niveaux. Les **fans** s'abonnent, renouvellent ou annulent, envoient des **pourboires** et commentent. Chaque paiement est soumis à une **commission de 15 %** prélevée par la plateforme. Les créateurs suivent leur **audience** (vues, abonnés) et leurs **revenus** dans un tableau de bord, et l'**administrateur** gère les utilisateurs, modère les contenus signalés et consulte toutes les transactions.

### Exigences du sujet couvertes

| Exigence | Réalisation |
|---|---|
| Authentification, au moins 2 rôles | 3 rôles : `ADMIN`, `CREATOR`, `FAN` (+ visiteur non connecté). Filtre d'accès par rôle |
| CRUD sur au moins 4 entités | Utilisateurs (admin), Contenus et Plans (créateur), Abonnements (souscrire / renouveler / annuler), Commentaires |
| Règle métier non triviale | Accès premium par niveau, commission, unicité des abonnements actifs, expiration automatique (voir ci-dessous) |
| Tableau de bord + statistiques | Tableau de bord créateur et administrateur, graphiques Chart.js |
| Gestion propre des erreurs | Exceptions métier, validation Bean Validation, pages d'erreur 403 / 404 / 500, messages utilisateur, journalisation |
| Recherche, filtres, export | Recherche de créateurs, filtres par type ou rôle, filtres des transactions par date / type / statut, export **CSV** |
| Sécurité | Mots de passe hachés PBKDF2 (sel aléatoire), jeton **CSRF**, protection XSS (`fn:escapeXml`), nouvelle session à la connexion |

### Règles métier

1. **Accès au contenu premium** (`Content.isAccessibleBy`) : un contenu premium n'est visible que par un fan qui a un abonnement **actif** chez ce créateur, d'un **niveau ≥ niveau minimal** du contenu. Le propriétaire et l'administrateur y ont toujours accès.
2. **Commission** (`Payment.computeCreatorShare`) : 15 % de chaque paiement revient à la plateforme, arrondi au centime. Le créateur reçoit le reste. Le taux se change avec la variable `PLATFORM_COMMISSION_RATE`.
3. **Unicité** : un fan ne peut pas avoir deux abonnements actifs au même plan.
4. **Expiration** : un abonnement dure 1 mois. Une tâche planifiée passe chaque heure les abonnements échus à `EXPIRED`. Le renouvellement prolonge un abonnement actif ou en redémarre un échu.
5. **Plans** : un seul plan actif par niveau et par créateur. Un plan qui a déjà des abonnés est **archivé** au lieu d'être supprimé.
6. **Comptes** : un utilisateur qui a un historique (paiements, abonnements, contenus) ne peut pas être supprimé, seulement désactivé. Un administrateur ne peut ni se supprimer ni retirer son propre rôle.

## Architecture

```
src/main/java/ma/emsi/creatorplatform/
├── model/        Entités JPA (User, Content, SubscriptionPlan, Subscription, Tip, Payment, Comment, ContentView) + énumérations
├── dao/          Accès aux données (GenericDao + un DAO par entité, requêtes JPQL)
├── service/      Logique métier et transactions (Auth, User, Content, Plan, Subscription, Tip, Payment, Stats)
├── web/servlet/  Contrôleurs (Servlets) : Home, Auth, Profile, Explore, Content, Fan, Creator, Admin
├── web/filter/   Encodage, CSRF, contrôle d'accès par rôle
├── exception/    BusinessException, NotFoundException, AccessDeniedException
└── util/         JpaUtil, PasswordHasher, ValidationUtil, CsvWriter, Formatters, Json, AppConfig
src/main/webapp/WEB-INF/views/   Vues JSP (layout, fan/, creator/, admin/)
database/schema.sql              Création de la base + données de démonstration
docs/                            Rapport, présentation et diagrammes UML
```

Le paiement passe par l'interface `PaymentGateway`. L'implémentation `SimulatedPaymentGateway` ne collecte **aucune donnée bancaire**, car il s'agit d'un projet académique.

## Prérequis

- JDK **17** ou plus
- Maven **3.8+**
- MySQL **8**
- Apache Tomcat **10.1** (Jakarta EE 10). Tomcat 9 ne convient pas, car il utilise `javax.*`.

## Lancement le plus simple (Windows)

1. Exécuter `database/schema.sql` une fois dans MySQL Workbench (ou `mysql -u root -p < database/schema.sql`).
2. Dans PowerShell, à la racine du projet :
   ```powershell
   powershell -ExecutionPolicy Bypass -File .\run.ps1
   ```
   Le script trouve tout seul un JDK 17+ et Maven (installation normale, IntelliJ IDEA, Android Studio), demande l'utilisateur et le mot de passe MySQL, puis lance le site sur <http://localhost:8080/>.

## Installation et lancement

1. **Créer la base de données** avec le schéma et les données de démo :
   ```bash
   mysql -u root -p < database/schema.sql
   ```
2. **Configurer la connexion** si besoin. Par défaut : `jdbc:mysql://localhost:3306/creator_platform`, utilisateur `root`, mot de passe vide. Pour changer, définir les variables d'environnement avant de lancer Tomcat :
   ```bash
   # Windows (PowerShell)
   $env:DB_URL="jdbc:mysql://localhost:3306/creator_platform?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"
   $env:DB_USER="root"
   $env:DB_PASSWORD="votre_mot_de_passe"
   ```
   Variables disponibles : `DB_URL`, `DB_USER`, `DB_PASSWORD`, `DB_DRIVER`, `DB_SCHEMA_MODE` (`update` par défaut), `PLATFORM_COMMISSION_RATE` (`0.15` par défaut).
3. **Compiler et tester :**
   ```bash
   mvn clean package
   ```
4. **Déployer** `target/plateforme-createurs.war` dans le dossier `webapps/` de Tomcat 10.1, puis ouvrir <http://localhost:8080/plateforme-createurs/>.

   Autre option, sans installer Tomcat : `mvn jetty:run`, puis <http://localhost:8080/>.

   Dans IntelliJ IDEA : *Run > Edit Configurations > Tomcat Server > Local*, puis déployer l'artefact `plateforme-createurs:war exploded`.

### Démo rapide sans MySQL (H2 en mémoire)

```bash
DB_URL="jdbc:h2:mem:creator;MODE=MySQL;DB_CLOSE_DELAY=-1" DB_DRIVER=org.h2.Driver DB_USER=sa DB_SCHEMA_MODE=create mvn jetty:run
```
La base est alors vide : créez des comptes via la page d'inscription.

## Comptes de test

Mot de passe de **tous** les comptes : `Demo1234`

| Rôle | Identifiant | Ce qu'il permet de voir |
|---|---|---|
| Administrateur | `admin` | Tableau de bord global, utilisateurs, modération (1 contenu signalé), transactions + export CSV |
| Créateur | `sara_cuisine` | Plans Bronze (niv. 1) et Or (niv. 2), contenus premium, revenus et pourboires |
| Créateur | `yassine_tech` | Plans Supporter (niv. 1) et Mentor (niv. 3) |
| Créateur | `lina_music` | Plan Fan club, contenus audio |
| Fan | `omar_fan` | Abonné Or chez sara (accès à tout) et Supporter chez yassine |
| Fan | `nadia_fan` | Abonnée Bronze chez sara : la masterclass (niv. 2) reste verrouillée |
| Fan | `karim_fan` | Un abonnement expiré (à renouveler) et un abonnement actif |
| Fan | `salma_fan` | Un abonnement annulé et un paiement refusé dans l'historique |

### Scénario de démonstration conseillé

1. Se connecter en `nadia_fan`, ouvrir *Masterclass : pâtisseries de l'Aïd* : le contenu est verrouillé (niveau 2 requis).
2. S'abonner au plan **Or** : paiement simulé, puis accès immédiat au contenu.
3. Envoyer un pourboire à `sara_cuisine`.
4. Se connecter en `sara_cuisine` : nouveaux revenus nets (après 15 % de commission), graphiques, export CSV.
5. Se connecter en `admin` : transactions filtrées par date, modération du contenu signalé.

## Tests

```bash
mvn test
```
Les tests unitaires (`src/test/java`) couvrent les règles métier : accès premium par niveau, durée, renouvellement et expiration des abonnements, calcul et arrondi de la commission, hachage des mots de passe, échappement CSV et JSON.

## Livrables

- Code source : ce dépôt
- Diagrammes de cas d'utilisation et de classes : `docs/diagrammes/`
- Modèle de données et script SQL : `database/schema.sql`
- Rapport : `docs/Rapport-Final.pdf` / `.docx`
- Présentation de soutenance : `docs/Presentation-Soutenance.pptx`
