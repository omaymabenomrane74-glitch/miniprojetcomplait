package com.example.MiniProjet.repository;

import com.example.MiniProjet.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findBySalleId(Long salleId);
    List<Reservation> findByUtilisateurId(Long utilisateurId);
    List<Reservation> findByTitreEvenementContainingIgnoreCase(String keyword);
    List<Reservation> findByUtilisateurIdAndTitreEvenementContainingIgnoreCase(Long utilisateurId, String keyword);
    List<Reservation> findByDateDebutBetween(LocalDateTime debut, LocalDateTime fin);
    List<Reservation> findByUtilisateurIdAndDateDebutBetween(Long utilisateurId, LocalDateTime debut, LocalDateTime fin);

    @Query("SELECT COUNT(r) > 0 FROM Reservation r " +
           "WHERE r.salle.id = :salleId " +
           "AND r.statut IN ('EN_ATTENTE', 'CONFIRMEE') " +
           "AND (r.dateDebut < :dateFin AND r.dateFin > :dateDebut) " +
           "AND (:excludeId IS NULL OR r.id != :excludeId)")
    boolean existsOverlapping(
            @Param("salleId") Long salleId,
            @Param("dateDebut") LocalDateTime dateDebut,
            @Param("dateFin") LocalDateTime dateFin,
            @Param("excludeId") Long excludeId
    );
}
