package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO;

import java.math.BigDecimal;
import java.util.List;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    // Atelier 9 - Requête Keyword 3 : Agences ayant un contrat dont le montant total est supérieur à un montant donné
    List<Agence> findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(BigDecimal montant);

    // Atelier 9 - Requête JPQL 2 : Chiffre d'affaires (somme des montants de contrats) par agence
    @Query("SELECT new tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO(" +
           "a.idAgence, a.nom, a.ville, COALESCE(SUM(c.montantTotal), 0)) " +
           "FROM Agence a " +
           "LEFT JOIN a.vehicules v " +
           "LEFT JOIN v.reservations r " +
           "LEFT JOIN r.contrat c " +
           "GROUP BY a.idAgence, a.nom, a.ville")
    List<ChiffreAffairesAgenceDTO> calculerChiffreAffairesParAgence();
}
