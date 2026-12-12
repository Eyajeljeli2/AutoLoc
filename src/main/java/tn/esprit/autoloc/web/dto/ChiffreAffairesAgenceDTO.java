package tn.esprit.autoloc.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Builder
@Schema(description = "DTO représentant le chiffre d'affaires total d'une agence")
public class ChiffreAffairesAgenceDTO {

    @Schema(description = "Identifiant de l'agence", example = "1")
    private Long idAgence;

    @Schema(description = "Nom de l'agence", example = "AutoLoc Tunis Centre")
    private String nomAgence;

    @Schema(description = "Ville de l'agence", example = "Tunis")
    private String ville;

    @Schema(description = "Chiffre d'affaires total (somme des montants des contrats)", example = "2450.00")
    private BigDecimal chiffreAffaires;

    public ChiffreAffairesAgenceDTO(Long idAgence, String nomAgence, String ville, BigDecimal chiffreAffaires) {
        this.idAgence = idAgence;
        this.nomAgence = nomAgence;
        this.ville = ville;
        this.chiffreAffaires = chiffreAffaires != null ? chiffreAffaires : BigDecimal.ZERO;
    }
}
