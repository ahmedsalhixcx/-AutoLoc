package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ReservationDTO;
import tn.esprit.autoloc.web.dto.TopClientDTO;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface IRechercheService {

    // === Requêtes Keyword ===
    List<ContratDTO> getContratsByClientNomEtPrenom(String nom, String prenom);

    List<ReservationDTO> getReservationsByClientEtVehiculeEtDateFinBetween(
            Long idClient, Long idVehicule, LocalDate dateDebut, LocalDate dateFin);

    List<AgenceDTO> getAgencesByContratMontantSuperieurA(BigDecimal montant);

    // === Requêtes JPQL (@Query) ===
    List<VehiculeDTO> getVehiculesDisponibles(
            String ville, CategorieVehicule categorie, LocalDate dateDebut, LocalDate dateFin);

    List<ChiffreAffairesAgenceDTO> getChiffreAffairesParAgence();

    List<ContratDTO> getContratsArrivantAEcheanceSousNHeures(int nbHeures);

    List<TopClientDTO> getTop5ClientsParNombreReservations();
}
