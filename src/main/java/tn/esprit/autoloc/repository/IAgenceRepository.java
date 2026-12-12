package tn.esprit.autoloc.repository;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    /**
     * Requête Keyword (Atelier 9) :
     * Liste des agences ayant au moins un contrat dont le montant total est supérieur au montant donné.
     */
    List<Agence> findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(BigDecimal montant);

    /**
     * Requête JPQL (Atelier 9) :
     * Calcule le chiffre d'affaires (somme des montants de contrats) par agence.
     */
    @Query("SELECT new tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO(" +
           "a.idAgence, a.nom, a.ville, SUM(c.montantTotal)) " +
           "FROM Agence a " +
           "LEFT JOIN a.vehicules v " +
           "LEFT JOIN v.reservations r " +
           "LEFT JOIN r.contrat c " +
           "GROUP BY a.idAgence, a.nom, a.ville " +
           "ORDER BY SUM(c.montantTotal) DESC")
    List<ChiffreAffairesAgenceDTO> findChiffreAffairesParAgence();
}
