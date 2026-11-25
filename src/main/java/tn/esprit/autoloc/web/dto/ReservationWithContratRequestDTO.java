package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tn.esprit.autoloc.domain.StatutReservation;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationWithContratRequestDTO {

    @NotNull(message = "La date de début de réservation est obligatoire")
    private LocalDate dateDebut;

    @NotNull(message = "La date de fin de réservation est obligatoire")
    private LocalDate dateFin;

    private StatutReservation statut;

    @NotNull(message = "L'identifiant du véhicule est obligatoire")
    private Long idVehicule;

    @NotNull(message = "L'identifiant du client est obligatoire")
    private Long idClient;

    @NotNull(message = "La date de signature du contrat est obligatoire")
    private LocalDate dateSignature;

    @NotNull(message = "Le montant total du contrat est obligatoire")
    @PositiveOrZero(message = "Le montant total ne peut pas être négatif")
    private BigDecimal montantTotal;

    private boolean valide;
}
