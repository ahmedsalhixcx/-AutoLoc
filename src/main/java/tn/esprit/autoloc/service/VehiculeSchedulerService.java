package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class VehiculeSchedulerService implements IVehiculeSchedulerService {

    private final IReservationRepository reservationRepository;
    private final IVehiculeRepository vehiculeRepository;

    /**
     * Service planifié (VehiculeSchedulerService) chaque jour à 1h du matin.
     * Remet le statut d'un véhicule à DISPONIBLE à la fin d'une location
     * et clôture le statut de la location (StatutReservation.TERMINEE).
     * Expression cron : 0 0 1 * * *
     */
    @Override
    @Scheduled(cron = "${scheduler.vehicules.cron:0 0 1 * * *}")
    @Transactional
    public int libererVehiculesEtCloturerLocations() {
        LocalDate today = LocalDate.now();

        log.info("=== [SCHEDULER 01:00] Clôture des locations terminées et libération des véhicules au {} ===", today);

        List<Reservation> reservationsACloturer = reservationRepository.findReservationsTermineesACloturer(
                today, StatutReservation.TERMINEE, StatutReservation.ANNULEE
        );

        if (reservationsACloturer.isEmpty()) {
            log.info("Aucune location à clôturer.");
            return 0;
        }

        log.info(">>> {} location(s) terminée(s) à clôturer :", reservationsACloturer.size());

        for (Reservation reservation : reservationsACloturer) {
            reservation.setStatut(StatutReservation.TERMINEE);
            Vehicule vehicule = reservation.getVehicule();
            if (vehicule != null) {
                vehicule.setStatut(StatutVehicule.DISPONIBLE);
                vehiculeRepository.save(vehicule);
                log.info(" - Réservation #{} marquée TERMINEE (dateFin={}). Véhicule #{} [{}] remis à DISPONIBLE.",
                        reservation.getIdReservation(),
                        reservation.getDateFin(),
                        vehicule.getIdVehicule(),
                        vehicule.getImmatriculation());
            } else {
                log.info(" - Réservation #{} marquée TERMINEE (aucun véhicule rattaché).", reservation.getIdReservation());
            }
            reservationRepository.save(reservation);
        }

        log.info("=== [SCHEDULER 01:00] Traitement achevé : {} location(s) clôturée(s) ===", reservationsACloturer.size());
        return reservationsACloturer.size();
    }
}
