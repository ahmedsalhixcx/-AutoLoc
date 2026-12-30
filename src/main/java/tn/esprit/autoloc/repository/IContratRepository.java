package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.StatutReservation;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IContratRepository extends JpaRepository<Contrat, Long> {
    Optional<Contrat> findFirstByDateSignature(LocalDate dateSignature);
    Optional<Contrat> findFirstByDateSignatureAndReservationIsNull(LocalDate dateSignature);

    // Atelier 9 - Requête Keyword 1 : Contrats d'un client par son nom et son prénom
    List<Contrat> findByReservationClientNomAndReservationClientPrenom(String nom, String prenom);

    // Atelier 8 & 9 - Requête JPQL 3 : Contrats arrivant à échéance sous N heures
    @Query("SELECT c FROM Contrat c JOIN FETCH c.reservation r LEFT JOIN FETCH r.client LEFT JOIN FETCH r.vehicule " +
           "WHERE r.dateFin BETWEEN :today AND :dateMax AND r.statut <> :statutTerminee AND r.statut <> :statutAnnulee")
    List<Contrat> findContratsArrivantAEcheance(
            @Param("today") LocalDate today,
            @Param("dateMax") LocalDate dateMax,
            @Param("statutTerminee") StatutReservation statutTerminee,
            @Param("statutAnnulee") StatutReservation statutAnnulee
    );
}
