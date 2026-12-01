package ga.inptic.suivicolis.repository;

import ga.inptic.suivicolis.model.DemandeEnvoi;
import ga.inptic.suivicolis.model.StatutDemande;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DemandeEnvoiRepository extends JpaRepository<DemandeEnvoi, Long> {

    Page<DemandeEnvoi> findByStatut(StatutDemande statut, Pageable pageable);

    List<DemandeEnvoi> findByClientIdOrderByDateCreationDesc(Long clientId);
}
