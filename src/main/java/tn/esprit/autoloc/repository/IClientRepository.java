package tn.esprit.autoloc.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.web.dto.TopClientDTO;

import java.util.List;
import java.util.Optional;

public interface IClientRepository extends JpaRepository<Client, Long> {
    Optional<Client> findByNomAndPrenom(String nom, String prenom);
    Optional<Client> findFirstByNomIgnoreCaseAndPrenomIgnoreCase(String nom, String prenom);

    // Atelier 9 - Requête JPQL 4 : Top N clients par nombre de réservations
    @Query("SELECT new tn.esprit.autoloc.web.dto.TopClientDTO(" +
           "cl.idClient, cl.nom, cl.prenom, cl.email, COUNT(r)) " +
           "FROM Client cl " +
           "LEFT JOIN cl.reservations r " +
           "GROUP BY cl.idClient, cl.nom, cl.prenom, cl.email " +
           "ORDER BY COUNT(r) DESC")
    List<TopClientDTO> findTopClientsParNombreReservations(Pageable pageable);
}
