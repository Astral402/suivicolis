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

public interface ReclamationRepository extends JpaRepository<Reclamation, Long> {

    boolean existsByColisId(Long colisId);

    long countByStatut(StatutReclamation statut);

    Page<Reclamation> findByStatut(StatutReclamation statut, Pageable pageable);

}
