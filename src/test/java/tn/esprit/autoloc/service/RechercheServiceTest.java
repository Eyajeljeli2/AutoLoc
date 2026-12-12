package tn.esprit.autoloc.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.repository.*;
import tn.esprit.autoloc.web.dto.*;

@SpringBootTest
@Transactional
class RechercheServiceTest {

    @Autowired
    private IContratService contratService;

    @Autowired
    private IReservationService reservationService;

    @Autowired
    private IAgenceService agenceService;

    @Autowired
    private IVehiculeService vehiculeService;

    @Autowired
    private IClientService clientService;

    @Autowired
    private IAgenceRepository agenceRepository;

    @Autowired
    private IClientRepository clientRepository;

    @Autowired
    private IVehiculeRepository vehiculeRepository;

    @Autowired
    private IReservationRepository reservationRepository;

    @Autowired
    private IContratRepository contratRepository;

    private Client saveClient(String nom, String prenom, String emailSuffix) {
        Client client = new Client();
        client.setNom(nom);
        client.setPrenom(prenom);
        client.setEmail("test." + emailSuffix + "@autoloc.tn");
        client.setNumPermis("PERMIS-" + emailSuffix);
        client.setDateInscription(LocalDate.now());
        return clientRepository.save(client);
    }

    private Agence saveAgence(String nom, String ville) {
        Agence agence = new Agence();
        agence.setNom(nom);
        agence.setVille(ville);
        agence.setAdresse("Rue de Test, " + ville);
        return agenceRepository.save(agence);
    }

    private Vehicule saveVehicule(String immat, CategorieVehicule categorie, StatutVehicule statut, Agence agence) {
        Vehicule v = new Vehicule();
        v.setImmatriculation(immat);
        v.setMarque("Peugeot");
        v.setModele("208");
        v.setCategorie(categorie);
        v.setTarifJournalier(BigDecimal.valueOf(100));
        v.setStatut(statut);
        v.setAgence(agence);
        return vehiculeRepository.save(v);
    }

    private Reservation saveReservation(Client client, Vehicule vehicule, LocalDate debut, LocalDate fin, StatutReservation statut) {
        Reservation r = new Reservation();
        r.setClient(client);
        r.setVehicule(vehicule);
        r.setDateDebut(debut);
        r.setDateFin(fin);
        r.setStatut(statut);
        return reservationRepository.save(r);
    }

    private Contrat saveContrat(Reservation res, BigDecimal montant, boolean valide) {
        Contrat c = new Contrat();
        c.setReservation(res);
        c.setDateSignature(LocalDate.now());
        c.setMontantTotal(montant);
        c.setValide(valide);
        res.setContrat(c);
        return contratRepository.save(c);
    }

    @Test
    @DisplayName("Keyword 1 : récupérer la liste des contrats d'un client par nom et prénom")
    void testFindContratsByClientNomAndPrenom() {
        Agence agence = saveAgence("Agence KW1", "Tunis");
        Vehicule vehicule = saveVehicule("KW1-001", CategorieVehicule.CITADINE, StatutVehicule.DISPONIBLE, agence);
        Client cible = saveClient("Jeljeli", "Eya", "kw1-eya");
        Client autre = saveClient("Mansouri", "Ali", "kw1-ali");

        Reservation r1 = saveReservation(cible, vehicule, LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 5), StatutReservation.CONFIRMEE);
        Reservation r2 = saveReservation(autre, vehicule, LocalDate.of(2027, 1, 10), LocalDate.of(2027, 1, 12), StatutReservation.CONFIRMEE);

        Contrat c1 = saveContrat(r1, BigDecimal.valueOf(400), true);
        saveContrat(r2, BigDecimal.valueOf(200), true);

        List<ContratDTO> result = contratService.findContratsByClientNomAndPrenom("jeljeli", "EYA");

        assertThat(result).extracting(ContratDTO::getIdContrat).containsExactly(c1.getIdContrat());
    }

    @Test
    @DisplayName("Keyword 2 : réservations d'un client pour un véhicule avec dateFin entre deux dates triées DESC")
    void testFindReservationsByClientAndVehiculeAndDateFinBetween() {
        Agence agence = saveAgence("Agence KW2", "Sousse");
        Vehicule v1 = saveVehicule("KW2-001", CategorieVehicule.BERLINE, StatutVehicule.DISPONIBLE, agence);
        Vehicule v2 = saveVehicule("KW2-002", CategorieVehicule.BERLINE, StatutVehicule.DISPONIBLE, agence);
        Client client = saveClient("Khelifi", "Sami", "kw2-sami");

        Reservation rEarly = saveReservation(client, v1, LocalDate.of(2027, 3, 1), LocalDate.of(2027, 3, 5), StatutReservation.TERMINEE);
        Reservation rLate = saveReservation(client, v1, LocalDate.of(2027, 3, 10), LocalDate.of(2027, 3, 20), StatutReservation.CONFIRMEE);
        // Hors plage
        saveReservation(client, v1, LocalDate.of(2027, 4, 1), LocalDate.of(2027, 4, 10), StatutReservation.CONFIRMEE);
        // Autre véhicule
        saveReservation(client, v2, LocalDate.of(2027, 3, 12), LocalDate.of(2027, 3, 15), StatutReservation.CONFIRMEE);

        List<ReservationDTO> result = reservationService.findReservationsByClientAndVehiculeAndDateFinBetween(
                client.getIdClient(), v1.getIdVehicule(),
                LocalDate.of(2027, 3, 1), LocalDate.of(2027, 3, 31));

        assertThat(result)
                .extracting(ReservationDTO::getIdReservation)
                .containsExactly(rLate.getIdReservation(), rEarly.getIdReservation());
    }

    @Test
    @DisplayName("Keyword 3 : agences ayant un contrat dont le montant total est supérieur au seuil")
    void testFindAgencesByContratMontantGreaterThan() {
        Agence aHigh = saveAgence("Agence High KW3", "Tunis");
        Agence aLow = saveAgence("Agence Low KW3", "Sfax");

        Vehicule vHigh = saveVehicule("KW3-001", CategorieVehicule.SUV, StatutVehicule.DISPONIBLE, aHigh);
        Vehicule vLow = saveVehicule("KW3-002", CategorieVehicule.CITADINE, StatutVehicule.DISPONIBLE, aLow);
        Client client = saveClient("Dridi", "Mouna", "kw3-mouna");

        Reservation r1 = saveReservation(client, vHigh, LocalDate.of(2027, 5, 1), LocalDate.of(2027, 5, 10), StatutReservation.CONFIRMEE);
        Reservation r2 = saveReservation(client, vHigh, LocalDate.of(2027, 5, 15), LocalDate.of(2027, 5, 25), StatutReservation.CONFIRMEE);
        Reservation r3 = saveReservation(client, vLow, LocalDate.of(2027, 5, 1), LocalDate.of(2027, 5, 2), StatutReservation.CONFIRMEE);

        saveContrat(r1, BigDecimal.valueOf(50000), true);
        saveContrat(r2, BigDecimal.valueOf(60000), true);
        saveContrat(r3, BigDecimal.valueOf(150), true);

        List<AgenceDTO> result = agenceService.findAgencesByContratMontantGreaterThan(BigDecimal.valueOf(40000));

        assertThat(result).extracting(AgenceDTO::getIdAgence).contains(aHigh.getIdAgence());
        assertThat(result).extracting(AgenceDTO::getIdAgence).doesNotContain(aLow.getIdAgence());
    }

    @Test
    @DisplayName("JPQL 1 : véhicules disponibles par ville, catégorie et période sans chevauchement")
    void testFindVehiculesDisponibles() {
        Agence aTunis = saveAgence("Agence Tunis JPQL1", "TunisTestCity");
        Agence aSfax = saveAgence("Agence Sfax JPQL1", "SfaxTestCity");

        Vehicule vDispo = saveVehicule("JP1-001", CategorieVehicule.SUV, StatutVehicule.DISPONIBLE, aTunis);
        Vehicule vChevauchant = saveVehicule("JP1-002", CategorieVehicule.SUV, StatutVehicule.LOUE, aTunis);
        Vehicule vMaintenance = saveVehicule("JP1-003", CategorieVehicule.SUV, StatutVehicule.MAINTENANCE, aTunis);
        Vehicule vAnnulee = saveVehicule("JP1-004", CategorieVehicule.SUV, StatutVehicule.DISPONIBLE, aTunis);
        saveVehicule("JP1-005", CategorieVehicule.BERLINE, StatutVehicule.DISPONIBLE, aTunis);
        saveVehicule("JP1-006", CategorieVehicule.SUV, StatutVehicule.DISPONIBLE, aSfax);

        Client client = saveClient("Test", "Dispo", "jpql1");

        // Chevauche la période [2027-07-10, 2027-07-15]
        saveReservation(client, vChevauchant, LocalDate.of(2027, 7, 12), LocalDate.of(2027, 7, 18), StatutReservation.CONFIRMEE);
        // Réservation sur vDispo mais non chevauchante
        saveReservation(client, vDispo, LocalDate.of(2027, 7, 1), LocalDate.of(2027, 7, 5), StatutReservation.CONFIRMEE);
        // Réservation chevauchante mais ANNULEE -> véhicule reste disponible
        saveReservation(client, vAnnulee, LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 15), StatutReservation.ANNULEE);

        List<VehiculeDTO> result = vehiculeService.findVehiculesDisponibles(
                "tunistestcity", CategorieVehicule.SUV,
                LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 15));

        assertThat(result)
                .extracting(VehiculeDTO::getIdVehicule)
                .containsExactlyInAnyOrder(vDispo.getIdVehicule(), vAnnulee.getIdVehicule())
                .doesNotContain(vChevauchant.getIdVehicule(), vMaintenance.getIdVehicule());
    }

    @Test
    @DisplayName("JPQL 2 : chiffre d'affaires par agence")
    void testGetChiffreAffairesParAgence() {
        Agence a1 = saveAgence("Agence CA1", "Bizerte");
        Agence a2 = saveAgence("Agence CA2", "Nabeul");

        Vehicule v1 = saveVehicule("CA-001", CategorieVehicule.CITADINE, StatutVehicule.DISPONIBLE, a1);
        Client client = saveClient("Client", "CA", "jpql2");

        Reservation r1 = saveReservation(client, v1, LocalDate.of(2027, 8, 1), LocalDate.of(2027, 8, 3), StatutReservation.CONFIRMEE);
        Reservation r2 = saveReservation(client, v1, LocalDate.of(2027, 8, 5), LocalDate.of(2027, 8, 8), StatutReservation.CONFIRMEE);
        saveContrat(r1, BigDecimal.valueOf(300.50), true);
        saveContrat(r2, BigDecimal.valueOf(450.00), true);

        List<ChiffreAffairesAgenceDTO> caList = agenceService.getChiffreAffairesParAgence();

        ChiffreAffairesAgenceDTO dtoA1 = caList.stream()
                .filter(d -> d.getIdAgence().equals(a1.getIdAgence()))
                .findFirst()
                .orElseThrow();
        ChiffreAffairesAgenceDTO dtoA2 = caList.stream()
                .filter(d -> d.getIdAgence().equals(a2.getIdAgence()))
                .findFirst()
                .orElseThrow();

        assertThat(dtoA1.getChiffreAffaires()).isEqualByComparingTo(BigDecimal.valueOf(750.50));
        assertThat(dtoA2.getChiffreAffaires()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("JPQL 3 : contrats arrivant à échéance sous N heures")
    void testFindContratsArrivantAEcheanceSousNHeures() {
        Agence agence = saveAgence("Agence Ech", "Tunis");
        Vehicule vehicule = saveVehicule("ECH-001", CategorieVehicule.BERLINE, StatutVehicule.LOUE, agence);
        Client client = saveClient("Client", "Ech", "jpql3");

        LocalDate today = LocalDate.now();
        Reservation rSoon = saveReservation(client, vehicule, today.minusDays(2), today.plusDays(1), StatutReservation.CONFIRMEE);
        Reservation rLater = saveReservation(client, vehicule, today, today.plusDays(5), StatutReservation.CONFIRMEE);

        Contrat cSoon = saveContrat(rSoon, BigDecimal.valueOf(300), true);
        Contrat cLater = saveContrat(rLater, BigDecimal.valueOf(500), true);

        List<ContratDTO> result = contratService.findContratsArrivantAEcheanceSousNHeures(48);

        assertThat(result).extracting(ContratDTO::getIdContrat)
                .contains(cSoon.getIdContrat())
                .doesNotContain(cLater.getIdContrat());
    }

    @Test
    @DisplayName("JPQL 4 : top 5 des clients par nombre de réservations")
    void testFindTop5ClientsByReservations() {
        Agence agence = saveAgence("Agence Top5", "Tunis");
        Vehicule vehicule = saveVehicule("TOP-001", CategorieVehicule.CITADINE, StatutVehicule.DISPONIBLE, agence);

        for (int i = 1; i <= 6; i++) {
            Client c = saveClient("TopNom" + i, "TopPrenom" + i, "top" + i);
            int nbReservations = i * 10; // i=6 aura 60 réservations, i=1 aura 10 réservations
            for (int j = 0; j < nbReservations; j++) {
                saveReservation(c, vehicule, LocalDate.of(2028, 1, 1).plusDays(j),
                        LocalDate.of(2028, 1, 2).plusDays(j), StatutReservation.CONFIRMEE);
            }
        }

        List<TopClientDTO> top5 = clientService.findTop5ClientsByReservations();

        assertThat(top5).hasSize(5);
        assertThat(top5.get(0).getNombreReservations()).isGreaterThanOrEqualTo(top5.get(1).getNombreReservations());
        assertThat(top5.get(0).getNom()).isEqualTo("TopNom6");
        assertThat(top5.get(0).getNombreReservations()).isEqualTo(60L);
    }
}
