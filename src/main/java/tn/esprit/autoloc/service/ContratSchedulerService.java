package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.mapper.ContratMapper;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContratSchedulerService implements IContratSchedulerService {

    private final IContratRepository contratRepository;
    private final ContratMapper contratMapper;

    /**
     * Tâche planifiée tous les jours de la semaine à 7h00 du matin.
     * Expression cron standard Spring : "0 0 7 * * *" (chaque jour à 7h) ou "0 0 7 * * MON-FRI" (jours de semaine ouvrés).
     */
    @Override
    @Scheduled(cron = "${scheduler.contrats.cron:0 0 7 * * *}")
    @Transactional(readOnly = true)
    public List<ContratDTO> identifierContratsSous48Heures() {
        LocalDate today = LocalDate.now();
        LocalDate dans48h = today.plusDays(2);

        log.info("=== [SCHEDULER 07:00] Identification des contrats arrivant à échéance sous 48h (entre {} et {}) ===", today, dans48h);

        List<Contrat> contrats = contratRepository.findContratsArrivantAEcheance(
                today, dans48h, StatutReservation.TERMINEE, StatutReservation.ANNULEE
        );

        if (contrats.isEmpty()) {
            log.info("Aucun contrat n'arrive à échéance sous 48 heures.");
        } else {
            log.info(">>> {} contrat(s) arrivant à échéance sous 48 heures identifié(s) :", contrats.size());
            for (Contrat c : contrats) {
                String clientInfo = (c.getReservation() != null && c.getReservation().getClient() != null)
                        ? c.getReservation().getClient().getNom() + " " + c.getReservation().getClient().getPrenom()
                        : "Non renseigné";
                String vehiculeInfo = (c.getReservation() != null && c.getReservation().getVehicule() != null)
                        ? c.getReservation().getVehicule().getImmatriculation() + " (" + c.getReservation().getVehicule().getMarque() + " " + c.getReservation().getVehicule().getModele() + ")"
                        : "Non renseigné";
                LocalDate dateEcheance = c.getReservation() != null ? c.getReservation().getDateFin() : null;

                log.info(" - Contrat #{} | Date échéance : {} | Montant : {} TND | Client : {} | Véhicule : {}",
                        c.getIdContrat(), dateEcheance, c.getMontantTotal(), clientInfo, vehiculeInfo);
            }
        }

        return contrats.stream().map(contratMapper::toDTO).toList();
    }
}
