package tn.esprit.autoloc.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "DTO représentant un client et son nombre total de réservations")
public class TopClientDTO {

    @Schema(description = "Identifiant du client", example = "1")
    private Long idClient;

    @Schema(description = "Nom du client", example = "Ben Salah")
    private String nom;

    @Schema(description = "Prénom du client", example = "Ahmed")
    private String prenom;

    @Schema(description = "Adresse e-mail du client", example = "ahmed.bensalah@gmail.com")
    private String email;

    @Schema(description = "Nombre total de réservations effectuées", example = "5")
    private Long nombreReservations;
}
