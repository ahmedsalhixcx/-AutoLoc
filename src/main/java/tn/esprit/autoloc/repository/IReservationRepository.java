package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {
    Optional<Reservation> findByDateDebutAndDateFin(LocalDate dateDebut, LocalDate dateFin);
    Optional<Reservation> findFirstByDateDebutAndDateFin(LocalDate dateDebut, LocalDate dateFin);

    // Atelier 9 - Requête Keyword 2 : Réservations d'un client pour un véhicule entre deux dates de fin, ordonnées par dateFin décroissant
    List<Reservation> findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
            Long idClient,
            Long idVehicule,
            LocalDate dateDebut,
            LocalDate dateFin
    );

    @Query("SELECT r FROM Reservation r JOIN FETCH r.vehicule v " +
           "WHERE r.dateFin <= :currentDate AND r.statut <> :statutTerminee AND r.statut <> :statutAnnulee")
    List<Reservation> findReservationsTermineesACloturer(
            @Param("currentDate") LocalDate currentDate,
            @Param("statutTerminee") StatutReservation statutTerminee,
            @Param("statutAnnulee") StatutReservation statutAnnulee
    );
}
