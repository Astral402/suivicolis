package ga.inptic.suivicolis.repository;

import ga.inptic.suivicolis.model.Client;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRepository extends JpaRepository<Client, Long> {

    Page<Client> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrTelephoneContaining(
            String nom, String prenom, String telephone, Pageable pageable);

    Optional<Client> findByUtilisateurId(Long utilisateurId);

    Optional<Client> findFirstByTelephone(String telephone);

    Optional<Client> findFirstByTelephoneAndUtilisateurIsNull(String telephone);

    boolean existsByTelephoneAndUtilisateurIsNotNull(String telephone);
}
