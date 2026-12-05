/* ============================================================================
   PROJET JEE - APPLICATION COMMERCIALE DE GESTION DES VENTES
   Script de creation de la base Microsoft SQL Server
   ----------------------------------------------------------------------------
   Executer ce script avec SQL Server Management Studio ou :
       sqlcmd -S localhost -U sa -P "votreMotDePasse" -i sql/schema.sql
   Le script est rejouable : il supprime puis recree les tables (donnees incluses).
   Il cree la structure uniquement : aucun compte, client ou produit n'est insere.
   ============================================================================ */

IF DB_ID('VenteDB') IS NULL
BEGIN
    CREATE DATABASE VenteDB;
END
GO

USE VenteDB;
GO

/* ---------------------------------------------------------------------------
   Suppression dans l'ordre inverse des dependances
   --------------------------------------------------------------------------- */
IF OBJECT_ID('dbo.LIGNE_FACTURE', 'U') IS NOT NULL DROP TABLE dbo.LIGNE_FACTURE;
IF OBJECT_ID('dbo.REGLEMENT', 'U') IS NOT NULL DROP TABLE dbo.REGLEMENT;
IF OBJECT_ID('dbo.FACTURE', 'U') IS NOT NULL DROP TABLE dbo.FACTURE;
IF OBJECT_ID('dbo.LIGNE_BL', 'U') IS NOT NULL DROP TABLE dbo.LIGNE_BL;
IF OBJECT_ID('dbo.BON_LIVRAISON', 'U') IS NOT NULL DROP TABLE dbo.BON_LIVRAISON;
IF OBJECT_ID('dbo.LIGNE_COMMANDE', 'U') IS NOT NULL DROP TABLE dbo.LIGNE_COMMANDE;
IF OBJECT_ID('dbo.COMMANDE', 'U') IS NOT NULL DROP TABLE dbo.COMMANDE;
IF OBJECT_ID('dbo.PRODUIT', 'U') IS NOT NULL DROP TABLE dbo.PRODUIT;
IF OBJECT_ID('dbo.CLIENT', 'U') IS NOT NULL DROP TABLE dbo.CLIENT;
IF OBJECT_ID('dbo.UTILISATEUR', 'U') IS NOT NULL DROP TABLE dbo.UTILISATEUR;
IF OBJECT_ID('dbo.COMPTEUR', 'U') IS NOT NULL DROP TABLE dbo.COMPTEUR;
GO

/* ---------------------------------------------------------------------------
   UTILISATEUR : comptes et roles
   --------------------------------------------------------------------------- */
CREATE TABLE dbo.UTILISATEUR (
    id_utilisateur  INT IDENTITY(1,1) NOT NULL,
    nom             NVARCHAR(60)      NOT NULL,
    prenom          NVARCHAR(60)      NOT NULL,
    email           NVARCHAR(150)     NOT NULL,
    mot_de_passe    NVARCHAR(255)     NOT NULL,
    role            VARCHAR(20)       NOT NULL,
    actif           BIT               NOT NULL CONSTRAINT DF_UTILISATEUR_ACTIF DEFAULT 1,
    CONSTRAINT PK_UTILISATEUR PRIMARY KEY (id_utilisateur),
    CONSTRAINT UQ_UTILISATEUR_EMAIL UNIQUE (email),
    CONSTRAINT CK_UTILISATEUR_ROLE CHECK (role IN ('ADMIN', 'COMMERCIAL', 'MAGASINIER', 'COMPTABLE'))
);
GO

/* ---------------------------------------------------------------------------
   CLIENT
   --------------------------------------------------------------------------- */
CREATE TABLE dbo.CLIENT (
    id_client          INT IDENTITY(1,1) NOT NULL,
    raison_sociale     NVARCHAR(150)     NOT NULL,
    adresse            NVARCHAR(255)     NULL,
    telephone          VARCHAR(30)       NULL,
    email              NVARCHAR(150)     NULL,
    identifiant_fiscal VARCHAR(50)       NULL,
    actif              BIT               NOT NULL CONSTRAINT DF_CLIENT_ACTIF DEFAULT 1,
    CONSTRAINT PK_CLIENT PRIMARY KEY (id_client)
);
GO

/* ---------------------------------------------------------------------------
   PRODUIT
   --------------------------------------------------------------------------- */
CREATE TABLE dbo.PRODUIT (
    id_produit      INT IDENTITY(1,1) NOT NULL,
    reference       VARCHAR(50)       NOT NULL,
    designation     NVARCHAR(150)     NOT NULL,
    prix_ht         DECIMAL(18,2)     NOT NULL,
    taux_tva        DECIMAL(5,2)      NOT NULL,
    quantite_stock  INT               NOT NULL,
    actif           BIT               NOT NULL CONSTRAINT DF_PRODUIT_ACTIF DEFAULT 1,
    CONSTRAINT PK_PRODUIT PRIMARY KEY (id_produit),
    CONSTRAINT UQ_PRODUIT_REFERENCE UNIQUE (reference),
    CONSTRAINT CK_PRODUIT_PRIX CHECK (prix_ht >= 0),
    CONSTRAINT CK_PRODUIT_TVA CHECK (taux_tva >= 0 AND taux_tva <= 100),
    CONSTRAINT CK_PRODUIT_STOCK CHECK (quantite_stock >= 0)
);
GO

/* ---------------------------------------------------------------------------
   COMMANDE
   --------------------------------------------------------------------------- */
CREATE TABLE dbo.COMMANDE (
    id_commande    INT IDENTITY(1,1) NOT NULL,
    numero         VARCHAR(30)       NOT NULL,
    date_commande  DATE              NOT NULL,
    statut         VARCHAR(30)       NOT NULL,
    id_client      INT               NOT NULL,
    id_utilisateur INT               NOT NULL,
    montant_ht     DECIMAL(18,2)     NOT NULL CONSTRAINT DF_COMMANDE_HT DEFAULT 0,
    montant_tva    DECIMAL(18,2)     NOT NULL CONSTRAINT DF_COMMANDE_TVA DEFAULT 0,
    montant_ttc    DECIMAL(18,2)     NOT NULL CONSTRAINT DF_COMMANDE_TTC DEFAULT 0,
    CONSTRAINT PK_COMMANDE PRIMARY KEY (id_commande),
    CONSTRAINT UQ_COMMANDE_NUMERO UNIQUE (numero),
    CONSTRAINT CK_COMMANDE_STATUT CHECK (statut IN ('BROUILLON', 'VALIDEE', 'PARTIELLEMENT_LIVREE', 'LIVREE', 'ANNULEE')),
    CONSTRAINT CK_COMMANDE_HT CHECK (montant_ht >= 0),
    CONSTRAINT CK_COMMANDE_TVA CHECK (montant_tva >= 0),
    CONSTRAINT CK_COMMANDE_TTC CHECK (montant_ttc >= 0),
    CONSTRAINT FK_COMMANDE_CLIENT FOREIGN KEY (id_client) REFERENCES dbo.CLIENT (id_client),
    CONSTRAINT FK_COMMANDE_UTILISATEUR FOREIGN KEY (id_utilisateur) REFERENCES dbo.UTILISATEUR (id_utilisateur)
);
GO

/* ---------------------------------------------------------------------------
   LIGNE_COMMANDE : le prix et la TVA sont figes dans le document
   --------------------------------------------------------------------------- */
CREATE TABLE dbo.LIGNE_COMMANDE (
    id_ligne          INT IDENTITY(1,1) NOT NULL,
    id_commande       INT               NOT NULL,
    id_produit        INT               NOT NULL,
    quantite          INT               NOT NULL,
    prix_unitaire_ht  DECIMAL(18,2)     NOT NULL,
    taux_tva          DECIMAL(5,2)      NOT NULL,
    CONSTRAINT PK_LIGNE_COMMANDE PRIMARY KEY (id_ligne),
    CONSTRAINT CK_LIGNE_COMMANDE_QTE CHECK (quantite > 0),
    CONSTRAINT CK_LIGNE_COMMANDE_PRIX CHECK (prix_unitaire_ht >= 0),
    CONSTRAINT CK_LIGNE_COMMANDE_TVA CHECK (taux_tva >= 0 AND taux_tva <= 100),
    CONSTRAINT FK_LIGNE_COMMANDE_COMMANDE FOREIGN KEY (id_commande)
        REFERENCES dbo.COMMANDE (id_commande) ON DELETE CASCADE,
    CONSTRAINT FK_LIGNE_COMMANDE_PRODUIT FOREIGN KEY (id_produit)
        REFERENCES dbo.PRODUIT (id_produit)
);
GO

/* ---------------------------------------------------------------------------
   BON_LIVRAISON
   --------------------------------------------------------------------------- */
CREATE TABLE dbo.BON_LIVRAISON (
    id_bl        INT IDENTITY(1,1) NOT NULL,
    numero       VARCHAR(30)       NOT NULL,
    date_bl      DATE              NOT NULL,
    statut       VARCHAR(20)       NOT NULL,
    id_commande  INT               NOT NULL,
    CONSTRAINT PK_BON_LIVRAISON PRIMARY KEY (id_bl),
    CONSTRAINT UQ_BON_LIVRAISON_NUMERO UNIQUE (numero),
    CONSTRAINT CK_BON_LIVRAISON_STATUT CHECK (statut IN ('EMIS', 'ANNULE')),
    CONSTRAINT FK_BL_COMMANDE FOREIGN KEY (id_commande) REFERENCES dbo.COMMANDE (id_commande)
);
GO

/* ---------------------------------------------------------------------------
   LIGNE_BL : quantites effectivement livrees (livraison partielle possible)
   --------------------------------------------------------------------------- */
CREATE TABLE dbo.LIGNE_BL (
    id_ligne_bl         INT IDENTITY(1,1) NOT NULL,
    id_bl               INT               NOT NULL,
    id_ligne_commande   INT               NOT NULL,
    quantite_livree     INT               NOT NULL,
    CONSTRAINT PK_LIGNE_BL PRIMARY KEY (id_ligne_bl),
    CONSTRAINT CK_LIGNE_BL_QTE CHECK (quantite_livree > 0),
    CONSTRAINT FK_LIGNE_BL_BL FOREIGN KEY (id_bl)
        REFERENCES dbo.BON_LIVRAISON (id_bl) ON DELETE CASCADE,
    CONSTRAINT FK_LIGNE_BL_LIGNE_COMMANDE FOREIGN KEY (id_ligne_commande)
        REFERENCES dbo.LIGNE_COMMANDE (id_ligne)
);
GO

/* ---------------------------------------------------------------------------
   FACTURE
   --------------------------------------------------------------------------- */
CREATE TABLE dbo.FACTURE (
    id_facture    INT IDENTITY(1,1) NOT NULL,
    numero        VARCHAR(30)       NOT NULL,
    date_facture  DATE              NOT NULL,
    montant_ht    DECIMAL(18,2)     NOT NULL CONSTRAINT DF_FACTURE_HT DEFAULT 0,
    montant_tva   DECIMAL(18,2)     NOT NULL CONSTRAINT DF_FACTURE_TVA DEFAULT 0,
    montant_ttc   DECIMAL(18,2)     NOT NULL CONSTRAINT DF_FACTURE_TTC DEFAULT 0,
    statut        VARCHAR(30)       NOT NULL,
    id_client     INT               NOT NULL,
    CONSTRAINT PK_FACTURE PRIMARY KEY (id_facture),
    CONSTRAINT UQ_FACTURE_NUMERO UNIQUE (numero),
    CONSTRAINT CK_FACTURE_STATUT CHECK (statut IN ('NON_REGLEE', 'PARTIELLEMENT_REGLEE', 'REGLEE')),
    CONSTRAINT CK_FACTURE_HT CHECK (montant_ht >= 0),
    CONSTRAINT CK_FACTURE_TVA CHECK (montant_tva >= 0),
    CONSTRAINT CK_FACTURE_TTC CHECK (montant_ttc >= 0),
    CONSTRAINT FK_FACTURE_CLIENT FOREIGN KEY (id_client) REFERENCES dbo.CLIENT (id_client)
);
GO

/* ---------------------------------------------------------------------------
   LIGNE_FACTURE
   La contrainte UQ_LIGNE_FACTURE_BL interdit de facturer deux fois la meme
   ligne de bon de livraison : c'est la garantie anti double facturation.
   --------------------------------------------------------------------------- */
CREATE TABLE dbo.LIGNE_FACTURE (
    id_ligne_facture  INT IDENTITY(1,1) NOT NULL,
    id_facture        INT               NOT NULL,
    id_ligne_bl       INT               NOT NULL,
    quantite_facturee INT               NOT NULL,
    prix_unitaire_ht  DECIMAL(18,2)     NOT NULL,
    taux_tva          DECIMAL(5,2)      NOT NULL,
    CONSTRAINT PK_LIGNE_FACTURE PRIMARY KEY (id_ligne_facture),
    CONSTRAINT UQ_LIGNE_FACTURE_BL UNIQUE (id_ligne_bl),
    CONSTRAINT CK_LIGNE_FACTURE_QTE CHECK (quantite_facturee > 0),
    CONSTRAINT CK_LIGNE_FACTURE_PRIX CHECK (prix_unitaire_ht >= 0),
    CONSTRAINT CK_LIGNE_FACTURE_TVA CHECK (taux_tva >= 0 AND taux_tva <= 100),
    CONSTRAINT FK_LIGNE_FACTURE_FACTURE FOREIGN KEY (id_facture)
        REFERENCES dbo.FACTURE (id_facture) ON DELETE CASCADE,
    CONSTRAINT FK_LIGNE_FACTURE_LIGNE_BL FOREIGN KEY (id_ligne_bl)
        REFERENCES dbo.LIGNE_BL (id_ligne_bl)
);
GO

/* ---------------------------------------------------------------------------
   REGLEMENT
   --------------------------------------------------------------------------- */
CREATE TABLE dbo.REGLEMENT (
    id_reglement    INT IDENTITY(1,1) NOT NULL,
    date_reglement  DATE              NOT NULL,
    montant         DECIMAL(18,2)     NOT NULL,
    mode_reglement  VARCHAR(20)       NOT NULL,
    reference       NVARCHAR(100)     NULL,
    id_facture      INT               NOT NULL,
    CONSTRAINT PK_REGLEMENT PRIMARY KEY (id_reglement),
    CONSTRAINT CK_REGLEMENT_MONTANT CHECK (montant > 0),
    CONSTRAINT CK_REGLEMENT_MODE CHECK (mode_reglement IN ('ESPECES', 'VIREMENT', 'CHEQUE', 'AUTRE')),
    CONSTRAINT FK_REGLEMENT_FACTURE FOREIGN KEY (id_facture)
        REFERENCES dbo.FACTURE (id_facture) ON DELETE CASCADE
);
GO

/* ---------------------------------------------------------------------------
   COMPTEUR : numerotation sequentielle annuelle des documents
   --------------------------------------------------------------------------- */
CREATE TABLE dbo.COMPTEUR (
    cle    VARCHAR(30) NOT NULL,
    valeur INT         NOT NULL CONSTRAINT DF_COMPTEUR_VALEUR DEFAULT 0,
    CONSTRAINT PK_COMPTEUR PRIMARY KEY (cle)
);
GO

/* ---------------------------------------------------------------------------
   INDEX
   --------------------------------------------------------------------------- */
CREATE INDEX IX_COMMANDE_CLIENT ON dbo.COMMANDE (id_client);
CREATE INDEX IX_COMMANDE_STATUT ON dbo.COMMANDE (statut);
CREATE INDEX IX_COMMANDE_DATE ON dbo.COMMANDE (date_commande);
CREATE INDEX IX_LIGNE_COMMANDE_CMD ON dbo.LIGNE_COMMANDE (id_commande);
CREATE INDEX IX_BL_COMMANDE ON dbo.BON_LIVRAISON (id_commande);
CREATE INDEX IX_LIGNE_BL_BL ON dbo.LIGNE_BL (id_bl);
CREATE INDEX IX_LIGNE_BL_LIGNE_CMD ON dbo.LIGNE_BL (id_ligne_commande);
CREATE INDEX IX_FACTURE_CLIENT ON dbo.FACTURE (id_client);
CREATE INDEX IX_FACTURE_STATUT ON dbo.FACTURE (statut);
CREATE INDEX IX_LIGNE_FACTURE_FACTURE ON dbo.LIGNE_FACTURE (id_facture);
CREATE INDEX IX_REGLEMENT_FACTURE ON dbo.REGLEMENT (id_facture);
GO

/* ============================================================================
   DONNEES
   Aucune donnee de demonstration n'est inseree : la base est creee vide.
   Le premier compte administrateur est cree au premier demarrage de
   l'application, via l'assistant d'installation (/setup). Les clients et les
   produits sont ensuite saisis depuis l'interface.
   ============================================================================ */
PRINT 'Base VenteDB creee. Ouvrez /setup dans l''application pour creer le compte administrateur.';
GO
