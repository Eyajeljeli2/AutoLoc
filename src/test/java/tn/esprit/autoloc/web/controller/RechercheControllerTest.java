package tn.esprit.autoloc.web.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.service.*;
import tn.esprit.autoloc.web.dto.*;

@ExtendWith(MockitoExtension.class)
class RechercheControllerTest {

    @Mock
    private IContratService contratService;
    @Mock
    private IReservationService reservationService;
    @Mock
    private IAgenceService agenceService;
    @Mock
    private IVehiculeService vehiculeService;
    @Mock
    private IClientService clientService;

    @InjectMocks
    private RechercheController rechercheController;

    @Test
    @DisplayName("Keyword 1 endpoint délègue à IContratService")
    void testFindContratsByClientNomAndPrenom() {
        List<ContratDTO> expected = List.of(ContratDTO.builder().idContrat(1L).build());
        when(contratService.findContratsByClientNomAndPrenom("Ben Salah", "Ahmed")).thenReturn(expected);

        ResponseEntity<List<ContratDTO>> response =
                rechercheController.findContratsByClientNomAndPrenom("Ben Salah", "Ahmed");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(expected);
        verify(contratService).findContratsByClientNomAndPrenom("Ben Salah", "Ahmed");
    }

    @Test
    @DisplayName("Keyword 2 endpoint délègue à IReservationService")
    void testFindReservationsByClientAndVehiculeAndDateFinBetween() {
        LocalDate d1 = LocalDate.of(2026, 1, 1);
        LocalDate d2 = LocalDate.of(2026, 12, 31);
        List<ReservationDTO> expected = List.of(ReservationDTO.builder().idReservation(2L).build());
        when(reservationService.findReservationsByClientAndVehiculeAndDateFinBetween(1L, 3L, d1, d2))
                .thenReturn(expected);

        ResponseEntity<List<ReservationDTO>> response =
                rechercheController.findReservationsByClientAndVehiculeAndDateFinBetween(1L, 3L, d1, d2);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(expected);
        verify(reservationService).findReservationsByClientAndVehiculeAndDateFinBetween(1L, 3L, d1, d2);
    }

    @Test
    @DisplayName("Keyword 3 endpoint délègue à IAgenceService")
    void testFindAgencesByContratMontantGreaterThan() {
        BigDecimal seuil = BigDecimal.valueOf(300);
        List<AgenceDTO> expected = List.of(AgenceDTO.builder().idAgence(1L).nom("AutoLoc Tunis").build());
        when(agenceService.findAgencesByContratMontantGreaterThan(seuil)).thenReturn(expected);

        ResponseEntity<List<AgenceDTO>> response =
                rechercheController.findAgencesByContratMontantGreaterThan(seuil);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(expected);
        verify(agenceService).findAgencesByContratMontantGreaterThan(seuil);
    }

    @Test
    @DisplayName("JPQL 1 endpoint délègue à IVehiculeService")
    void testFindVehiculesDisponibles() {
        LocalDate d1 = LocalDate.of(2026, 12, 20);
        LocalDate d2 = LocalDate.of(2026, 12, 25);
        List<VehiculeDTO> expected = List.of(VehiculeDTO.builder().idVehicule(5L).build());
        when(vehiculeService.findVehiculesDisponibles("Tunis", CategorieVehicule.CITADINE, d1, d2))
                .thenReturn(expected);

        ResponseEntity<List<VehiculeDTO>> response =
                rechercheController.findVehiculesDisponibles("Tunis", CategorieVehicule.CITADINE, d1, d2);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(expected);
        verify(vehiculeService).findVehiculesDisponibles("Tunis", CategorieVehicule.CITADINE, d1, d2);
    }

    @Test
    @DisplayName("JPQL 2 endpoint délègue à IAgenceService")
    void testGetChiffreAffairesParAgence() {
        List<ChiffreAffairesAgenceDTO> expected = List.of(
                new ChiffreAffairesAgenceDTO(1L, "AutoLoc Tunis", "Tunis", BigDecimal.valueOf(1500)));
        when(agenceService.getChiffreAffairesParAgence()).thenReturn(expected);

        ResponseEntity<List<ChiffreAffairesAgenceDTO>> response =
                rechercheController.getChiffreAffairesParAgence();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(expected);
        verify(agenceService).getChiffreAffairesParAgence();
    }

    @Test
    @DisplayName("JPQL 3 endpoint délègue à IContratService")
    void testFindContratsArrivantAEcheanceSousNHeures() {
        List<ContratDTO> expected = List.of(ContratDTO.builder().idContrat(9L).build());
        when(contratService.findContratsArrivantAEcheanceSousNHeures(48)).thenReturn(expected);

        ResponseEntity<List<ContratDTO>> response =
                rechercheController.findContratsArrivantAEcheanceSousNHeures(48);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(expected);
        verify(contratService).findContratsArrivantAEcheanceSousNHeures(48);
    }

    @Test
    @DisplayName("JPQL 4 endpoint délègue à IClientService")
    void testFindTop5ClientsByReservations() {
        List<TopClientDTO> expected = List.of(
                TopClientDTO.builder().idClient(1L).nom("Ben Salah").prenom("Ahmed").nombreReservations(5L).build());
        when(clientService.findTop5ClientsByReservations()).thenReturn(expected);

        ResponseEntity<List<TopClientDTO>> response = rechercheController.findTop5ClientsByReservations();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(expected);
        verify(clientService).findTop5ClientsByReservations();
    }
}
