package com.example.MiniProjet.service;

import com.example.MiniProjet.model.Reservation;
import com.example.MiniProjet.model.Role;
import com.example.MiniProjet.model.Salle;
import com.example.MiniProjet.model.StatutReservation;
import com.example.MiniProjet.model.Utilisateur;
import com.example.MiniProjet.repository.ReservationRepository;
import com.example.MiniProjet.repository.SalleRepository;
import com.example.MiniProjet.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private SalleRepository salleRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    private Utilisateur getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            throw new AccessDeniedException("Utilisateur non authentifié");
        }
        return utilisateurRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new AccessDeniedException("Utilisateur connecté introuvable"));
    }

    private boolean isAdmin(Utilisateur user) {
        return user != null && user.getRole() == Role.ADMIN;
    }

    //////////////////////////   1 : CREATION RESERVATION (ADMIN & USER)  //////////////////
    @Transactional
    public Reservation createReservation(Reservation reservation) {
        Utilisateur currentUser = getCurrentUser();

        if (reservation == null) {
            throw new RuntimeException("La réservation ne peut pas être null");
        }
        if (reservation.getTitreEvenement() == null || reservation.getTitreEvenement().trim().isEmpty()) {
            throw new RuntimeException("Le titre de l'événement est obligatoire");
        }
        if (reservation.getDateDebut() == null || reservation.getDateFin() == null) {
            throw new RuntimeException("Les dates de début et de fin sont obligatoires");
        }
        if (!reservation.getDateFin().isAfter(reservation.getDateDebut())) {
            throw new RuntimeException("La date de fin doit être postérieure à la date de début");
        }
        if (reservation.getSalle() == null || reservation.getSalle().getId() == null) {
            throw new RuntimeException("La salle est obligatoire");
        }

        // Verrou pessimiste sur la salle pour éviter les conflits simultanés
        Salle salle = salleRepository.findByIdForUpdate(reservation.getSalle().getId())
                .orElseThrow(() -> new RuntimeException("Salle non trouvée"));

        if (!Boolean.TRUE.equals(salle.getDisponibilite())) {
            throw new RuntimeException("Cette salle n'est pas disponible pour réservation");
        }

        // Vérifier chevauchement horaire
        boolean conflit = reservationRepository.existsOverlapping(
                salle.getId(), reservation.getDateDebut(), reservation.getDateFin(), null);
        if (conflit) {
            throw new IllegalStateException("Cette salle est déjà réservée pour ce créneau horaire");
        }

        // Sécurité d'identité et de statut :
        // - USER : identité TOUJOURS issue du token JWT, statut TOUJOURS EN_ATTENTE
        // - ADMIN : peut réserver pour lui-même ou pour un autre utilisateur
        Utilisateur proprietaire;
        StatutReservation statutInitial;

        if (isAdmin(currentUser)) {
            if (reservation.getUtilisateur() != null && reservation.getUtilisateur().getId() != null) {
                proprietaire = utilisateurRepository.findById(reservation.getUtilisateur().getId())
                        .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            } else {
                proprietaire = currentUser;
            }
            statutInitial = reservation.getStatut() != null ? reservation.getStatut() : StatutReservation.EN_ATTENTE;
        } else {
            proprietaire = currentUser;
            statutInitial = StatutReservation.EN_ATTENTE;
        }

        Reservation nouvelle = new Reservation();
        nouvelle.setTitreEvenement(reservation.getTitreEvenement().trim());
        nouvelle.setDescription(reservation.getDescription());
        nouvelle.setDateDebut(reservation.getDateDebut());
        nouvelle.setDateFin(reservation.getDateFin());
        nouvelle.setSalle(salle);
        nouvelle.setUtilisateur(proprietaire);
        nouvelle.setStatut(statutInitial);

        return reservationRepository.save(nouvelle);
    }

    //////////////////////////   2 : LISTE DES RESERVATIONS (ADMIN = toutes, USER = les siennes)   //////////////////
    public List<Reservation> getAllReservations() {
        Utilisateur currentUser = getCurrentUser();
        if (isAdmin(currentUser)) {
            return reservationRepository.findAll();
        }
        return reservationRepository.findByUtilisateurId(currentUser.getId());
    }

    //////////////////////////   2b : CALENDRIER DE TOUTES LES SALLES (anonymisé pour USER)   //////////////////
    public List<Reservation> getCalendrierReservations() {
        Utilisateur currentUser = getCurrentUser();
        List<Reservation> all = reservationRepository.findAll();

        if (isAdmin(currentUser)) {
            return all;
        }

        // USER voit ses propres réservations en détail, et les créneaux occupés des autres sans infos privées
        List<Reservation> result = new ArrayList<>();
        for (Reservation r : all) {
            boolean isOwner = r.getUtilisateur() != null && currentUser.getId().equals(r.getUtilisateur().getId());
            if (isOwner) {
                result.add(r);
            } else if (r.getStatut() == StatutReservation.EN_ATTENTE || r.getStatut() == StatutReservation.CONFIRMEE) {
                Reservation anon = new Reservation();
                anon.setId(r.getId());
                anon.setSalle(r.getSalle());
                anon.setDateDebut(r.getDateDebut());
                anon.setDateFin(r.getDateFin());
                anon.setStatut(r.getStatut());
                anon.setTitreEvenement("Créneau occupé");
                anon.setDescription(null);
                anon.setUtilisateur(null);
                result.add(anon);
            }
        }
        return result;
    }

    //////////////////////////   3 : LECTURE RESERVATION PAR ID (ADMIN ou propriétaire)   //////////////////
    public Reservation getReservationById(Long id) {
        Utilisateur currentUser = getCurrentUser();
        Optional<Reservation> existing = reservationRepository.findById(id);
        if (existing.isEmpty()) {
            throw new RuntimeException("Réservation non trouvée");
        }
        Reservation res = existing.get();
        if (!isAdmin(currentUser) && (res.getUtilisateur() == null || !res.getUtilisateur().getId().equals(currentUser.getId()))) {
            throw new AccessDeniedException("Accès refusé : vous ne pouvez consulter que vos propres réservations");
        }
        return res;
    }

    //////////////////////////   4 : MAJ RESERVATION (ADMIN uniquement)  //////////////////
    @Transactional
    public Reservation updateReservation(Long id, Reservation upReservation) {
        Optional<Reservation> existingOpt = reservationRepository.findById(id);
        if (existingOpt.isEmpty()) {
            throw new RuntimeException("Réservation non trouvée");
        }
        Reservation existing = existingOpt.get();

        if (upReservation.getTitreEvenement() == null || upReservation.getTitreEvenement().trim().isEmpty()) {
            throw new RuntimeException("Le titre de l'événement est obligatoire");
        }
        if (upReservation.getDateDebut() == null || upReservation.getDateFin() == null) {
            throw new RuntimeException("Les dates de début et de fin sont obligatoires");
        }
        if (!upReservation.getDateFin().isAfter(upReservation.getDateDebut())) {
            throw new RuntimeException("La date de fin doit être postérieure à la date de début");
        }

        Long targetSalleId = (upReservation.getSalle() != null && upReservation.getSalle().getId() != null)
                ? upReservation.getSalle().getId()
                : existing.getSalle().getId();

        Salle salle = salleRepository.findByIdForUpdate(targetSalleId)
                .orElseThrow(() -> new RuntimeException("Salle non trouvée"));

        StatutReservation newStatut = upReservation.getStatut() != null ? upReservation.getStatut() : existing.getStatut();
        if (newStatut == StatutReservation.EN_ATTENTE || newStatut == StatutReservation.CONFIRMEE) {
            boolean conflit = reservationRepository.existsOverlapping(
                    salle.getId(), upReservation.getDateDebut(), upReservation.getDateFin(), id);
            if (conflit) {
                throw new IllegalStateException("Cette salle est déjà réservée pour ce créneau horaire");
            }
        }

        existing.setTitreEvenement(upReservation.getTitreEvenement().trim());
        existing.setDescription(upReservation.getDescription());
        existing.setDateDebut(upReservation.getDateDebut());
        existing.setDateFin(upReservation.getDateFin());
        existing.setSalle(salle);
        existing.setStatut(newStatut);

        if (upReservation.getUtilisateur() != null && upReservation.getUtilisateur().getId() != null) {
            Utilisateur utilisateur = utilisateurRepository.findById(upReservation.getUtilisateur().getId())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            existing.setUtilisateur(utilisateur);
        }

        return reservationRepository.save(existing);
    }

    //////////////////////////   5 : SUPPRESSION RESERVATION (ADMIN uniquement)  //////////////////
    public void deleteReservation(Long id) {
        Optional<Reservation> optionalReservation = reservationRepository.findById(id);
        if (optionalReservation.isEmpty()) {
            throw new RuntimeException("Réservation non trouvée avec ID: " + id);
        }
        reservationRepository.deleteById(id);
    }

    //////////////////////////   6 : RECHERCHE RESERVATION PAR MOT CLE  //////////////////
    public List<Reservation> searchReservations(String keyword) {
        Utilisateur currentUser = getCurrentUser();
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllReservations();
        }
        if (isAdmin(currentUser)) {
            return reservationRepository.findByTitreEvenementContainingIgnoreCase(keyword);
        }
        return reservationRepository.findByUtilisateurIdAndTitreEvenementContainingIgnoreCase(currentUser.getId(), keyword);
    }

    //////////////////////////   7 : RECHERCHE RESERVATIONS PAR PERIODE  //////////////////
    public List<Reservation> rechercherReservationsParPeriode(LocalDateTime debut, LocalDateTime fin) {
        if (debut.isAfter(fin)) {
            throw new RuntimeException("La date de début doit être avant la date de fin");
        }
        Utilisateur currentUser = getCurrentUser();
        if (isAdmin(currentUser)) {
            return reservationRepository.findByDateDebutBetween(debut, fin);
        }
        return reservationRepository.findByUtilisateurIdAndDateDebutBetween(currentUser.getId(), debut, fin);
    }

    //////////////////////////   8 : CHANGER STATUT (ADMIN : CONFIRMEE / REFUSEE / ANNULEE)  //////////////////
    @Transactional
    public Reservation changerStatut(Long id, StatutReservation statut) {
        Reservation existing = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Réservation non trouvée avec ID: " + id));

        if (statut == StatutReservation.CONFIRMEE || statut == StatutReservation.EN_ATTENTE) {
            salleRepository.findByIdForUpdate(existing.getSalle().getId())
                    .orElseThrow(() -> new RuntimeException("Salle non trouvée"));
            boolean conflit = reservationRepository.existsOverlapping(
                    existing.getSalle().getId(), existing.getDateDebut(), existing.getDateFin(), id);
            if (conflit) {
                throw new IllegalStateException("Impossible de confirmer : un conflit horaire existe sur cette salle");
            }
        }

        existing.setStatut(statut);
        return reservationRepository.save(existing);
    }

    //////////////////////////   9 : ANNULER RESERVATION (ADMIN ou USER propriétaire)  //////////////////
    @Transactional
    public Reservation annulerReservation(Long id) {
        Utilisateur currentUser = getCurrentUser();
        Reservation existing = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Réservation non trouvée avec ID: " + id));

        if (!isAdmin(currentUser) && (existing.getUtilisateur() == null || !existing.getUtilisateur().getId().equals(currentUser.getId()))) {
            throw new AccessDeniedException("Accès refusé : vous ne pouvez annuler que vos propres réservations");
        }

        if (existing.getStatut() == StatutReservation.ANNULEE) {
            throw new RuntimeException("Cette réservation est déjà annulée");
        }
        if (!isAdmin(currentUser) && existing.getStatut() == StatutReservation.REFUSEE) {
            throw new RuntimeException("Une réservation refusée ne peut pas être annulée");
        }

        existing.setStatut(StatutReservation.ANNULEE);
        return reservationRepository.save(existing);
    }
}
