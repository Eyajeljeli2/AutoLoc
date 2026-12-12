package tn.esprit.autoloc.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.web.dto.TopClientDTO;

public interface IClientRepository extends JpaRepository<Client, Long> {

    Optional<Client> findByNomAndPrenom(String nom, String prenom);

    Optional<Client> findFirstByNomIgnoreCaseAndPrenomIgnoreCase(String nom, String prenom);

    /**
     * Requête JPQL (Atelier 9) :
     * Retourne les clients classés par nombre de réservations décroissant (Top N via Pageable).
     */
    @Query("SELECT new tn.esprit.autoloc.web.dto.TopClientDTO(" +
           "c.idClient, c.nom, c.prenom, c.email, COUNT(r.idReservation)) " +
           "FROM Client c " +
           "LEFT JOIN c.reservations r " +
           "GROUP BY c.idClient, c.nom, c.prenom, c.email " +
           "ORDER BY COUNT(r.idReservation) DESC")
    List<TopClientDTO> findTopClientsByReservations(Pageable pageable);
}
