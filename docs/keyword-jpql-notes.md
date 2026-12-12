# Atelier 9 : Spring Data JPA — Requêtes Keyword & JPQL (`@Query`)

Ce document présente l'implémentation complète des **3 requêtes Keyword** et des **4 requêtes JPQL (`@Query`)** pour le projet **AutoLoc**, exposées via des endpoints REST documentés et testés.

---

## 1. Requêtes Keyword (Spring Data JPA Derived Queries)

| # | Besoin métier | Repository & Signature | Endpoint REST |
| :---: | :--- | :--- | :--- |
| **KW 1** | Contrats d'un client par nom et prénom | [`IContratRepository`](file:///c:/Users/DELL/Downloads/autoloc-api/src/main/java/tn/esprit/autoloc/repository/IContratRepository.java) : `findByReservationClientNomIgnoreCaseAndReservationClientPrenomIgnoreCase(nom, prenom)` | `GET /api/recherches/contrats/client?nom=...&prenom=...` |
| **KW 2** | Réservations d'un client pour un véhicule dont `dateFin` entre deux dates, triées par `dateFin` décroissant | [`IReservationRepository`](file:///c:/Users/DELL/Downloads/autoloc-api/src/main/java/tn/esprit/autoloc/repository/IReservationRepository.java) : `findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(idClient, idVehicule, dateDebut, dateFin)` | `GET /api/recherches/reservations/client/{idClient}/vehicule/{idVehicule}?dateDebut=...&dateFin=...` |
| **KW 3** | Agences ayant un contrat dont le montant total est supérieur au montant envoyé en paramètre | [`IAgenceRepository`](file:///c:/Users/DELL/Downloads/autoloc-api/src/main/java/tn/esprit/autoloc/repository/IAgenceRepository.java) : `findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(montant)` | `GET /api/recherches/agences/contrat-montant-superieur?montant=...` |

---

## 2. Requêtes JPQL (`@Query`)

| # | Besoin métier | Repository & Méthode | DTO retourné | Endpoint REST |
| :---: | :--- | :--- | :--- | :--- |
| **JPQL 1** | Véhicules disponibles pour une ville, une catégorie et une période données, en excluant ceux ayant une réservation chevauchante | [`IVehiculeRepository`](file:///c:/Users/DELL/Downloads/autoloc-api/src/main/java/tn/esprit/autoloc/repository/IVehiculeRepository.java) : `findVehiculesDisponibles(ville, categorie, dateDebut, dateFin)` | `List<VehiculeDTO>` | `GET /api/recherches/vehicules/disponibles?ville=...&categorie=...&dateDebut=...&dateFin=...` |
| **JPQL 2** | Chiffre d'affaires (somme des montants de contrats) par agence | [`IAgenceRepository`](file:///c:/Users/DELL/Downloads/autoloc-api/src/main/java/tn/esprit/autoloc/repository/IAgenceRepository.java) : `findChiffreAffairesParAgence()` | `List<ChiffreAffairesAgenceDTO>` | `GET /api/recherches/agences/chiffre-affaires` |
| **JPQL 3** | Contrats arrivant à échéance sous N heures | [`IContratRepository`](file:///c:/Users/DELL/Downloads/autoloc-api/src/main/java/tn/esprit/autoloc/repository/IContratRepository.java) : `findContratsArrivantAEcheance(start, end)` | `List<ContratDTO>` | `GET /api/recherches/contrats/echeance?heures=48` |
| **JPQL 4** | Top 5 des clients par nombre de réservations | [`IClientRepository`](file:///c:/Users/DELL/Downloads/autoloc-api/src/main/java/tn/esprit/autoloc/repository/IClientRepository.java) : `findTopClientsByReservations(PageRequest.of(0, 5))` | `List<TopClientDTO>` | `GET /api/recherches/clients/top5` |

---

## 3. Contrôleur & DTOs ajoutés

* **Contrôleur :** [`RechercheController`](file:///c:/Users/DELL/Downloads/autoloc-api/src/main/java/tn/esprit/autoloc/web/controller/RechercheController.java) (`/api/recherches`) — aucune logique métier, uniquement délégation vers les services et exposition REST.
* **Nouveaux DTOs :**
  - [`ChiffreAffairesAgenceDTO`](file:///c:/Users/DELL/Downloads/autoloc-api/src/main/java/tn/esprit/autoloc/web/dto/ChiffreAffairesAgenceDTO.java)
  - [`TopClientDTO`](file:///c:/Users/DELL/Downloads/autoloc-api/src/main/java/tn/esprit/autoloc/web/dto/TopClientDTO.java)

---

## 4. Tests automatisés & Captures d'écran

1. **Tests automatisés :**
   - [`RechercheServiceTest`](file:///c:/Users/DELL/Downloads/autoloc-api/src/test/java/tn/esprit/autoloc/service/RechercheServiceTest.java) : 7 tests `@SpringBootTest` vérifiant les 3 requêtes Keyword et les 4 requêtes JPQL contre la base MySQL.
   - [`RechercheControllerTest`](file:///c:/Users/DELL/Downloads/autoloc-api/src/test/java/tn/esprit/autoloc/web/controller/RechercheControllerTest.java) : 7 tests unitaires vérifiant l'exposition REST des endpoints.
2. **Swagger UI :**
   - Démarrer l'application (`$env:JAVA_HOME = "C:\Users\DELL\.jdks\openjdk-21"; .\mvnw.cmd spring-boot:run`)
   - Ouvrir `http://localhost:8082/api/swagger-ui/index.html` et dérouler la section **Recherches (Atelier 9)**.
3. **Postman :**
   - Importer `AutoLoc.postman_collection.json` et exécuter les 7 requêtes du dossier **Atelier 9 - Keyword & JPQL**.
