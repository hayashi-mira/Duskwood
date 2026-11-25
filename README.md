# Duskwood – Coopérative agricole – Projet Spring Boot (Thème 17)

INPTIC – Licence 2 Génie Informatique – Module « Framework Java » – 2025-2026.
Application web de gestion d'une coopérative : adhérents, parcelles, cultures, récoltes, stock,
intrants à crédit, ventes collectives, répartition des revenus au prorata et bilan de campagne.

## Prérequis
JDK 17+, Maven 3.9+, MySQL 8.

## Installation et lancement
1. Exécuter `database/01_creation_base.sql` (remplacer `CHANGER_ME` par un mot de passe).
2. Définir les variables d'environnement (aucun mot de passe dans le dépôt) :
   - Linux/macOS : `export DB_USER=coop_user DB_PASSWORD=votre_mot_de_passe`
   - Windows (PowerShell) : `$env:DB_USER="coop_user"; $env:DB_PASSWORD="votre_mot_de_passe"`
3. `mvn spring-boot:run` (ou `./mvnw spring-boot:run`)
4. Ouvrir http://localhost:8080 — les tables et le jeu de démonstration sont créés au premier démarrage.

## Comptes de test
| Rôle | Identifiant | Mot de passe |
|---|---|---|
| Gestionnaire | `gestionnaire` | `Gestion@2026` |
| Magasinier | `magasinier` | `Magasin@2026` |
| Adhérent | `adh.moussavou` | `Adherent@2026` |
| Adhérent | `adh.nzamba` | `Adherent@2026` |

## Tests
`mvn test` : 10 tests unitaires (JUnit 5 + Mockito) sur la couche service.

## Architecture
Package racine `agro.ga.Duskwood` : `config` · `entity` · `repository` · `service` (logique métier) · `controller` · `dto` · `exception`
Vues Thymeleaf + Bootstrap dans `src/main/resources/templates`.

## Règles de gestion
R1 revenu réparti au prorata des quantités livrées · R2 crédit d'intrants déduit du revenu ·
R3 campagne clôturée : plus aucune saisie.
