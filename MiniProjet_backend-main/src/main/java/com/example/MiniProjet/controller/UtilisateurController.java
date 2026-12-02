package com.example.MiniProjet.controller;

import com.example.MiniProjet.model.Reservation;
import com.example.MiniProjet.model.Utilisateur;
import com.example.MiniProjet.service.UtilisateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/utilisateurs")
public class UtilisateurController {

    @Autowired
    private UtilisateurService utilisateurService;

    // CREATION UTILISATEUR (publique sans JWT -> rôle USER forcé ; ADMIN authentifié peut choisir le rôle)
    @PostMapping
    public ResponseEntity<?> createUtilisateur(@RequestBody Utilisateur utilisateur) {
        try {
            Utilisateur u = utilisateurService.createUtilisateur(utilisateur);
            return ResponseEntity.status(HttpStatus.CREATED).body(u);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }

    // LECTURE TOUS LES UTILISATEURS (ADMIN)
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAllUtilisateurs() {
        try {
            List<Utilisateur> list = utilisateurService.getAllUtilisateurs();
            return ResponseEntity.ok(list);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // LECTURE D'UN UTILISATEUR VIA SON ID (ADMIN)
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getUtilisateurById(@PathVariable Long id) {
        try {
            Utilisateur u = utilisateurService.getUtilisateurById(id);
            return ResponseEntity.ok(u);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // MAJ D'UN UTILISATEUR (ADMIN)
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateUtilisateur(@PathVariable Long id, @RequestBody Utilisateur utilisateur) {
        try {
            Utilisateur updated = utilisateurService.updateUtilisateur(id, utilisateur);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // SUPPRESSION D'UN UTILISATEUR (ADMIN)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteUtilisateur(@PathVariable Long id) {
        try {
            utilisateurService.deleteUtilisateur(id);
            return ResponseEntity.ok("Utilisateur supprimé avec succès");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // RECHERCHE D'UN UTILISATEUR VIA UN MOT CLE (ADMIN)
    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> searchUtilisateurs(@RequestParam String keyword) {
        try {
            List<Utilisateur> resultats = utilisateurService.searchUtilisateurs(keyword);
            return ResponseEntity.ok(resultats);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // LISTER RESERVATIONS D'UN UTILISATEUR (ADMIN)
    @GetMapping("/{id}/reservations")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getReservationsByUtilisateur(@PathVariable Long id) {
        try {
            List<Reservation> reservations = utilisateurService.getReservationsByUtilisateur(id);
            return ResponseEntity.ok(reservations);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
