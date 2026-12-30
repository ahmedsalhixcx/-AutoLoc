package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ReservationDTO;
import tn.esprit.autoloc.web.dto.TopClientDTO;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.mapper.AgenceMapper;
import tn.esprit.autoloc.web.mapper.ContratMapper;
import tn.esprit.autoloc.web.mapper.ReservationMapper;
import tn.esprit.autoloc.web.mapper.VehiculeMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RechercheServiceImpl implements IRechercheService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final IAgenceRepository agenceRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IClientRepository clientRepository;

    private final ContratMapper contratMapper;
    private final ReservationMapper reservationMapper;
    private final AgenceMapper agenceMapper;
    private final VehiculeMapper vehiculeMapper;

    @Override
    public List<ContratDTO> getContratsByClientNomEtPrenom(String nom, String prenom) {
        return contratRepository.findByReservationClientNomAndReservationClientPrenom(nom, prenom)
                .stream()
                .map(contratMapper::toDTO)
                .toList();
    }

    @Override
    public List<ReservationDTO> getReservationsByClientEtVehiculeEtDateFinBetween(
            Long idClient, Long idVehicule, LocalDate dateDebut, LocalDate dateFin) {
        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("La date de fin ne peut pas être antérieure à la date de début");
        }
        return reservationRepository
                .findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
                        idClient, idVehicule, dateDebut, dateFin)
                .stream()
                .map(reservationMapper::toDTO)
                .toList();
    }

    @Override
    public List<AgenceDTO> getAgencesByContratMontantSuperieurA(BigDecimal montant) {
        if (montant == null || montant.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Le montant doit être positif ou nul");
        }
        return agenceRepository.findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(montant)
                .stream()
                .map(agenceMapper::toDTO)
                .toList();
    }

    @Override
    public List<VehiculeDTO> getVehiculesDisponibles(
            String ville, CategorieVehicule categorie, LocalDate dateDebut, LocalDate dateFin) {
        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("La date de fin ne peut pas être antérieure à la date de début");
        }
        return vehiculeRepository.findVehiculesDisponibles(
                        ville,
                        categorie,
                        dateDebut,
                        dateFin,
                        StatutVehicule.DISPONIBLE,
                        StatutReservation.ANNULEE)
                .stream()
                .map(vehiculeMapper::toDTO)
                .toList();
    }

    @Override
    public List<ChiffreAffairesAgenceDTO> getChiffreAffairesParAgence() {
        return agenceRepository.calculerChiffreAffairesParAgence();
    }

    @Override
    public List<ContratDTO> getContratsArrivantAEcheanceSousNHeures(int nbHeures) {
        if (nbHeures < 0) {
            throw new IllegalArgumentException("Le nombre d'heures doit être positif ou nul");
        }
        LocalDate today = LocalDate.now();
        long jours = (long) Math.ceil(nbHeures / 24.0);
        LocalDate dateMax = today.plusDays(jours);

        return contratRepository.findContratsArrivantAEcheance(
                        today, dateMax, StatutReservation.TERMINEE, StatutReservation.ANNULEE)
                .stream()
                .map(contratMapper::toDTO)
                .toList();
    }

    @Override
    public List<TopClientDTO> getTop5ClientsParNombreReservations() {
        return clientRepository.findTopClientsParNombreReservations(PageRequest.of(0, 5));
    }
}
