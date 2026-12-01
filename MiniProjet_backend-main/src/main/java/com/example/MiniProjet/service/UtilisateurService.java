package com.example.MiniProjet.service;

import com.example.MiniProjet.model.Reservation;
import com.example.MiniProjet.model.Role;
import com.example.MiniProjet.model.Utilisateur;
import com.example.MiniProjet.repository.ReservationRepository;
import com.example.MiniProjet.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UtilisateurService {

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    //////////////////////////   1 : CREATION UTILISATEUR  //////////////////
    public Utilisateur createUtilisateur(Utilisateur utilisateur) {
        if (utilisateur == null) {
            throw new RuntimeException("L'utilisateur ne peut pas être null");
        }
        if (utilisateur.getNom() == null || utilisateur.getNom().trim().isEmpty()) {
            throw new RuntimeException("Le nom est obligatoire");
        }
        if (utilisateur.getPrenom() == null || utilisateur.getPrenom().trim().isEmpty()) {
            throw new RuntimeException("Le prénom est obligatoire");
        }
        if (utilisateur.getEmail() == null || utilisateur.getEmail().trim().isEmpty()) {
            throw new RuntimeException("L'email est obligatoire");
        }
        if (utilisateur.getMotDePasse() == null || utilisateur.getMotDePasse().trim().isEmpty()) {
            throw new RuntimeException("Le mot de passe est obligatoire");
        }

        Optional<Utilisateur> existing = utilisateurRepository.findByEmail(utilisateur.getEmail().trim());
        if (existing.isPresent()) {
            throw new RuntimeException("Un utilisateur avec cet email existe déjà");
        }

        utilisateur.setEmail(utilisateur.getEmail().trim());
        utilisateur.setMotDePasse(passwordEncoder.encode(utilisateur.getMotDePasse()));
        if (utilisateur.getRole() == null) {
            utilisateur.setRole(Role.USER);
        }

        return utilisateurRepository.save(utilisateur);
    }

    //////////////////////////   2 : LISTE DES UTILISATEURS   //////////////////
    public List<Utilisateur> getAllUtilisateurs() {
        return utilisateurRepository.findAll();
    }

    //////////////////////////   3 : RECHERCHE UTILISATEUR PAR ID   //////////////////
    public Utilisateur getUtilisateurById(Long id) {
        Optional<Utilisateur> utilisateur = utilisateurRepository.findById(id);
        if (utilisateur.isEmpty()) {
            throw new RuntimeException("Utilisateur non trouvé avec ID: " + id);
        }
        return utilisateur.get();
    }

    //////////////////////////   4 : SUPPRESSION UTILISATEUR VIA ID    //////////////////
    public void deleteUtilisateur(Long id) {
        Optional<Utilisateur> optionalUtilisateur = utilisateurRepository.findById(id);
        if (optionalUtilisateur.isEmpty()) {
            throw new RuntimeException("Utilisateur non trouvé avec ID: " + id);
        }

        List<Reservation> reservations = reservationRepository.findByUtilisateurId(id);
        if (reservations != null && !reservations.isEmpty()) {
            throw new RuntimeException(
                    "Impossible de supprimer l'utilisateur (ID: " + id + ") car il possède encore des réservations"
            );
        }

        utilisateurRepository.deleteById(id);
    }

    //////////////////////////   5 : MAJ UTILISATEUR  //////////////////
    public Utilisateur updateUtilisateur(Long id, Utilisateur upUtilisateur) {
        Optional<Utilisateur> existingOpt = utilisateurRepository.findById(id);
        if (existingOpt.isEmpty()) {
            throw new RuntimeException("Utilisateur non trouvé");
        }
        Utilisateur existing = existingOpt.get();

        if (upUtilisateur.getNom() == null || upUtilisateur.getNom().trim().isEmpty()) {
            throw new RuntimeException("Le nom est obligatoire");
        }
        if (upUtilisateur.getPrenom() == null || upUtilisateur.getPrenom().trim().isEmpty()) {
            throw new RuntimeException("Le prénom est obligatoire");
        }
        if (upUtilisateur.getEmail() == null || upUtilisateur.getEmail().trim().isEmpty()) {
            throw new RuntimeException("L'email est obligatoire");
        }

        Optional<Utilisateur> emailExist = utilisateurRepository.findByEmail(upUtilisateur.getEmail().trim());
        if (emailExist.isPresent() && !emailExist.get().getId().equals(id)) {
            throw new RuntimeException("Un utilisateur avec cet email existe déjà");
        }

        existing.setNom(upUtilisateur.getNom());
        existing.setPrenom(upUtilisateur.getPrenom());
        existing.setEmail(upUtilisateur.getEmail().trim());
        if (upUtilisateur.getRole() != null) {
            existing.setRole(upUtilisateur.getRole());
        }
        if (upUtilisateur.getMotDePasse() != null && !upUtilisateur.getMotDePasse().trim().isEmpty()) {
            existing.setMotDePasse(passwordEncoder.encode(upUtilisateur.getMotDePasse()));
        }

        return utilisateurRepository.save(existing);
    }

    //////////////////////////   6 : RECHERCHE UTILISATEUR PAR MOT CLE  //////////////////
    public List<Utilisateur> searchUtilisateurs(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return utilisateurRepository.findAll();
        }
        return utilisateurRepository.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrEmailContainingIgnoreCase(
                keyword, keyword, keyword);
    }

    //////////////////////////   7 : RESERVATIONS D'UN UTILISATEUR  //////////////////
    public List<Reservation> getReservationsByUtilisateur(Long utilisateurId) {
        if (utilisateurRepository.findById(utilisateurId).isEmpty()) {
            throw new RuntimeException("Utilisateur non trouvé avec ID: " + utilisateurId);
        }
        return reservationRepository.findByUtilisateurId(utilisateurId);
    }
}
