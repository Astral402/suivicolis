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

public interface TarifRepository extends JpaRepository<Tarif, Long> {

    boolean existsByDestinationId(Long destinationId);

    List<Tarif> findAllByOrderByDestinationVilleAscPoidsMinAsc();

    /** Tarif applicable : poidsMin < poids <= poidsMax pour la destination donnee (regle R3). */
    Optional<Tarif> findFirstByDestinationIdAndPoidsMinLessThanAndPoidsMaxGreaterThanEqual(
            Long destinationId, BigDecimal poids, BigDecimal poidsBis);

    @Query("""
            select count(t) > 0 from Tarif t
            where t.destination.id = :destinationId
              and t.id <> :exclureId
              and t.poidsMin < :max
              and t.poidsMax > :min
            """)
    boolean existeChevauchement(@Param("destinationId") Long destinationId,
                                @Param("min") BigDecimal min,
                                @Param("max") BigDecimal max,
                                @Param("exclureId") Long exclureId);

}
