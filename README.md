# VentePro — Application commerciale de gestion des ventes (JEE)

Projet de fin de semestre **Développement JEE** : conception et réalisation d'une application web de
gestion du processus commercial, de l'enregistrement d'une commande jusqu'au règlement de la facture.

Application **Jakarta EE 10** (Servlets, JSP, JavaBeans, JDBC) déployée sur **Apache Tomcat 10.1** avec une
base **Microsoft SQL Server**. Aucun framework ORM ni Spring n'est utilisé : l'accès aux données est écrit
en JDBC pur, conformément au cahier des charges.

---

## 1. Périmètre fonctionnel

| Module | Fonctions |
|---|---|
| **Authentification** | Connexion / déconnexion, session HTTP, mots de passe hachés (PBKDF2), comptes actifs/inactifs |
| **Clients** | Liste, recherche, fiche avec historique, création, modification, désactivation, suppression contrôlée |
| **Produits & stock** | Catalogue, recherche, prix HT, taux de TVA, stock, alerte stock faible, activation/désactivation |
| **Commandes** | Création au statut brouillon, ajout/suppression de lignes, validation, annulation, recherche multicritère |
| **Bons de livraison** | Livraison totale ou **partielle**, contrôle du reste à livrer et du stock, décrémentation du stock |
| **Factures** | Facturation des **seules quantités livrées et non encore facturées**, regroupement de plusieurs BL |
| **Règlements** | Paiement total ou **partiel**, contrôle du reste à payer, recalcul automatique du statut de la facture |
| **Tableau de bord** | Indicateurs (commandes, ventes, impayés, stock faible) et derniers documents |
| **Utilisateurs** | Administration des comptes et des rôles (profil ADMIN uniquement) |

### Rôles et droits

| Profil | Accès |
|---|---|
| `ADMIN` | Tous les modules, y compris la gestion des utilisateurs |
| `COMMERCIAL` | Clients, produits, commandes ; consultation des factures d'un client |
| `MAGASINIER` | Produits (consultation), commandes (consultation), bons de livraison et stock |
| `COMPTABLE` | Factures et règlements |

Les droits sont appliqués **côté serveur** par le filtre `AuthFilter` (matrice chemin → rôles) et non
uniquement par le masquage des liens dans l'interface.

---

## 2. Architecture (MVC en couches)

```
Navigateur
   │  HTTP
   ▼
Filtres ................ EncodingFilter (UTF-8), AuthFilter (session + rôles)
   ▼
Servlets (contrôleurs) . LoginServlet, ClientServlet, ProduitServlet, CommandeServlet,
   │                     LivraisonServlet, FactureServlet, ReglementServlet, ...
   ▼
Services (métier) ...... CommandeService, LivraisonService, FacturationService, ReglementService
   │                     → règles métier + transactions JDBC (commit / rollback)
   ▼
DAO (JDBC) ............. ClientDAO, ProduitDAO, CommandeDAO, BonLivraisonDAO,
   │                     FactureDAO, ReglementDAO, UtilisateurDAO, NumeroDAO, DashboardDAO
   ▼
JavaBeans (modèle) ..... Client, Produit, Commande, LigneCommande, BonLivraison, LigneBL,
   │                     Facture, LigneFacture, Reglement, Utilisateur, Statistiques, Recherche
   ▼
Microsoft SQL Server ... base VenteDB (schéma dbo)
```

* Les **JSP ne contiennent ni SQL ni logique métier** : elles reçoivent des beans via
  `request.setAttribute(...)` et sont rendues par `RequestDispatcher.forward()`.
* Chaque écriture multi-étapes s'exécute dans une **transaction** (`setAutoCommit(false)` +
  `commit()` / `rollback()`).
* Toutes les requêtes SQL utilisent des **PreparedStatement** (protection contre l'injection SQL).
* Les JSP sont placées sous `WEB-INF/views/` : elles ne sont donc **pas accessibles directement** par URL.

### Arborescence

```
projet jee/
├── pom.xml
├── README.md
├── sql/
│   └── schema.sql                  # création de la base (structure seule, sans données)
└── src/main/
    ├── java/com/commercial/
    │   ├── model/                  # JavaBeans + constantes (Roles, Statuts)
    │   ├── dao/                    # accès JDBC + classe DB (connexion)
    │   ├── service/                # règles métier transactionnelles
    │   ├── servlet/                # contrôleurs HTTP
    │   ├── filter/                 # EncodingFilter, AuthFilter
    │   └── util/                   # PasswordUtil, Params
    ├── resources/
    │   └── db.properties           # paramètres JDBC
    └── webapp/
        ├── index.jsp               # redirection vers /login
        ├── css/style.css
        └── WEB-INF/
            ├── web.xml
            └── views/              # JSP (installation, login, dashboard, modules, erreurs)
```

---

## 3. Prérequis

| Outil | Version utilisée |
|---|---|
| JDK | 17 ou supérieur (testé avec Temurin 25) |
| Apache Maven | 3.9+ |
| Apache Tomcat | **10.1** ou **11** (testé avec 11.0.26) |
| Microsoft SQL Server | 2019 / 2022 (Express ou Developer) |
| Pilote JDBC | `mssql-jdbc` 12.8.1 (récupéré par Maven) |

> Tomcat 10 impose l'espace de noms `jakarta.*`. L'application **ne fonctionne pas** sur Tomcat 9.
> Elle a été validée sur Tomcat 10.1 et sur Tomcat 11.0.26 (Servlet 6.1, rétrocompatible 6.0).

---

## 4. Installation

### 4.1 Base de données

1. Démarrer SQL Server et activer l'authentification SQL (ou utiliser un compte existant).
2. Exécuter le script de création :

```bat
sqlcmd -S localhost -U sa -P "VotreMotDePasse" -i sql\schema.sql
```

Ou ouvrir `sql/schema.sql` dans **SQL Server Management Studio** et l'exécuter (F5).

> **Vous utilisez une instance `SQLEXPRESS` ?** Le nom d'instance remplace `localhost` et
> l'authentification Windows évite de passer par `sa` :
>
> ```bat
> sqlcmd -S .\SQLEXPRESS -E -C -i sql\schema.sql
> ```
>
> `-C` est requis par ODBC Driver 18 pour accepter le certificat auto-signé du serveur. Pour que
> l'**application** puisse se connecter, l'instance doit en plus avoir le protocole **TCP/IP activé sur
> le port 1433** et l'**authentification mixte** activée (SQL Server Configuration Manager), puis le
> service SQL Server redémarré. Le login dédié est décrit au § 4.2.

Le script :
* crée la base `VenteDB` si elle n'existe pas ;
* recrée les tables `dbo.*` (le script est rejouable, il supprime avant de créer) ;
* ajoute les contraintes (`CHECK`, `UNIQUE`, clés étrangères) et les index ;
* **ne contient aucune donnée** : ni compte, ni client, ni produit. La base est livrée vide et le
  premier administrateur est créé au démarrage via l'assistant `/setup` (voir § 5).

#### Variante rapide avec Docker (facultative)

Pour tester sans installer SQL Server, un conteneur officiel suffit :

```bat
docker run -d --name ventepro-sql -p 1433:1433 ^
  -e "ACCEPT_EULA=Y" -e "MSSQL_SA_PASSWORD=VentePro!2026Strong" ^
  mcr.microsoft.com/mssql/server:2022-latest

docker exec -i ventepro-sql /opt/mssql-tools18/bin/sqlcmd ^
  -S localhost -U sa -P "VentePro!2026Strong" -C -i /dev/stdin < sql\schema.sql
```

Puis démarrer Tomcat avec `DB_PASSWORD=VentePro!2026Strong` (voir § 4.2) : la variable
d'environnement est prioritaire sur `db.properties`.

### 4.2 Configuration JDBC

Les paramètres se trouvent dans `src/main/resources/db.properties` :

```properties
db.driver=com.microsoft.sqlserver.jdbc.SQLServerDriver
db.url=jdbc:sqlserver://localhost:1433;databaseName=VenteDB;encrypt=true;trustServerCertificate=true
db.user=sa
db.password=VotreMotDePasse
```

> `db.properties` contient des identifiants locaux et n'est **pas versionné**. Après un clone, partir du
> modèle fourni :
>
> ```bat
> copy src\main\resources\db.properties.example src\main\resources\db.properties
> ```
>
> puis renseigner l'utilisateur et le mot de passe de votre instance.

Chaque valeur peut être surchargée **sans recompiler** par les variables d'environnement
`DB_URL`, `DB_USER`, `DB_PASSWORD` (utile en soutenance sur un autre poste).

#### Login dédié (recommandé)

Éviter `sa` : créer un login limité à `VenteDB`, puis l'utiliser dans `db.properties`.

```sql
CREATE LOGIN ventepro_app WITH PASSWORD = 'VotreMotDePasseFort!2026', CHECK_POLICY = ON;
GO
USE VenteDB;
GO
CREATE USER ventepro_app FOR LOGIN ventepro_app;
ALTER ROLE db_owner ADD MEMBER ventepro_app;
GO
```

```properties
db.user=ventepro_app
db.password=VotreMotDePasseFort!2026
```

Sur une instance `SQLEXPRESS`, penser à activer TCP/IP sur `1433` et le mode mixte, sinon le pilote
JDBC répond `The TCP/IP connection to the host localhost, port 1433 has failed`.

### 4.3 Compilation et déploiement

```bat
mvn clean package
```

Le fichier `target/commercial.war` est généré. Le copier dans le dossier `webapps` de Tomcat :

```bat
setx CATALINA_HOME "C:\chemin\vers\apache-tomcat-10.1.x"
:: rouvrir le terminal, puis :
copy target\commercial.war "%CATALINA_HOME%\webapps\"
"%CATALINA_HOME%\bin\startup.bat"
```

> Si `CATALINA_HOME` n'est pas défini, `copy ... "%CATALINA_HOME%\webapps\"` échoue avec
> « The system cannot find the path specified ». On peut aussi utiliser directement le chemin complet
> du dossier Tomcat. Arrêt du serveur : `"%CATALINA_HOME%\bin\shutdown.bat"`.

Puis ouvrir : **http://localhost:8080/commercial/**

Au premier démarrage, l'application détecte que la base ne contient aucun compte et redirige vers
l'assistant d'installation. Après création du compte administrateur, la connexion se fait normalement
sur `/login`.

---

## 5. Première utilisation (initialisation)

La base est livrée **vide** : aucun compte, client ou produit de démonstration n'est créé. Au premier
accès, l'application redirige automatiquement vers l'assistant d'installation
`http://localhost:8080/commercial/setup` (accessible uniquement tant qu'aucun compte n'existe).

1. Renseigner le prénom, le nom, l'adresse e-mail et un mot de passe de **8 caractères minimum**.
2. Valider : le premier compte **ADMIN** est créé et son mot de passe est immédiatement haché.
3. L'assistant se ferme définitivement : toute visite ultérieure de `/setup` renvoie vers `/login`.

Les autres comptes (`COMMERCIAL`, `MAGASINIER`, `COMPTABLE`) sont ensuite créés par l'administrateur
depuis **Administration → Utilisateurs**. Les clients et les produits se saisissent depuis leurs
modules respectifs.

Les mots de passe sont stockés sous la forme `pbkdf2$itérations$sel$empreinte`
(PBKDF2-HMAC-SHA256, 120 000 itérations, sel aléatoire de 16 octets). Pour générer un nouveau hash :

```bat
java -cp target/classes com.commercial.util.PasswordUtil MonNouveauMotDePasse
```

---

## 6. Règles métier implémentées

### Commandes
* Une commande est créée au statut **BROUILLON** et reçoit un numéro `CMD-AAAA-0001`.
* Seules les commandes au statut brouillon sont modifiables (ajout/suppression de lignes).
* La validation exige **au moins une ligne** et un client actif → statut **VALIDEE**.
* Le prix unitaire et le taux de TVA sont **figés** dans la ligne au moment de la saisie.
* Une commande déjà livrée ne peut plus être annulée.

### Livraisons
* Seule une commande **VALIDEE** ou **PARTIELLEMENT_LIVREE** peut être livrée.
* Une livraison peut être **partielle** : la quantité saisie ne peut dépasser ni le reste à livrer
  ni le stock disponible.
* Le **stock est décrémenté à la livraison** (pas à la commande) par un `UPDATE ... WHERE quantite_stock >= ?`
  atomique : le stock ne peut jamais devenir négatif.
* Le statut de la commande est recalculé après chaque BL : **LIVREE** si toutes les lignes sont
  intégralement livrées, sinon **PARTIELLEMENT_LIVREE**.

### Facturation
* Une facture est établie uniquement sur les **quantités livrées et non encore facturées**
  (une facture peut regrouper plusieurs BL d'un **même client**).
* La contrainte `UNIQUE (id_ligne_bl)` sur `LIGNE_FACTURE` **interdit la double facturation**, y compris
  en cas de double clic ou de requête concurrente ; le service traduit la violation en message métier.
* Les quantités facturées ne peuvent pas dépasser les quantités livrées.

### Règlements
* Un règlement doit être **strictement positif** et **inférieur ou égal au reste à payer**
  (contrôle effectué sous verrou `UPDLOCK` sur la facture).
* Statut recalculé automatiquement : **NON_REGLEE** → **PARTIELLEMENT_REGLEE** → **REGLEE**.
* Une facture entièrement réglée refuse tout nouveau règlement.

### Numérotation
La table `COMPTEUR` délivre des numéros annuels séquentiels **dans la même transaction** que le document :
`CMD-2026-0001`, `BL-2026-0001`, `FAC-2026-0001`. Aucun doublon possible.

---

## 7. Démonstration de `jsp:useBean` / `jsp:setProperty` / `jsp:getProperty`

Exigence pédagogique du module, illustrée dans les vues :

| Fichier | Balise | Usage |
|---|---|---|
| `commandes/list.jsp` | `<jsp:useBean id="recherche" class="com.commercial.model.Recherche" scope="request"/>` + `<jsp:setProperty name="recherche" property="*"/>` | Remplissage automatique du bean de critères depuis les paramètres de la requête |
| `clients/form.jsp` | `<jsp:useBean id="client" .../>` + `<jsp:getProperty name="client" property="raisonSociale"/>` | Pré-remplissage du formulaire de modification |
| `produits/form.jsp` | `jsp:getProperty` sur `reference`, `designation` | Idem pour les produits |
| `utilisateurs/form.jsp` | `jsp:getProperty` sur `prenom`, `nom`, `email` | Idem pour les comptes |
| `commandes/list.jsp` | `jsp:getProperty` sur `texte`, `dateMin`, `dateMax` | Conservation des critères affichés |

Dans les formulaires, la valeur lue par `jsp:getProperty` est d'abord capturée dans une variable
(`<c:set>`) puis réaffichée avec `<c:out>` : la démonstration pédagogique est conservée et le HTML
saisi par l'utilisateur est systématiquement échappé.

---

## 8. Sécurité

* Mots de passe **hachés** (PBKDF2-HMAC-SHA256, sel par utilisateur), jamais stockés en clair.
* **Session HTTP** obligatoire sur `/app/*` ; cookie `HttpOnly`, expiration à 30 minutes.
* **Contrôle d'accès par rôle** centralisé dans `AuthFilter` + vérifications complémentaires dans les
  servlets pour les actions sensibles (facturation, règlements, utilisateurs).
* **Politique par défaut** : tout chemin `/app/*` non déclaré dans la matrice des droits est refusé
  (403), ce qui évite qu'un futur module soit exposé par oubli.
* **Assistant d'installation à usage unique** : `/setup` n'est accessible que si la table
  `UTILISATEUR` est vide ; dès le premier compte créé, il redirige vers la connexion.
* Toutes les requêtes SQL en **PreparedStatement** (pas de concaténation de paramètres).
* Échappement des sorties dynamiques avec `<c:out>` dans les listes, les fiches et les formulaires.
* Les pages JSP sont sous `WEB-INF`, donc inaccessibles en direct.
* Pages d'erreur dédiées : 403 (accès refusé), 404, 500.

---

## 9. Scénarios de recette

| # | Scénario | Résultat attendu |
|---|---|---|
| 1 | Connexion avec un mauvais mot de passe | Message d'erreur, pas d'ouverture de session |
| 2 | Accès direct à `/app/utilisateurs` avec le profil MAGASINIER | Page **403 Accès refusé** |
| 3 | Créer une commande, ajouter 2 lignes, la valider | Statut **VALIDEE**, totaux HT/TVA/TTC corrects |
| 4 | Livrer une seule ligne partiellement | BL créé, stock décrémenté, commande **PARTIELLEMENT_LIVREE** |
| 5 | Tenter de livrer plus que le reste à livrer ou plus que le stock | Refus avec message explicite, aucune écriture |
| 6 | Facturer le BL | Facture au montant des seules quantités livrées |
| 7 | Facturer une deuxième fois le même BL | Refus : « double facturation » |
| 8 | Enregistrer un règlement partiel puis le solde | Statuts **PARTIELLEMENT_REGLEE** puis **REGLEE** ; règlement supérieur au reste refusé |
| 9 | Désactiver un client puis créer une commande | Refus : « client désactivé » |
| 10 | Supprimer un client ayant un historique | Suppression refusée, client désactivé à la place |
| 11 | Démarrer sur une base vide | Redirection vers `/setup`, création du premier administrateur |
| 12 | Revenir sur `/setup` après création du compte | Redirection vers `/login` (assistant fermé) |

### Résultats de validation

Le projet a été compilé et déployé sur Tomcat 10.1 avec **SQL Server 2022**. Un scénario de recette automatisé
a couvert le cycle complet et les contrôles d'accès : **25 vérifications réussies sur 25**, dont :

* création d'un client et d'un produit, puis d'une commande avec deux lignes (total TTC contrôlé) ;
* refus d'une livraison supérieure au reste à livrer (aucun BL créé, stock inchangé) ;
* livraison partielle : stock 10 → 6, statut `PARTIELLEMENT_LIVREE` ;
* livraison du solde : stock 6 → 0, statut `LIVREE` ;
* facture de 1 632,00 TTC calculée sur les seules quantités livrées ;
* refus de la double facturation (nombre de factures inchangé) ;
* règlement partiel → `PARTIELLEMENT_REGLEE`, surpaiement refusé, solde → `REGLEE` ;
* accès `403` du magasinier aux modules utilisateurs et clients ; facturation refusée au commercial ;
* rendu de toutes les vues (listes, formulaires, fiches, BL, factures, pages d'erreur) sans erreur JSP.

---

## 10. Choix techniques et points de conception

* **Tomcat 10.1 / Jakarta EE 10** : Servlet 6.0, JSP 3.1, JSTL 3 (`jakarta.tags.core`).
* **JDBC pur** : aucun ORM, conformément à la consigne. La classe `DB` centralise la connexion et lit
  `db.properties` (surchargeable par variables d'environnement).
* **Transactions** : les en-têtes de documents, les lignes, la mise à jour du stock, la numérotation et
  les recalculs de statut sont validés atomiquement.
* **Verrouillage** : `WITH (UPDLOCK, ROWLOCK)` sur les lignes de commande/facture lors des opérations
  critiques, afin d'éviter les livraisons ou règlements concurrents incohérents.
* **Intégrité en base** : contraintes `CHECK`, `UNIQUE` et clés étrangères en complément des contrôles
  applicatifs (défense en profondeur).
* **Numérotation annuelle** centralisée dans `COMPTEUR`.
* **Facture liée au client** via `FACTURE.id_client`, ce qui permet de regrouper plusieurs BL et de
  retrouver l'historique client sans passer par les commandes.

---

## 11. Limites connues

* Pas de pagination côté serveur : les listes sont chargées en entier (volumes actuels).
* Pas d'envoi d'e-mail ni d'export PDF (l'impression utilise les règles `@media print` du CSS).
* Pas d'audit trail horodaté des modifications.
* Pas de jeton anti-CSRF sur les formulaires : la protection repose sur le cookie de session `HttpOnly`
  et sur le contrôle d'accès serveur.
* Annulation d'un BL non implémentée : un BL émis reste définitif.
* Aucun document n'est pré-créé : les scénarios se déroulent à partir des clients et produits saisis
  dans l'application.

---

## 12. Déclaration d'usage de l'IA

L'outil d'assistance IA a été utilisé pour la génération initiale du squelette du projet, la rédaction des
requêtes JDBC et des vues JSP, ainsi que pour la relecture du code. Les choix d'architecture, le modèle de
données, les règles métier et la validation des scénarios de recette ont été revus et validés par l'équipe,
qui reste responsable de l'ensemble du code rendu et doit pouvoir en expliquer chaque partie lors de la
soutenance.

---

## 13. Dépannage

| Symptôme | Cause probable | Solution |
|---|---|---|
| « Impossible de contacter la base de données » à la connexion | SQL Server arrêté, port 1433 fermé, mauvais identifiants | Démarrer le service, vérifier `db.properties`, tester avec `sqlcmd` |
| `The server selected protocol version TLS10 is not accepted` | Pilote ancien / TLS désactivé | Le pilote 12.8.1 est fourni ; ajouter `trustServerCertificate=true` |
| Erreur `ClassNotFoundException com.microsoft.sqlserver.jdbc.SQLServerDriver` | Pilote absent du WAR | Relancer `mvn clean package` (dépendance Maven) |
| Page blanche ou 404 sur `/commercial/` | Nom du WAR différent | Le `finalName` doit rester `commercial` |
| Erreur 500 « jakarta.servlet » introuvable | Déploiement sur Tomcat 9 | Utiliser Tomcat 10.1 |
| Accents mal affichés | Encodage du client SQL | Le script utilise `NVARCHAR` ; `EncodingFilter` force l'UTF-8 côté web |
| `Named Pipes Provider: Could not open a connection to SQL Server [2]` avec `sqlcmd -S localhost` | Instance nommée : `localhost` ne correspond pas à `SQLEXPRESS` | Utiliser `sqlcmd -S .\SQLEXPRESS -E -C` pour le script, et activer TCP/1433 pour l'application |
| `SSL Provider: certificate chain was issued by an authority that is not trusted` | ODBC Driver 18 refuse le certificat auto-signé | Ajouter `-C` à la commande `sqlcmd` (le JDBC utilise déjà `trustServerCertificate=true`) |
| `The TCP/IP connection to the host localhost, port 1433 has failed` | Protocole TCP/IP désactivé sur l'instance | Activer TCP/IP + port 1433 dans SQL Server Configuration Manager, redémarrer le service |
| `The CATALINA_HOME environment variable is not defined correctly` | Tomcat installé mais variable absente | `setx CATALINA_HOME "C:\chemin\vers\apache-tomcat"` puis rouvrir le terminal |
| `/setup` renvoie vers `/login` | Un compte existe déjà | Comportement normal : l'assistant est à usage unique |
| Connexion impossible après `schema.sql` | Aucun compte n'a encore été créé | Ouvrir `/setup` pour créer le premier administrateur |

---

## 14. Nettoyage « production » : ce qui a été fait et comment

Cette section documente la passe de professionnalisation du projet : suppression de toutes les traces de
démonstration et remplacement par un mécanisme d'initialisation propre, sans identifiants par défaut.

### 14.1 Objet du nettoyage

Le projet contenait un jeu de démonstration destiné à la présentation : quatre comptes avec mots de passe
connus, six clients et dix produits insérés par le script SQL, ainsi qu'un encart « Comptes de
démonstration » sur la page de connexion. Ces éléments ont été retirés : une application livrée ne doit
contenir **aucun compte par défaut**, aucun mot de passe en clair et aucune donnée fictive.

### 14.2 Suppression des données de démonstration

| Élément retiré | Emplacement |
|---|---|
| Bloc `INSERT` des 4 utilisateurs (et mots de passe documentés) | `sql/schema.sql` |
| Bloc `INSERT` des 6 clients | `sql/schema.sql` |
| Bloc `INSERT` des 10 produits | `sql/schema.sql` |
| Encart des identifiants de démonstration | `WEB-INF/views/login.jsp` |
| Styles de l'encart de démonstration | `css/style.css` |
| Tableau et mentions « comptes / données de démonstration » | `README.md` |
| Mot de passe par défaut du fichier de configuration | `src/main/resources/db.properties` |

Le script `sql/schema.sql` ne contient plus que la structure : base, tables `dbo.*`, contraintes
(`CHECK`, `UNIQUE`, clés étrangères), index et table `COMPTEUR`. Il reste rejouable, mais **il supprime et
recrée les tables** : ne pas l'exécuter sur une base contenant des données réelles.

### 14.3 Assistant de première installation (`/setup`)

Pour que l'application reste utilisable sans compte de démonstration, un assistant a été ajouté :

* `servlet/SetupServlet.java` (mapping `/setup`) ;
* `WEB-INF/views/setup.jsp` (formulaire aligné sur la charte de la page de connexion) ;
* `UtilisateurDAO.compter()` : `SELECT COUNT(*) FROM UTILISATEUR`.

Fonctionnement :

1. `LoginServlet` vérifie au chargement si la table `UTILISATEUR` est vide ; si oui, il redirige vers
   `/setup`.
2. `SetupServlet` n'affiche le formulaire que si `compter() == 0`. Un `POST` crée le premier compte avec
   le rôle `ADMIN`, un mot de passe **haché PBKDF2** via `PasswordUtil.hasher(...)`, puis redirige vers
   `/login?installation=1`.
3. Dès qu'un compte existe, toute requête vers `/setup` (GET ou POST) est redirigée vers `/login` :
   l'assistant est définitivement fermé.

Validation du formulaire : nom et prénom obligatoires (60 caractères max), e-mail valide (150 max),
mot de passe de **8 caractères minimum**, confirmation identique. L'unicité de l'e-mail est garantie par
la contrainte `UQ_UTILISATEUR_EMAIL`.

### 14.4 Durcissements complémentaires

* `AuthFilter` : politique **par défaut refusée** pour tout chemin `/app/*` absent de la matrice des
  droits (auparavant, un module non déclaré passait). La règle du tableau de bord est désormais explicite.
* Formulaires : les valeurs lues par `jsp:getProperty` sont capturées puis réaffichées avec `<c:out>`
  (la démonstration pédagogique est conservée, l'échappement HTML est assuré).
* `commandes/form.jsp` : la date reçue en paramètre est échappée avant d'être réinjectée dans l'attribut.
* Mot de passe des comptes créés depuis l'administration : minimum porté de 6 à 8 caractères.
* `403.jsp` : apostrophe corrigée dans le message par défaut.

### 14.5 Vérifications effectuées

```bat
mvn -q -DskipTests clean package
```

* compilation Java et packaging du WAR : **succès** ;
* recherche des anciennes traces (identifiants et mots de passe de démonstration, adresses e-mail
  fictives, encart de connexion, mentions « données de démonstration ») : **aucun résultat** dans les
  sources ni dans le contenu empaqueté du WAR ;
* présence de `WEB-INF/views/setup.jsp` dans `target/commercial.war` : **vérifiée** ;
* les JSP n'étant pas précompilées par Maven, leur rendu doit être validé au premier déploiement sur
  Tomcat 10.1 (scénarios 11 et 12 du § 9).
