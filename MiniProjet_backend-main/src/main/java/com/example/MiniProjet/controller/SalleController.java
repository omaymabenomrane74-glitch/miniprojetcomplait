package com.example.MiniProjet.controller;

import com.example.MiniProjet.model.Reservation;
import com.example.MiniProjet.model.Salle;
import com.example.MiniProjet.service.SalleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/salles")
public class SalleController {

    @Autowired
    private SalleService salleService;

    //////////////////////////   1 : CREATION SALLE (ADMIN)   //////////////////
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createSalle(@RequestBody Salle salle) {
        try {
            Salle newSalle = salleService.createSalle(salle);
            return ResponseEntity.status(HttpStatus.CREATED).body(newSalle);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    //////////////////////////   2 : LISTE SALLES (ADMIN & USER)   //////////////////
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<?> getAllSalles() {
        try {
            List<Salle> salles = salleService.getAllSalles();
            return ResponseEntity.ok(salles);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    //////////////////////////   3 : DETAIL SALLE (ADMIN & USER)   //////////////////
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<?> getSalleById(@PathVariable Long id) {
        try {
            Salle salle = salleService.getSalleById(id);
            return ResponseEntity.ok(salle);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    //////////////////////////   4 : SUPPRESSION SALLE (ADMIN)   //////////////////
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteSalle(@PathVariable Long id) {
        try {
            salleService.deleteSalle(id);
            return ResponseEntity.ok("Salle supprimée avec succès");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    //////////////////////////   5 : MODIFICATION SALLE (ADMIN)   //////////////////
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateSalle(@PathVariable Long id, @RequestBody Salle upSalle) {
        try {
            Salle updatedSalle = salleService.updateSalle(id, upSalle);
            return ResponseEntity.ok(updatedSalle);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    //////////////////////////   6 : RECHERCHE SALLE (ADMIN & USER)   //////////////////
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<?> searchSalles(@RequestParam String keyword) {
        try {
            List<Salle> resultats = salleService.searchSalles(keyword);
            return ResponseEntity.ok(resultats);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    //////////////////////////   7 : CRENEAUX / RESERVATIONS D'UNE SALLE   //////////////////
    @GetMapping("/{id}/reservations")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<?> getReservationsBySalle(@PathVariable Long id) {
        try {
            List<Reservation> reservations = salleService.getReservationsBySalle(id);
            return ResponseEntity.ok(reservations);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
