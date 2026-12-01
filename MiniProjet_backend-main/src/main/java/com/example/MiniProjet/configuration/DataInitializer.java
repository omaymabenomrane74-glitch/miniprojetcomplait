package com.example.MiniProjet.configuration;

import com.example.MiniProjet.model.Reservation;
import com.example.MiniProjet.model.Role;
import com.example.MiniProjet.model.Salle;
import com.example.MiniProjet.model.StatutReservation;
import com.example.MiniProjet.model.Utilisateur;
import com.example.MiniProjet.repository.ReservationRepository;
import com.example.MiniProjet.repository.SalleRepository;
import com.example.MiniProjet.repository.UtilisateurRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(UtilisateurRepository utilisateurRepository,
                                   SalleRepository salleRepository,
                                   ReservationRepository reservationRepository,
                                   PasswordEncoder passwordEncoder) {
        return args -> {
            Utilisateur admin = utilisateurRepository.findByEmail("admin@reservation.com").orElse(null);
            if (admin == null) {
                admin = new Utilisateur();
                admin.setNom("Admin");
                admin.setPrenom("Système");
                admin.setEmail("admin@reservation.com");
                admin.setMotDePasse(passwordEncoder.encode("admin123"));
                admin.setRole(Role.ADMIN);
                admin = utilisateurRepository.save(admin);
            }

            Utilisateur user = utilisateurRepository.findByEmail("user@reservation.com").orElse(null);
            if (user == null) {
                user = new Utilisateur();
                user.setNom("Ben Omrane");
                user.setPrenom("Omayma");
                user.setEmail("user@reservation.com");
                user.setMotDePasse(passwordEncoder.encode("user123"));
                user.setRole(Role.USER);
                user = utilisateurRepository.save(user);
            }

            if (salleRepository.count() == 0) {
                Salle salleA = new Salle();
                salleA.setNom("Salle A");
                salleA.setCapacite(30);
                salleA.setLocalisation("Premier étage - Bloc A");
                salleA.setDescription("Salle équipée d'un vidéoprojecteur et tableau blanc");
                salleA.setDisponibilite(true);
                salleA = salleRepository.save(salleA);

                Salle salleB = new Salle();
                salleB.setNom("Salle B");
                salleB.setCapacite(20);
                salleB.setLocalisation("Deuxième étage - Bloc B");
                salleB.setDescription("Salle de réunion climatisée avec Wi-Fi haut débit");
                salleB.setDisponibilite(true);
                salleB = salleRepository.save(salleB);

                Salle amphi = new Salle();
                amphi.setNom("Amphithéâtre C");
                amphi.setCapacite(120);
                amphi.setLocalisation("Rez-de-chaussée");
                amphi.setDescription("Grand amphithéâtre pour conférences et séminaires");
                amphi.setDisponibilite(true);
                amphi = salleRepository.save(amphi);

                if (reservationRepository.count() == 0) {
                    LocalDateTime demain = LocalDateTime.now().plusDays(1).withHour(9).withMinute(0).withSecond(0).withNano(0);
                    Reservation r1 = new Reservation();
                    r1.setTitreEvenement("Réunion de projet Fullstack");
                    r1.setDescription("Présentation de l'avancement du mini-projet");
                    r1.setDateDebut(demain);
                    r1.setDateFin(demain.plusHours(2));
                    r1.setStatut(StatutReservation.CONFIRMEE);
                    r1.setSalle(salleA);
                    r1.setUtilisateur(user);
                    reservationRepository.save(r1);

                    LocalDateTime apresDemain = LocalDateTime.now().plusDays(2).withHour(14).withMinute(0).withSecond(0).withNano(0);
                    Reservation r2 = new Reservation();
                    r2.setTitreEvenement("Séminaire Angular & Spring Boot");
                    r2.setDescription("Atelier pratique sur les applications web");
                    r2.setDateDebut(apresDemain);
                    r2.setDateFin(apresDemain.plusHours(3));
                    r2.setStatut(StatutReservation.EN_ATTENTE);
                    r2.setSalle(amphi);
                    r2.setUtilisateur(admin);
                    reservationRepository.save(r2);
                }
            }
        };
    }
}
