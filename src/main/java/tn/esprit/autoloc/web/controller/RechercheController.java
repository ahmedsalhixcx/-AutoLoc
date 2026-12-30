package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.service.IRechercheService;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ReservationDTO;
import tn.esprit.autoloc.web.dto.TopClientDTO;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Tag(name = "Recherches (Atelier 9)", description = "Requêtes dérivées (Keyword) et requêtes JPQL (@Query)")
@RestController
@RequestMapping("/recherches")
@RequiredArgsConstructor
public class RechercheController {

    private final IRechercheService rechercheService;

    // ==================== REQUÊTES KEYWORD ====================

    @Operation(summary = "Keyword 1 : Récupérer les contrats d'un client par son nom et prénom")
    @ApiResponse(responseCode = "200", description = "Liste des contrats récupérée avec succès")
    @GetMapping("/keyword/contrats-client")
    public List<ContratDTO> getContratsByClientNomEtPrenom(
            @Parameter(description = "Nom du client") @RequestParam String nom,
            @Parameter(description = "Prénom du client") @RequestParam String prenom) {
        return rechercheService.getContratsByClientNomEtPrenom(nom, prenom);
    }

    @Operation(summary = "Keyword 2 : Réservations d'un client pour un véhicule dont la date de fin est entre deux dates (tri décroissant)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des réservations récupérée avec succès"),
            @ApiResponse(responseCode = "400", description = "Plage de dates invalide")
    })
    @GetMapping("/keyword/reservations-client-vehicule")
    public List<ReservationDTO> getReservationsByClientEtVehiculeEtDateFinBetween(
            @Parameter(description = "Identifiant du client") @RequestParam Long idClient,
            @Parameter(description = "Identifiant du véhicule") @RequestParam Long idVehicule,
            @Parameter(description = "Date de début de la plage (YYYY-MM-DD)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @Parameter(description = "Date de fin de la plage (YYYY-MM-DD)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return rechercheService.getReservationsByClientEtVehiculeEtDateFinBetween(
                idClient, idVehicule, dateDebut, dateFin);
    }

    @Operation(summary = "Keyword 3 : Agences ayant un contrat dont le montant total est supérieur au montant donné")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des agences récupérée avec succès"),
            @ApiResponse(responseCode = "400", description = "Montant invalide")
    })
    @GetMapping("/keyword/agences-contrat-superieur")
    public List<AgenceDTO> getAgencesByContratMontantSuperieurA(
            @Parameter(description = "Montant minimal du contrat") @RequestParam BigDecimal montant) {
        return rechercheService.getAgencesByContratMontantSuperieurA(montant);
    }

    // ==================== REQUÊTES JPQL (@Query) ====================

    @Operation(summary = "JPQL 1 : Véhicules disponibles pour une ville, une catégorie et une période données")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des véhicules disponibles récupérée avec succès"),
            @ApiResponse(responseCode = "400", description = "Période invalide")
    })
    @GetMapping("/jpql/vehicules-disponibles")
    public List<VehiculeDTO> getVehiculesDisponibles(
            @Parameter(description = "Ville de l'agence") @RequestParam String ville,
            @Parameter(description = "Catégorie du véhicule") @RequestParam CategorieVehicule categorie,
            @Parameter(description = "Date de début souhaitée (YYYY-MM-DD)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @Parameter(description = "Date de fin souhaitée (YYYY-MM-DD)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return rechercheService.getVehiculesDisponibles(ville, categorie, dateDebut, dateFin);
    }

    @Operation(summary = "JPQL 2 : Chiffre d'affaires (somme des montants de contrats) par agence")
    @ApiResponse(responseCode = "200", description = "Chiffre d'affaires par agence récupéré avec succès")
    @GetMapping("/jpql/chiffre-affaires-agences")
    public List<ChiffreAffairesAgenceDTO> getChiffreAffairesParAgence() {
        return rechercheService.getChiffreAffairesParAgence();
    }

    @Operation(summary = "JPQL 3 : Contrats arrivant à échéance sous N heures")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des contrats arrivant à échéance sous N heures"),
            @ApiResponse(responseCode = "400", description = "Nombre d'heures invalide")
    })
    @GetMapping("/jpql/contrats-echeance")
    public List<ContratDTO> getContratsArrivantAEcheanceSousNHeures(
            @Parameter(description = "Nombre d'heures avant échéance (ex: 48)") @RequestParam int nbHeures) {
        return rechercheService.getContratsArrivantAEcheanceSousNHeures(nbHeures);
    }

    @Operation(summary = "JPQL 4 : Top 5 des clients par nombre de réservations")
    @ApiResponse(responseCode = "200", description = "Top 5 des clients récupéré avec succès")
    @GetMapping("/jpql/top-5-clients")
    public List<TopClientDTO> getTop5ClientsParNombreReservations() {
        return rechercheService.getTop5ClientsParNombreReservations();
    }
}
