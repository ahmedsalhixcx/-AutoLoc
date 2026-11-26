package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.mapper.ContratMapper;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SchedulerServicesTest {

    @Mock
    private IContratRepository contratRepository;

    @Mock
    private ContratMapper contratMapper;

    @InjectMocks
    private ContratSchedulerService contratSchedulerService;

    @Mock
    private IReservationRepository reservationRepository;

    @Mock
    private IVehiculeRepository vehiculeRepository;

    @InjectMocks
    private VehiculeSchedulerService vehiculeSchedulerService;

    @Test
    void testIdentifierContratsSous48Heures() {
        Contrat contrat = new Contrat();
        contrat.setIdContrat(1L);

        ContratDTO dto = ContratDTO.builder().idContrat(1L).build();

        when(contratRepository.findContratsArrivantAEcheance(any(LocalDate.class), any(LocalDate.class), eq(StatutReservation.TERMINEE), eq(StatutReservation.ANNULEE)))
                .thenReturn(List.of(contrat));
        when(contratMapper.toDTO(contrat)).thenReturn(dto);

        List<ContratDTO> result = contratSchedulerService.identifierContratsSous48Heures();

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getIdContrat());
        verify(contratRepository, times(1)).findContratsArrivantAEcheance(any(), any(), eq(StatutReservation.TERMINEE), eq(StatutReservation.ANNULEE));
    }

    @Test
    void testLibererVehiculesEtCloturerLocations() {
        Vehicule vehicule = new Vehicule();
        vehicule.setIdVehicule(10L);
        vehicule.setStatut(StatutVehicule.LOUE);

        Reservation reservation = new Reservation();
        reservation.setIdReservation(100L);
        reservation.setStatut(StatutReservation.CONFIRMEE);
        reservation.setVehicule(vehicule);

        when(reservationRepository.findReservationsTermineesACloturer(any(LocalDate.class), eq(StatutReservation.TERMINEE), eq(StatutReservation.ANNULEE)))
                .thenReturn(List.of(reservation));

        int clotures = vehiculeSchedulerService.libererVehiculesEtCloturerLocations();

        assertEquals(1, clotures);
        assertEquals(StatutReservation.TERMINEE, reservation.getStatut());
        assertEquals(StatutVehicule.DISPONIBLE, vehicule.getStatut());

        verify(vehiculeRepository, times(1)).save(vehicule);
        verify(reservationRepository, times(1)).save(reservation);
    }
}
