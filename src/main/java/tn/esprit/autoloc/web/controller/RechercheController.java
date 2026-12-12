package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.service.*;
import tn.esprit.autoloc.web.dto.*;

@Tag(name = "Recherches (Atelier 9)", description = "Requêtes Keyword et JPQL (@Query) pour les besoins métiers")
@RestController
@RequestMapping("/recherches")
@RequiredArgsConstructor
public class RechercheController {

    private final IContratService contratService;
    private final IReservationService reservationService;
    private final IAgenceService agenceService;
    private final IVehiculeService vehiculeService;
    private final IClientService clientService;

    // =========================================================================
    // PARTIE 1 : REQUÊTES KEYWORD (Spring Data JPA Derived Queries)
    // =========================================================================

    @Operation(summary = "[Keyword 1] Contrats d'un client par nom et prénom",
               description = "Récupère la liste des contrats d'un client ayant comme paramètres son nom et son prénom")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des contrats récupérée avec succès"),
            @ApiResponse(responseCode = "400", description = "Nom ou prénom invalide")
    })
    @GetMapping("/contrats/client")
    public ResponseEntity<List<ContratDTO>> findContratsByClientNomAndPrenom(
            @Parameter(description = "Nom du client", required = true, example = "Ben Salah")
            @RequestParam String nom,
            @Parameter(description = "Prénom du client", required = true, example = "Ahmed")
            @RequestParam String prenom) {
        return ResponseEntity.ok(contratService.findContratsByClientNomAndPrenom(nom, prenom));
    }

    @Operation(summary = "[Keyword 2] Réservations d'un client pour un véhicule entre deux dates",
               description = "Liste des réservations d'un client donné pour un véhicule donné dont la date de fin est entre deux dates, ordonnée par date de fin décroissante")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des réservations récupérée avec succès"),
            @ApiResponse(responseCode = "400", description = "Paramètres ou dates invalides")
    })
    @GetMapping("/reservations/client/{idClient}/vehicule/{idVehicule}")
    public ResponseEntity<List<ReservationDTO>> findReservationsByClientAndVehiculeAndDateFinBetween(
            @Parameter(description = "Identifiant du client", required = true, example = "1")
            @PathVariable Long idClient,
            @Parameter(description = "Identifiant du véhicule", required = true, example = "1")
            @PathVariable Long idVehicule,
            @Parameter(description = "Date de début de l'intervalle (YYYY-MM-DD)", required = true, example = "2026-01-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @Parameter(description = "Date de fin de l'intervalle (YYYY-MM-DD)", required = true, example = "2026-12-31")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return ResponseEntity.ok(reservationService.findReservationsByClientAndVehiculeAndDateFinBetween(
                idClient, idVehicule, dateDebut, dateFin));
    }

    @Operation(summary = "[Keyword 3] Agences ayant un contrat au montant supérieur à un seuil",
               description = "Liste des agences qui ont au moins un contrat dont le montant total est supérieur au montant envoyé en paramètre")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des agences récupérée avec succès"),
            @ApiResponse(responseCode = "400", description = "Montant invalide")
    })
    @GetMapping("/agences/contrat-montant-superieur")
    public ResponseEntity<List<AgenceDTO>> findAgencesByContratMontantGreaterThan(
            @Parameter(description = "Montant seuil", required = true, example = "300")
            @RequestParam BigDecimal montant) {
        return ResponseEntity.ok(agenceService.findAgencesByContratMontantGreaterThan(montant));
    }

    // =========================================================================
    // PARTIE 2 : REQUÊTES JPQL (@Query)
    // =========================================================================

    @Operation(summary = "[JPQL 1] Véhicules disponibles par ville, catégorie et période",
               description = "Retourne les véhicules disponibles pour une ville, une catégorie et une période données, en excluant ceux ayant une réservation chevauchante")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des véhicules disponibles récupérée avec succès"),
            @ApiResponse(responseCode = "400", description = "Paramètres ou dates invalides")
    })
    @GetMapping("/vehicules/disponibles")
    public ResponseEntity<List<VehiculeDTO>> findVehiculesDisponibles(
            @Parameter(description = "Ville de l'agence", required = true, example = "Tunis")
            @RequestParam String ville,
            @Parameter(description = "Catégorie du véhicule", required = true, example = "CITADINE")
            @RequestParam CategorieVehicule categorie,
            @Parameter(description = "Date de début souhaitée (YYYY-MM-DD)", required = true, example = "2026-12-20")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @Parameter(description = "Date de fin souhaitée (YYYY-MM-DD)", required = true, example = "2026-12-25")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return ResponseEntity.ok(vehiculeService.findVehiculesDisponibles(ville, categorie, dateDebut, dateFin));
    }

    @Operation(summary = "[JPQL 2] Chiffre d'affaires par agence",
               description = "Retourne le chiffre d'affaires (somme des montants de contrats) pour chaque agence")
    @ApiResponse(responseCode = "200", description = "Chiffre d'affaires par agence calculé avec succès")
    @GetMapping("/agences/chiffre-affaires")
    public ResponseEntity<List<ChiffreAffairesAgenceDTO>> getChiffreAffairesParAgence() {
        return ResponseEntity.ok(agenceService.getChiffreAffairesParAgence());
    }

    @Operation(summary = "[JPQL 3] Contrats arrivant à échéance sous N heures",
               description = "Retourne la liste des contrats valides arrivant à échéance dans les N prochaines heures")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des contrats récupérée avec succès"),
            @ApiResponse(responseCode = "400", description = "Nombre d'heures invalide")
    })
    @GetMapping("/contrats/echeance")
    public ResponseEntity<List<ContratDTO>> findContratsArrivantAEcheanceSousNHeures(
            @Parameter(description = "Nombre d'heures avant échéance", required = true, example = "48")
            @RequestParam(defaultValue = "48") int heures) {
        return ResponseEntity.ok(contratService.findContratsArrivantAEcheanceSousNHeures(heures));
    }

    @Operation(summary = "[JPQL 4] Top 5 des clients par nombre de réservations",
               description = "Retourne le classement des 5 clients ayant effectué le plus grand nombre de réservations")
    @ApiResponse(responseCode = "200", description = "Top 5 des clients récupéré avec succès")
    @GetMapping("/clients/top5")
    public ResponseEntity<List<TopClientDTO>> findTop5ClientsByReservations() {
        return ResponseEntity.ok(clientService.findTop5ClientsByReservations());
    }
}
