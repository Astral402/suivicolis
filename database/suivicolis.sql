-- =====================================================================
--  SUIVICOLIS - Script SQL (MySQL 8 / MariaDB)  -  INPTIC, theme 16
--  Cree la base, les tables et un jeu de donnees de demonstration.
--  Ce script est OPTIONNEL : l'application cree elle-meme les tables
--  (ddl-auto=update) et charge les memes donnees au premier demarrage.
--  Les coordonnees GPS sont approximatives (modifiables via l'API ou ici).
-- =====================================================================
CREATE DATABASE IF NOT EXISTS suivicolis CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE suivicolis;

-- Utilisateur dedie (facultatif, recommande hors poste de TP) :
-- CREATE USER 'suivicolis_user'@'localhost' IDENTIFIED BY 'A_CHANGER';
-- GRANT ALL PRIVILEGES ON suivicolis.* TO 'suivicolis_user'@'localhost';
-- FLUSH PRIVILEGES;

-- ------------------------------ TABLES ------------------------------
CREATE TABLE IF NOT EXISTS agence (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  code VARCHAR(10) NOT NULL UNIQUE,
  nom VARCHAR(100) NOT NULL,
  ville VARCHAR(80) NOT NULL,
  latitude DOUBLE,
  longitude DOUBLE,
  routier BIT(1) NOT NULL,
  portuaire BIT(1) NOT NULL,
  aeroport BIT(1) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS utilisateur (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(30) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  nom_complet VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL,
  actif BIT(1) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS client (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  nom VARCHAR(60) NOT NULL,
  prenom VARCHAR(60) NOT NULL,
  telephone VARCHAR(20) NOT NULL,
  email VARCHAR(120),
  adresse VARCHAR(200),
  quartier VARCHAR(100),
  latitude DOUBLE,
  longitude DOUBLE,
  utilisateur_id BIGINT UNIQUE,
  CONSTRAINT fk_client_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS livreur (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  matricule VARCHAR(20) NOT NULL UNIQUE,
  nom VARCHAR(60) NOT NULL,
  prenom VARCHAR(60) NOT NULL,
  telephone VARCHAR(20) NOT NULL,
  disponible BIT(1) NOT NULL,
  agence_id BIGINT,
  utilisateur_id BIGINT UNIQUE,
  latitude DOUBLE,
  longitude DOUBLE,
  position_mise_a_jour DATETIME(6),
  CONSTRAINT fk_livreur_agence FOREIGN KEY (agence_id) REFERENCES agence(id),
  CONSTRAINT fk_livreur_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS tarif (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  destination_id BIGINT NOT NULL,
  poids_min DECIMAL(10,2) NOT NULL,
  poids_max DECIMAL(10,2) NOT NULL,
  montant DECIMAL(12,2) NOT NULL,
  CONSTRAINT fk_tarif_destination FOREIGN KEY (destination_id) REFERENCES agence(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS colis (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  numero_suivi VARCHAR(20) NOT NULL UNIQUE,
  expediteur_id BIGINT NOT NULL,
  destinataire_id BIGINT NOT NULL,
  agence_origine_id BIGINT NOT NULL,
  agence_destination_id BIGINT NOT NULL,
  poids DECIMAL(10,2) NOT NULL,
  description VARCHAR(255),
  montant DECIMAL(12,2) NOT NULL,
  statut VARCHAR(20) NOT NULL,
  livreur_id BIGINT,
  date_enregistrement DATETIME(6) NOT NULL,
  date_livraison DATETIME(6),
  nom_receptionnaire VARCHAR(100),
  date_reception DATETIME(6),
  enregistre_par VARCHAR(50),
  mode_transport VARCHAR(20),
  retard_minutes INT NOT NULL DEFAULT 0,
  incident VARCHAR(255),
  date_incident DATETIME(6),
  CONSTRAINT fk_colis_expediteur FOREIGN KEY (expediteur_id) REFERENCES client(id),
  CONSTRAINT fk_colis_destinataire FOREIGN KEY (destinataire_id) REFERENCES client(id),
  CONSTRAINT fk_colis_origine FOREIGN KEY (agence_origine_id) REFERENCES agence(id),
  CONSTRAINT fk_colis_destination FOREIGN KEY (agence_destination_id) REFERENCES agence(id),
  CONSTRAINT fk_colis_livreur FOREIGN KEY (livreur_id) REFERENCES livreur(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS suivi_colis (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  colis_id BIGINT NOT NULL,
  statut VARCHAR(20) NOT NULL,
  date_heure DATETIME(6) NOT NULL,
  commentaire VARCHAR(255),
  agence_id BIGINT,
  auteur VARCHAR(50),
  CONSTRAINT fk_suivi_colis FOREIGN KEY (colis_id) REFERENCES colis(id),
  CONSTRAINT fk_suivi_agence FOREIGN KEY (agence_id) REFERENCES agence(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS demande_envoi (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  client_id BIGINT NOT NULL,
  agence_origine_id BIGINT NOT NULL,
  agence_destination_id BIGINT NOT NULL,
  destinataire_nom VARCHAR(60) NOT NULL,
  destinataire_prenom VARCHAR(60) NOT NULL,
  destinataire_telephone VARCHAR(20) NOT NULL,
  destinataire_adresse VARCHAR(200) NOT NULL,
  destinataire_latitude DOUBLE NOT NULL,
  destinataire_longitude DOUBLE NOT NULL,
  poids_estime DECIMAL(10,2) NOT NULL,
  description VARCHAR(255),
  mode_transport VARCHAR(20),
  montant_estime DECIMAL(12,2) NOT NULL,
  statut VARCHAR(20) NOT NULL,
  motif_refus VARCHAR(255),
  colis_id BIGINT,
  date_creation DATETIME(6) NOT NULL,
  date_traitement DATETIME(6),
  traite_par VARCHAR(50),
  CONSTRAINT fk_demande_client FOREIGN KEY (client_id) REFERENCES client(id),
  CONSTRAINT fk_demande_origine FOREIGN KEY (agence_origine_id) REFERENCES agence(id),
  CONSTRAINT fk_demande_destination FOREIGN KEY (agence_destination_id) REFERENCES agence(id),
  CONSTRAINT fk_demande_colis FOREIGN KEY (colis_id) REFERENCES colis(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS reclamation (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  colis_id BIGINT NOT NULL,
  nom_client VARCHAR(100) NOT NULL,
  contact VARCHAR(100) NOT NULL,
  objet VARCHAR(150) NOT NULL,
  message VARCHAR(1000) NOT NULL,
  statut VARCHAR(20) NOT NULL,
  reponse VARCHAR(1000),
  date_creation DATETIME(6) NOT NULL,
  date_traitement DATETIME(6),
  traite_par VARCHAR(50),
  CONSTRAINT fk_reclamation_colis FOREIGN KEY (colis_id) REFERENCES colis(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS journal_action (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  utilisateur VARCHAR(50) NOT NULL,
  action VARCHAR(60) NOT NULL,
  details VARCHAR(500),
  date_heure DATETIME(6) NOT NULL
) ENGINE=InnoDB;

-- ------------------------- DONNEES DE DEMO --------------------------
-- Comptes : admin / Admin@2026 ; agent1 / Agent@2026 ; livreur1, livreur2 / Livreur@2026 ; client1 / Client@2026
-- routier / portuaire / aeroport : Port-Gentil n'est pas reliee a Libreville par la route
INSERT INTO agence (id, code, nom, ville, latitude, longitude, routier, portuaire, aeroport) VALUES
 (1,'LBV','Agence Centrale Libreville','Libreville',0.3901,9.4544,1,1,1),
 (2,'POG','Agence Port-Gentil','Port-Gentil',-0.7193,8.7815,0,1,1),
 (3,'FCV','Agence Franceville','Franceville',-1.6333,13.5833,1,0,1),
 (4,'OYE','Agence Oyem','Oyem',1.5993,11.5793,1,0,1),
 (5,'LBN','Agence Lambaréné','Lambaréné',-0.7001,10.2406,1,1,1);

INSERT INTO tarif (destination_id, poids_min, poids_max, montant) VALUES
 (1,0,5,2000),(1,5,20,4000),(1,20,50,8000),(1,50,200,20000),
 (2,0,5,3500),(2,5,20,7000),(2,20,50,14000),(2,50,200,35000),
 (3,0,5,5000),(3,5,20,10000),(3,20,50,20000),(3,50,200,50000),
 (4,0,5,4500),(4,5,20,9000),(4,20,50,18000),(4,50,200,45000),
 (5,0,5,3000),(5,5,20,6000),(5,20,50,12000),(5,50,200,30000);

INSERT INTO utilisateur (id, username, password, nom_complet, role, actif) VALUES
 (1,'admin','$2a$10$0ZHjZ1O2J80Hzc7jmVZMNOIur8N9cWNVydMMIFtRgDN9eJ0G/HBbG','Administrateur Système','ADMIN',1),
 (2,'agent1','$2a$10$2EAsf667zo5Moh1WatzlVupk2sWUH9bIw8bKMxoa9sLIC4/vOe5fi','Agent Guichet Libreville','AGENT',1),
 (3,'livreur1','$2a$10$GN9hRUatAOnOCk6bPgoh9OWKH8HaYyESOuh16zjr4y1E9kWlJHBLe','Brice Nzamba','LIVREUR',1),
 (4,'livreur2','$2a$10$GN9hRUatAOnOCk6bPgoh9OWKH8HaYyESOuh16zjr4y1E9kWlJHBLe','Sylvie Mintsa','LIVREUR',1),
 (5,'client1','$2a$10$vNtaqq3Pou8WIggU2Y61TeQM7QjUlIKg/48HW5aa9IE7eGzGO1QPy','Pierre Ndong','CLIENT',1);

INSERT INTO livreur (id, matricule, nom, prenom, telephone, disponible, agence_id, utilisateur_id) VALUES
 (1,'LIV-001','Nzamba','Brice','077010101',1,1,3),
 (2,'LIV-002','Mintsa','Sylvie','066020202',1,3,4);

INSERT INTO client (id, nom, prenom, telephone, email, adresse, quartier, latitude, longitude, utilisateur_id) VALUES
 (1,'Ndong','Pierre','077111111','pierre.ndong@example.com','Akanda, Libreville','Akanda',0.5330,9.3560,5),
 (2,'Obiang','Marie','066222222','marie.obiang@example.com','Owendo, Libreville','Owendo',0.2900,9.5000,NULL),
 (3,'Moussavou','Arnaud','074333333',NULL,'Port-Gentil','Centre-ville',-0.7300,8.7900,NULL),
 (4,'Nzé','Estelle','062444444','estelle.nze@example.com','Franceville','Potos',-1.6400,13.5900,NULL),
 (5,'Mba','Jean-Claude','077555555',NULL,'Franceville','Mounana',-1.6300,13.5700,NULL),
 (6,'Ondo','Prisca','066666666','prisca.ondo@example.com','Oyem','Centre-ville',1.5990,11.5800,NULL);

-- montant = tarif de base x coefficient du mode (scooter 0.5, route 1.0, bateau 0.9, avion 2.0)
INSERT INTO colis (id, numero_suivi, expediteur_id, destinataire_id, agence_origine_id, agence_destination_id, poids, description, montant, statut, livreur_id, date_enregistrement, date_livraison, nom_receptionnaire, date_reception, enregistre_par, mode_transport) VALUES
 (1,'GAB20261120-A1B2C3',1,4,1,3,3.5,'Vêtements',10000,'ENREGISTRE',NULL,NOW(6) - INTERVAL 1 HOUR,NULL,NULL,NULL,'agent1','AVION'),
 (2,'GAB20261120-D4E5F6',2,3,1,2,12,'Pièces automobiles',6300,'EN_TRANSIT',1,NOW(6) - INTERVAL 20 HOUR,NULL,NULL,NULL,'agent1','BATEAU'),
 (3,'GAB20261120-G7H8J9',3,1,2,1,1.2,'Documents administratifs',1800,'ARRIVE',1,NOW(6) - INTERVAL 30 HOUR,NULL,NULL,NULL,'agent1','BATEAU'),
 (4,'GAB20261120-K2M3N4',2,6,1,4,25,'Matériel électronique',18000,'LIVRE',1,NOW(6) - INTERVAL 53 HOUR,NOW(6) - INTERVAL 2 HOUR,'Prisca Ondo',NOW(6) - INTERVAL 2 HOUR,'agent1','ROUTE'),
 (5,'GAB20261120-P5Q6R7',5,2,3,1,8,'Produits agricoles',4000,'EN_TRANSIT',2,NOW(6) - INTERVAL 10 HOUR,NULL,NULL,NULL,'agent1','ROUTE'),
 (6,'GAB20261120-S8T9U2',1,2,1,1,2,'Colis livraison locale',1000,'EN_TRANSIT',1,NOW(6) - INTERVAL 1 HOUR,NULL,NULL,NULL,'agent1','SCOOTER');

INSERT INTO suivi_colis (colis_id, statut, date_heure, commentaire, agence_id, auteur) VALUES
 (1,'ENREGISTRE',NOW(6) - INTERVAL 1 HOUR,'Colis enregistré à l''agence Libreville',1,'agent1'),
 (2,'ENREGISTRE',NOW(6) - INTERVAL 20 HOUR,'Colis enregistré à l''agence Libreville',1,'agent1'),
 (2,'EN_TRANSIT',NOW(6) - INTERVAL 18 HOUR,'Colis expédié depuis Libreville (Bateau)',1,'systeme'),
 (3,'ENREGISTRE',NOW(6) - INTERVAL 30 HOUR,'Colis enregistré à l''agence Port-Gentil',2,'agent1'),
 (3,'EN_TRANSIT',NOW(6) - INTERVAL 28 HOUR,'Colis expédié depuis Port-Gentil (Bateau)',2,'systeme'),
 (3,'ARRIVE',NOW(6) - INTERVAL 5 HOUR,'Colis arrivé à l''agence de Libreville',1,'systeme'),
 (4,'ENREGISTRE',NOW(6) - INTERVAL 53 HOUR,'Colis enregistré à l''agence Libreville',1,'agent1'),
 (4,'EN_TRANSIT',NOW(6) - INTERVAL 50 HOUR,'Colis expédié depuis Libreville (Route (camion))',1,'systeme'),
 (4,'ARRIVE',NOW(6) - INTERVAL 10 HOUR,'Colis arrivé à l''agence de Oyem',4,'systeme'),
 (4,'LIVRE',NOW(6) - INTERVAL 2 HOUR,'Remise en main propre',4,'systeme'),
 (5,'ENREGISTRE',NOW(6) - INTERVAL 10 HOUR,'Colis enregistré à l''agence Franceville',3,'agent1'),
 (5,'EN_TRANSIT',NOW(6) - INTERVAL 8 HOUR,'Colis expédié depuis Franceville (Route (camion))',3,'systeme'),
 (6,'ENREGISTRE',NOW(6) - INTERVAL 1 HOUR,'Colis enregistré à l''agence Libreville',1,'agent1'),
 (6,'EN_TRANSIT',NOW(6) - INTERVAL 50 MINUTE,'Colis expédié depuis Libreville (Scooter (livraison locale))',1,'systeme');

INSERT INTO reclamation (colis_id, nom_client, contact, objet, message, statut, date_creation) VALUES
 (2,'Marie Obiang','066222222','Retard de livraison','Mon colis devait arriver hier à Port-Gentil, pouvez-vous vérifier ?','OUVERTE',NOW(6) - INTERVAL 2 HOUR);

INSERT INTO demande_envoi (client_id, agence_origine_id, agence_destination_id, destinataire_nom, destinataire_prenom, destinataire_telephone, destinataire_adresse, destinataire_latitude, destinataire_longitude, poids_estime, description, mode_transport, montant_estime, statut, date_creation) VALUES
 (1,1,4,'Essono','Carine','077999999','Centre-ville, Oyem',1.5990,11.5800,4,'Cadeaux d''anniversaire','ROUTE',4500,'EN_ATTENTE',NOW(6) - INTERVAL 30 MINUTE);
