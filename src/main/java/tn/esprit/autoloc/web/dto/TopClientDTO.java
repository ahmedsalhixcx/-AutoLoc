package tn.esprit.autoloc.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopClientDTO {
    private Long idClient;
    private String nom;
    private String prenom;
    private String email;
    private Long nombreReservations;
}
