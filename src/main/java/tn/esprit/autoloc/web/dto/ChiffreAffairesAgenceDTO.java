package tn.esprit.autoloc.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChiffreAffairesAgenceDTO {
    private Long idAgence;
    private String nomAgence;
    private String ville;
    private BigDecimal chiffreAffaires;
}
