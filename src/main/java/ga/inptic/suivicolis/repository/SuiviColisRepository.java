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

public interface SuiviColisRepository extends JpaRepository<SuiviColis, Long> {

    List<SuiviColis> findByColisIdOrderByDateHeureAscIdAsc(Long colisId);

    void deleteByColisId(Long colisId);

}
