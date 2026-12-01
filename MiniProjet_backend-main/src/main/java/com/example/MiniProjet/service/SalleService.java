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
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class SalleService {

    @Autowired
    private SalleRepository salleRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    //////////////////////////   1 : CREATION SALLE  //////////////////
    public Salle createSalle(Salle salle) {
        if (salle == null) {
            throw new RuntimeException("La salle ne peut pas être null");
        }
        if (salle.getNom() == null || salle.getNom().trim().isEmpty()) {
            throw new RuntimeException("Le nom de la salle est obligatoire");
        }
        if (salle.getCapacite() == null || salle.getCapacite() <= 0) {
            throw new RuntimeException("La capacité doit être supérieure à 0");
        }

        Optional<Salle> existingSalle = salleRepository.findByNom(salle.getNom().trim());
        if (existingSalle.isPresent()) {
            throw new RuntimeException("Une salle avec ce nom existe déjà");
        }

        salle.setNom(salle.getNom().trim());
        if (salle.getDisponibilite() == null) {
            salle.setDisponibilite(true);
        }

        return salleRepository.save(salle);
    }

    //////////////////////////   2 : LISTE DES SALLES   //////////////////
    public List<Salle> getAllSalles() {
        return salleRepository.findAll();
    }

    //////////////////////////   3 : RECHERCHE SALLE PAR ID   //////////////////
    public Salle getSalleById(Long id) {
        Optional<Salle> salle = salleRepository.findById(id);
        if (salle.isEmpty()) {
            throw new RuntimeException("Salle non trouvée");
        }
        return salle.get();
    }

    //////////////////////////   4 : SUPPRESSION SALLE VIA ID    //////////////////
    public void deleteSalle(Long id) {
        Optional<Salle> optionalSalle = salleRepository.findById(id);
        if (optionalSalle.isEmpty()) {
            throw new RuntimeException("Salle non trouvée avec ID: " + id);
        }

        List<Reservation> reservations = reservationRepository.findBySalleId(id);
        if (reservations != null && !reservations.isEmpty()) {
            throw new RuntimeException(
                    "Impossible de supprimer la salle (ID: " + id + ") car elle possède encore des réservations"
            );
        }

        salleRepository.deleteById(id);
    }

    //////////////////////////   5 : MAJ SALLE  //////////////////
    public Salle updateSalle(Long id, Salle upSalle) {
        Optional<Salle> existingOpt = salleRepository.findById(id);
        if (existingOpt.isEmpty()) {
            throw new RuntimeException("Salle non trouvée");
        }
        Salle existingSalle = existingOpt.get();

        if (upSalle.getNom() == null || upSalle.getNom().trim().isEmpty()) {
            throw new RuntimeException("Le nom de la salle est obligatoire");
        }
        if (upSalle.getCapacite() == null || upSalle.getCapacite() <= 0) {
            throw new RuntimeException("La capacité doit être supérieure à 0");
        }

        Optional<Salle> salleAvecMemeNom = salleRepository.findByNom(upSalle.getNom().trim());
        if (salleAvecMemeNom.isPresent() && !salleAvecMemeNom.get().getId().equals(id)) {
            throw new RuntimeException("Une salle avec ce nom existe déjà");
        }

        existingSalle.setNom(upSalle.getNom().trim());
        existingSalle.setCapacite(upSalle.getCapacite());
        existingSalle.setLocalisation(upSalle.getLocalisation());
        existingSalle.setDescription(upSalle.getDescription());
        if (upSalle.getDisponibilite() != null) {
            existingSalle.setDisponibilite(upSalle.getDisponibilite());
        }

        return salleRepository.save(existingSalle);
    }

    //////////////////////////   6 : RECHERCHE SALLE PAR MOT CLE  //////////////////
    public List<Salle> searchSalles(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return salleRepository.findAll();
        }
        return salleRepository.findByNomContainingIgnoreCaseOrLocalisationContainingIgnoreCase(keyword, keyword);
    }

    //////////////////////////   7 : RESERVATIONS / CRENEAUX D'UNE SALLE  //////////////////
    public List<Reservation> getReservationsBySalle(Long salleId) {
        if (salleRepository.findById(salleId).isEmpty()) {
            throw new RuntimeException("Salle non trouvée avec ID: " + salleId);
        }

        List<Reservation> all = reservationRepository.findBySalleId(salleId);
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Utilisateur currentUser = (auth != null && auth.getName() != null)
                ? utilisateurRepository.findByEmail(auth.getName()).orElse(null)
                : null;

        // ADMIN voit tous les détails
        if (currentUser != null && currentUser.getRole() == Role.ADMIN) {
            return all;
        }

        // USER voit ses propres réservations en détail, et uniquement les créneaux occupés anonymisés pour les autres
        List<Reservation> filtered = new ArrayList<>();
        for (Reservation r : all) {
            boolean isOwner = currentUser != null
                    && r.getUtilisateur() != null
                    && currentUser.getId().equals(r.getUtilisateur().getId());
            if (isOwner) {
                filtered.add(r);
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
                filtered.add(anon);
            }
        }
        return filtered;
    }
}
