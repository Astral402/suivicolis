package ga.inptic.suivicolis.repository;

import ga.inptic.suivicolis.model.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ColisRepository extends JpaRepository<Colis, Long> {

    Optional<Colis> findByNumeroSuivi(String numeroSuivi);

    boolean existsByNumeroSuivi(String numeroSuivi);

    boolean existsByLivreurId(Long livreurId);

    boolean existsByExpediteurIdOrDestinataireId(Long expediteurId, Long destinataireId);

    boolean existsByAgenceOrigineIdOrAgenceDestinationId(Long origineId, Long destinationId);

    long countByStatut(StatutColis statut);

    List<Colis> findByStatut(StatutColis statut);

    Page<Colis> findByLivreurId(Long livreurId, Pageable pageable);

    Page<Colis> findByExpediteurIdOrDestinataireId(Long expediteurId, Long destinataireId, Pageable pageable);

    @Query("select sum(c.montant) from Colis c")
    BigDecimal totalMontant();

    @Query("""
            select c from Colis c
            where (:statut is null or c.statut = :statut)
              and (lower(c.numeroSuivi) like lower(concat('%', :q, '%'))
                or lower(c.expediteur.nom) like lower(concat('%', :q, '%'))
                or lower(c.destinataire.nom) like lower(concat('%', :q, '%')))
            """)
    Page<Colis> rechercher(@Param("q") String q, @Param("statut") StatutColis statut, Pageable pageable);

}
