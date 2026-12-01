package com.example.MiniProjet.repository;

import com.example.MiniProjet.model.Salle;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SalleRepository extends JpaRepository<Salle, Long> {
    Optional<Salle> findByNom(String nom);
    List<Salle> findByNomContainingIgnoreCaseOrLocalisationContainingIgnoreCase(String nom, String localisation);

    // Verrou pessimiste sur la salle pour éviter les doubles réservations simultanées
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Salle s WHERE s.id = :id")
    Optional<Salle> findByIdForUpdate(@Param("id") Long id);
}
