# GestionVentes

Application web de gestion du cycle de vente d'une entreprise, de la commande du client jusqu'au règlement de la facture. Elle a été réalisée comme projet de fin de semestre du cours **Développement JEE** (ISG Tunis), en utilisant uniquement les technologies vues en cours : Servlets, JSP, JavaBeans et JDBC. Aucun Spring, Hibernate ou JPA.

## Fonctionnalités

- **Clients** : création, modification, recherche, désactivation (suppression logique), historique des commandes et des factures
- **Produits** : référence, prix HT, taux de TVA, stock, disponibilité, recherche
- **Commandes** : plusieurs lignes par commande, calcul automatique HT / TVA / TTC, statuts (brouillon, validée, partiellement livrée, livrée, annulée)
- **Bons de livraison (BL)** : livraisons partielles, reste à livrer par ligne, mise à jour automatique du stock
- **Factures** : établies à partir des quantités livrées, sans double facturation, numéro unique
- **Règlements** : plusieurs règlements par facture, reste à payer, statut de la facture mis à jour automatiquement
- **Tableau de bord** : nombre de commandes, montant des ventes, factures non réglées, règlements enregistrés
- **Utilisateurs et rôles** : Administrateur, Commercial, Gestionnaire / magasinier, Comptable, avec contrôle d'accès à chaque requête

## Règles de gestion appliquées

- Une commande doit contenir au moins une ligne pour être validée, et chaque quantité doit être strictement positive
- Le prix et le taux de TVA sont figés sur la ligne de commande : un changement ultérieur du prix du produit ne modifie pas les documents existants
- Une livraison ne peut jamais dépasser le reste à livrer, et le stock ne peut jamais devenir négatif
- Une facture ne porte que sur des quantités livrées, et une même quantité ne peut pas être facturée deux fois
- Un règlement ne peut pas être nul, négatif, ni supérieur au reste à payer
- Les documents émis ne sont jamais supprimés : ils sont annulés ou reçoivent un statut
- Les restes à livrer, à facturer et à payer sont toujours **calculés**, jamais stockés

## Technologies

| Couche | Technologie |
|---|---|
| Langage | Java (JDK 11 ou supérieur) |
| Web | Servlets (`javax.servlet`), JSP, HTML/CSS |
| Modèle | JavaBeans |
| Accès aux données | JDBC avec `PreparedStatement` et transactions |
| Base de données | Microsoft SQL Server |
| Serveur | Apache Tomcat 9 |
| IDE | NetBeans |

## Architecture

L'application suit le modèle MVC organisé en couches :

```
Navigateur -> Servlet (contrôleur) -> DAO (JDBC / SQL) -> SQL Server
                  |
                  +-> JavaBean (modèle) -> JSP (vue)
```

| Package / dossier | Rôle |
|---|---|
| `beans` | Objets de données (`Client`, `Produit`, `Commande`, `LigneCommande`, `BonLivraison`, `Facture`, `Reglement`, `Utilisateur`) |
| `dao` | Tout le SQL, avec `PreparedStatement`. Aucun SQL ailleurs |
| `servlets` | Reçoivent les requêtes, vérifient l'accès, valident les saisies, appellent le DAO et choisissent la page |
| `util` | `Acces` (contrôle des rôles), `Securite` (hachage des mots de passe, échappement HTML), `RegleMetierException` |
| `web/WEB-INF/jsp` | Pages (affichage uniquement). Placées sous `WEB-INF` : elles ne sont accessibles qu'à travers une Servlet |
| `web/css` | Feuille de style |
| `db` | Script SQL de création de la base |

Les opérations qui modifient plusieurs tables (création d'un bon de livraison, d'une facture ou d'un règlement) s'exécutent dans **une seule transaction JDBC** avec un verrou de ligne (`UPDLOCK`). Deux utilisateurs simultanés ne peuvent donc pas sur-livrer, facturer deux fois ou sur-régler.

## Installation

### Prérequis

- JDK 11 ou supérieur
- NetBeans (version Java Web / Jakarta EE, ou standard)
- Apache Tomcat **9.x** (Tomcat 10 et plus utilise les packages `jakarta.*` et ne fonctionne pas avec ce code)
- SQL Server (installation locale ou Docker)
- Pilote JDBC Microsoft pour SQL Server (`mssql-jdbc-*.jre11.jar`), placé dans le dossier `lib` du projet et ajouté aux bibliothèques du projet

### 1. Base de données

Démarrer SQL Server. Avec Docker, par exemple :

```bash
docker run -e "ACCEPT_EULA=Y" -e "MSSQL_SA_PASSWORD=<VotreMotDePasseFort>" \
  -p 1433:1433 --name mssql-gestion -d mcr.microsoft.com/mssql/server:2022-latest
```

Puis exécuter `db/schema.sql` avec SQL Server Management Studio (ou un autre client SQL) pour créer la base `GestionVentes`, ses tables et un premier compte administrateur.

### 2. Configuration

Les paramètres de connexion ne sont pas dans le code source. Copier le fichier d'exemple et renseigner vos valeurs :

```
db.properties.example  ->  db.properties
```

```properties
db.host=localhost
db.port=1433
db.name=GestionVentes
db.user=sa
db.password=<votre mot de passe>
```

`db.properties` figure dans `.gitignore` et ne doit jamais être commité.

### 3. Exécution

1. Ouvrir le projet dans NetBeans
2. Vérifier que le jar du pilote SQL Server apparaît dans **Libraries** et qu'il est packagé dans le WAR (`WEB-INF/lib`)
3. Sélectionner Tomcat 9 comme serveur du projet
4. **Clean and Build**, puis **Run**
5. Ouvrir `http://localhost:8080/GestionVentes/`

### Comptes

Le script crée un compte administrateur pour la première connexion. **Changez son mot de passe immédiatement** et créez les autres comptes (commercial, magasinier, comptable) depuis la page *Utilisateurs*.

| Rôle | Droits principaux |
|---|---|
| ADMIN | Tout, y compris les comptes utilisateurs |
| COMMERCIAL | Clients, commandes, consultation des produits, des BL et des factures |
| MAGASINIER | Produits et stock, bons de livraison, consultation des commandes |
| COMPTABLE | Factures, règlements, consultation des bons de livraison |

## Processus principal

1. Le commercial crée un client et une commande, ajoute des lignes, puis valide la commande
2. Le magasinier établit un ou plusieurs bons de livraison (livraisons partielles autorisées)
3. Le comptable facture les quantités livrées
4. Le comptable enregistre un ou plusieurs règlements jusqu'au paiement complet de la facture
5. La page de la commande affiche ce qui reste à livrer, à facturer et à payer

## Limites connues

- Les mots de passe sont hachés en SHA-256 sans sel. Un système en production devrait utiliser un algorithme lent avec sel, comme bcrypt
- Pas de jetons de protection CSRF
- Un seul rôle par compte
- Les bons de livraison et les règlements ne peuvent pas être annulés dans cette version
- Le stock n'est pas réservé à la validation d'une commande, il est réduit à la livraison
- Les numéros de BL, de facture et de commande peuvent avoir des trous après une transaction annulée

## Contexte

Projet universitaire du cours **Développement JEE**, ISG Tunis, 2026-2027, encadré par Dr. Firas Zekri.

## Auteurs

- _Ajouter ici les noms des membres de l'équipe_
