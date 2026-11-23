CREATE DATABASE GestionVentes;
GO
USE GestionVentes;
GO

CREATE TABLE UTILISATEUR (
  id_utilisateur INT IDENTITY PRIMARY KEY,
  nom NVARCHAR(50) NOT NULL, prenom NVARCHAR(50),
  email NVARCHAR(100) NOT NULL UNIQUE,
  mot_de_passe NVARCHAR(100) NOT NULL,
  role NVARCHAR(20) NOT NULL
    CHECK (role IN ('ADMIN','COMMERCIAL','MAGASINIER','COMPTABLE')),
  actif BIT NOT NULL DEFAULT 1
);

CREATE TABLE CLIENT (
  id_client INT IDENTITY PRIMARY KEY,
  raison_sociale NVARCHAR(100) NOT NULL,
  adresse NVARCHAR(200), telephone NVARCHAR(20),
  email NVARCHAR(100), identifiant_fiscal NVARCHAR(30),
  actif BIT NOT NULL DEFAULT 1
);

CREATE TABLE PRODUIT (
  id_produit INT IDENTITY PRIMARY KEY,
  reference NVARCHAR(30) NOT NULL UNIQUE,
  designation NVARCHAR(100) NOT NULL,
  prix_ht DECIMAL(12,3) NOT NULL CHECK (prix_ht >= 0),
  taux_tva DECIMAL(5,2) NOT NULL,
  quantite_stock INT NOT NULL CHECK (quantite_stock >= 0),
  actif BIT NOT NULL DEFAULT 1
);

CREATE TABLE COMMANDE (
  id_commande INT IDENTITY PRIMARY KEY,
  numero NVARCHAR(20) NOT NULL UNIQUE,
  date_commande DATE NOT NULL,
  statut NVARCHAR(20) NOT NULL DEFAULT 'BROUILLON'
    CHECK (statut IN ('BROUILLON','VALIDEE','PARTIELLEMENT_LIVREE','LIVREE','ANNULEE')),
  id_client INT NOT NULL REFERENCES CLIENT(id_client),
  id_utilisateur INT NOT NULL REFERENCES UTILISATEUR(id_utilisateur)
);

CREATE TABLE LIGNE_COMMANDE (
  id_ligne INT IDENTITY PRIMARY KEY,
  id_commande INT NOT NULL REFERENCES COMMANDE(id_commande),
  id_produit INT NOT NULL REFERENCES PRODUIT(id_produit),
  quantite INT NOT NULL CHECK (quantite > 0),
  prix_unitaire_ht DECIMAL(12,3) NOT NULL,   -- price frozen at order time
  taux_tva DECIMAL(5,2) NOT NULL
);

CREATE TABLE BON_LIVRAISON (
  id_bl INT IDENTITY PRIMARY KEY,
  numero NVARCHAR(20) NOT NULL UNIQUE,
  date_bl DATE NOT NULL,
  statut NVARCHAR(20) NOT NULL DEFAULT 'EMIS',
  id_commande INT NOT NULL REFERENCES COMMANDE(id_commande)
);

CREATE TABLE LIGNE_BL (
  id_ligne_bl INT IDENTITY PRIMARY KEY,
  id_bl INT NOT NULL REFERENCES BON_LIVRAISON(id_bl),
  id_ligne_commande INT NOT NULL REFERENCES LIGNE_COMMANDE(id_ligne),
  quantite_livree INT NOT NULL CHECK (quantite_livree > 0)
);

CREATE TABLE FACTURE (
  id_facture INT IDENTITY PRIMARY KEY,
  numero NVARCHAR(20) NOT NULL UNIQUE,
  date_facture DATE NOT NULL,
  montant_ht DECIMAL(14,3) NOT NULL,
  montant_tva DECIMAL(14,3) NOT NULL,
  montant_ttc DECIMAL(14,3) NOT NULL,
  statut NVARCHAR(20) NOT NULL DEFAULT 'NON_REGLEE'
    CHECK (statut IN ('NON_REGLEE','PARTIELLEMENT_REGLEE','REGLEE','ANNULEE')),
  id_client INT NOT NULL REFERENCES CLIENT(id_client)   -- added: needed for client history
);

CREATE TABLE LIGNE_FACTURE (
  id_ligne_facture INT IDENTITY PRIMARY KEY,
  id_facture INT NOT NULL REFERENCES FACTURE(id_facture),
  id_ligne_bl INT NOT NULL REFERENCES LIGNE_BL(id_ligne_bl),
  quantite_facturee INT NOT NULL CHECK (quantite_facturee > 0),
  prix_unitaire_ht DECIMAL(12,3) NOT NULL,
  taux_tva DECIMAL(5,2) NOT NULL
);

CREATE TABLE REGLEMENT (
  id_reglement INT IDENTITY PRIMARY KEY,
  date_reglement DATE NOT NULL,
  montant DECIMAL(14,3) NOT NULL CHECK (montant > 0),
  mode_reglement NVARCHAR(20) NOT NULL,
  reference NVARCHAR(50),
  id_facture INT NOT NULL REFERENCES FACTURE(id_facture)
);

-- a first admin to log in with
INSERT INTO UTILISATEUR(nom,prenom,email,mot_de_passe,role)
VALUES ('Admin','Admin','admin@test.com','admin123','ADMIN');