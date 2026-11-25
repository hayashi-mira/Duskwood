-- L2 : création de la base et d'un utilisateur dédié (MySQL 8)
CREATE DATABASE IF NOT EXISTS cooperative_agricole CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'coop_user'@'localhost' IDENTIFIED BY 'Gestion@2026';
GRANT ALL PRIVILEGES ON cooperative_agricole.* TO 'coop_user'@'localhost';
FLUSH PRIVILEGES;
-- Les tables sont créées par Hibernate (spring.jpa.hibernate.ddl-auto=update) au premier démarrage,
-- puis DataSeeder insère le jeu de démonstration.
-- Pour joindre le jeu de données au rendu :
--   mysqldump -u coop_user -p cooperative_agricole > database/02_jeu_de_donnees.sql
