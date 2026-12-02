CREATE DATABASE IF NOT EXISTS `bd_reservation_salles`
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `bd_reservation_salles`;

-- Table `utilisateur`
CREATE TABLE IF NOT EXISTS `utilisateur` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `nom` VARCHAR(255) DEFAULT NULL,
  `prenom` VARCHAR(255) DEFAULT NULL,
  `email` VARCHAR(255) DEFAULT NULL,
  `mot_de_passe` VARCHAR(255) DEFAULT NULL,
  `role` ENUM('ADMIN', 'USER') DEFAULT 'USER',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_utilisateur_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table `salle`
CREATE TABLE IF NOT EXISTS `salle` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `nom` VARCHAR(255) DEFAULT NULL,
  `capacite` INT DEFAULT NULL,
  `localisation` VARCHAR(255) DEFAULT NULL,
  `description` TEXT DEFAULT NULL,
  `disponibilite` BIT(1) DEFAULT b'1',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table `reservation`
CREATE TABLE IF NOT EXISTS `reservation` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `date_debut` DATETIME(6) DEFAULT NULL,
  `date_fin` DATETIME(6) DEFAULT NULL,
  `titre_evenement` VARCHAR(255) DEFAULT NULL,
  `description` TEXT DEFAULT NULL,
  `statut` ENUM('ANNULEE', 'CONFIRMEE', 'EN_ATTENTE', 'REFUSEE') DEFAULT 'EN_ATTENTE',
  `salle_id` BIGINT DEFAULT NULL,
  `utilisateur_id` BIGINT DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_reservation_salle` (`salle_id`),
  KEY `idx_reservation_utilisateur` (`utilisateur_id`),
  CONSTRAINT `fk_reservation_salle` FOREIGN KEY (`salle_id`) REFERENCES `salle` (`id`),
  CONSTRAINT `fk_reservation_utilisateur` FOREIGN KEY (`utilisateur_id`) REFERENCES `utilisateur` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Données `utilisateur`
INSERT INTO `utilisateur` (`id`, `nom`, `prenom`, `email`, `mot_de_passe`, `role`) VALUES
(1, 'Admin', 'Système', 'admin@reservation.com', '$2a$10$r2qzIt6tn.Y4d9i7oSpP1eyb11PG.YJoZUFhbj0PBe1.ouiAc2I3G', 'ADMIN'),
(2, 'Ben Omrane', 'Omayma', 'user@reservation.com', '$2a$10$r1UyXAbXwjmp0XdnOa5qw.A1Hr6F6TUxIsuyzr0Veu0Ut08N3Xq7a', 'USER'),
(5, 'goua', 'nour', 'nour@gmail.com', '$2a$10$0mAyKyaBl2qdEeC2reV6t.jIUxCfOxOubQvtTPGUHyuWxd7VJDgzK', 'ADMIN'),
(13, 'ben omrane', 'ons', 'ons@gmail.com', '$2a$10$ZXqiKY4hLgu75aVz62.Bf.Ya6hWy8q5rkK184kiUwijVsM3EZYL9q', 'USER'),
(14, 'ben omrane', 'ons', 'ones@gmail.com', '$2a$10$P/RipwfFaY0HnVSB3f7p.uAWaz39HsidSM68LnTspxO9ND8cDkk6O', 'USER'),
(15, 'maram', 'bo', 'maram11@gmail.com', '$2a$10$4Z3ayi.L528fI5WBIAgrre2aS2bSlbUePPvkxT/5RY8B3BZnY6UwW', 'ADMIN');

-- Données `salle`
INSERT INTO `salle` (`id`, `nom`, `capacite`, `localisation`, `description`, `disponibilite`) VALUES
(1, 'Salle A', 30, 'Premier étage - Bloc A', 'Salle équipée d''un vidéoprojecteur et tableau blanc', b'1'),
(3, 'Amphithéâtre C', 120, 'Rez-de-chaussée', 'Grand amphithéâtre pour conférences et séminaires', b'1');

-- Données `reservation`
INSERT INTO `reservation` (`id`, `date_debut`, `date_fin`, `titre_evenement`, `description`, `statut`, `salle_id`, `utilisateur_id`) VALUES
(1, '2026-12-02 09:00:00.000000', '2026-12-02 11:00:00.000000', 'Réunion de projet Fullstack', 'Présentation de l''avancement du mini-projet', 'ANNULEE', 1, 2),
(7, '2026-12-24 22:01:00.000000', '2026-12-26 22:01:00.000000', 'event', 'jh', 'EN_ATTENTE', 3, 2),
(8, '2027-01-02 22:39:00.000000', '2027-01-30 22:39:00.000000', 'event', ' b', 'EN_ATTENTE', 1, 5),
(11, '2026-12-31 01:54:00.000000', '2027-01-10 01:54:00.000000', 'evenementt', 'event', 'CONFIRMEE', 3, 1);
