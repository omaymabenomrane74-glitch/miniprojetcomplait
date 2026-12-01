-- Base de données : `bd_reservation_salles`
CREATE DATABASE IF NOT EXISTS `bd_reservation_salles`
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `bd_reservation_salles`;

-- Table `utilisateur`
CREATE TABLE IF NOT EXISTS `utilisateur` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `nom` VARCHAR(100) NOT NULL,
  `prenom` VARCHAR(100) NOT NULL,
  `email` VARCHAR(150) NOT NULL UNIQUE,
  `mot_de_passe` VARCHAR(255) NOT NULL,
  `role` ENUM('ADMIN', 'USER') NOT NULL DEFAULT 'USER',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table `salle`
CREATE TABLE IF NOT EXISTS `salle` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `nom` VARCHAR(100) NOT NULL,
  `capacite` INT NOT NULL,
  `localisation` VARCHAR(150) DEFAULT NULL,
  `description` TEXT DEFAULT NULL,
  `disponibilite` TINYINT(1) NOT NULL DEFAULT 1,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table `reservation`
CREATE TABLE IF NOT EXISTS `reservation` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `date_debut` DATETIME NOT NULL,
  `date_fin` DATETIME NOT NULL,
  `titre_evenement` VARCHAR(150) NOT NULL,
  `description` TEXT DEFAULT NULL,
  `statut` ENUM('EN_ATTENTE', 'CONFIRMEE', 'ANNULEE', 'REFUSEE') NOT NULL DEFAULT 'EN_ATTENTE',
  `utilisateur_id` BIGINT NOT NULL,
  `salle_id` BIGINT NOT NULL,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_reservation_utilisateur` FOREIGN KEY (`utilisateur_id`) REFERENCES `utilisateur` (`id`),
  CONSTRAINT `fk_reservation_salle` FOREIGN KEY (`salle_id`) REFERENCES `salle` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
