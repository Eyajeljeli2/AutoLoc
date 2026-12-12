package tn.esprit.autoloc.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Vehicule;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {

    Optional<Vehicule> findByImmatriculation(String immatriculation);

    /**
     * Requête JPQL (Atelier 9) :
     * Véhicules disponibles pour une ville, une catégorie et une période données,
     * en excluant ceux en maintenance ou ayant une réservation active chevauchante.
     */
    @Query("SELECT v FROM Vehicule v " +
           "WHERE LOWER(v.agence.ville) = LOWER(:ville) " +
           "AND v.categorie = :categorie " +
           "AND v.statut <> tn.esprit.autoloc.domain.StatutVehicule.MAINTENANCE " +
           "AND NOT EXISTS (" +
           "  SELECT r FROM Reservation r " +
           "  WHERE r.vehicule = v " +
           "  AND r.statut NOT IN (tn.esprit.autoloc.domain.StatutReservation.ANNULEE, tn.esprit.autoloc.domain.StatutReservation.TERMINEE) " +
           "  AND r.dateDebut <= :dateFin " +
           "  AND r.dateFin >= :dateDebut" +
           ")")
    List<Vehicule> findVehiculesDisponibles(@Param("ville") String ville,
                                            @Param("categorie") CategorieVehicule categorie,
                                            @Param("dateDebut") LocalDate dateDebut,
                                            @Param("dateFin") LocalDate dateFin);
}
