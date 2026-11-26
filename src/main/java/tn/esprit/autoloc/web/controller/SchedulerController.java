package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.service.IContratSchedulerService;
import tn.esprit.autoloc.service.IVehiculeSchedulerService;
import tn.esprit.autoloc.web.dto.ContratDTO;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "Schedulers", description = "Déclencheurs manuels pour tester les tâches planifiées de l'Atelier 8")
@RestController
@RequestMapping("/schedulers")
@RequiredArgsConstructor
public class SchedulerController {

    private final IContratSchedulerService contratSchedulerService;
    private final IVehiculeSchedulerService vehiculeSchedulerService;

    @Operation(summary = "Tester la tâche planifiée de 7h : Identifier les contrats arrivant à échéance sous 48h")
    @ApiResponse(responseCode = "200", description = "Liste des contrats arrivant à échéance sous 48 heures")
    @GetMapping("/contrats-echeance-48h")
    public List<ContratDTO> identifierContratsSous48Heures() {
        return contratSchedulerService.identifierContratsSous48Heures();
    }

    @Operation(summary = "Tester la tâche planifiée de 1h : Libérer les véhicules et clôturer les locations terminées")
    @ApiResponse(responseCode = "200", description = "Nombre de réservations clôturées et véhicules libérés")
    @PostMapping("/liberer-vehicules-locations-terminees")
    public Map<String, Object> libererVehiculesEtCloturerLocations() {
        int count = vehiculeSchedulerService.libererVehiculesEtCloturerLocations();
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("statut", "SUCCESS");
        response.put("message", "Clôture des locations et libération des véhicules effectuées.");
        response.put("nombreLocationsCloturees", count);
        return response;
    }
}
