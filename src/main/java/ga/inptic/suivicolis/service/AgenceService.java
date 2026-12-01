package ga.inptic.suivicolis.service;

import ga.inptic.suivicolis.util.Geo;
import ga.inptic.suivicolis.dto.*;
import ga.inptic.suivicolis.exception.*;
import ga.inptic.suivicolis.model.*;
import ga.inptic.suivicolis.repository.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AgenceService {

    private final AgenceRepository agenceRepository;
    private final TarifRepository tarifRepository;
    private final LivreurRepository livreurRepository;
    private final ColisRepository colisRepository;
    private final JournalService journal;

    public AgenceService(AgenceRepository agenceRepository, TarifRepository tarifRepository,
                         LivreurRepository livreurRepository, ColisRepository colisRepository, JournalService journal) {
        this.agenceRepository = agenceRepository;
        this.tarifRepository = tarifRepository;
        this.livreurRepository = livreurRepository;
        this.colisRepository = colisRepository;
        this.journal = journal;
    }

    @Transactional(readOnly = true)
    public List<Agence> lister() {
        return agenceRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Agence trouver(Long id) {
        return agenceRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Agence introuvable (id = " + id + ")"));
    }

    @Transactional
    public Agence creer(Agence agence) {
        if (agenceRepository.existsByCodeIgnoreCase(agence.getCode())) {
            throw new ConflitException("Le code d'agence '" + agence.getCode() + "' existe déjà");
        }
        Geo.verifier(agence.getLatitude(), agence.getLongitude());
        if (agence.getRoutier() == null) {
            agence.setRoutier(true);
        }
        if (agence.getPortuaire() == null) {
            agence.setPortuaire(false);
        }
        if (agence.getAeroport() == null) {
            agence.setAeroport(true);
        }
        agence.setId(null);
        Agence enregistree = agenceRepository.save(agence);
        journal.enregistrer("CREATION_AGENCE", enregistree.getCode() + " - " + enregistree.getVille());
        return enregistree;
    }

    @Transactional
    public Agence modifier(Long id, Agence donnees) {
        Agence agence = trouver(id);
        if (!agence.getCode().equalsIgnoreCase(donnees.getCode())
                && agenceRepository.existsByCodeIgnoreCase(donnees.getCode())) {
            throw new ConflitException("Le code d'agence '" + donnees.getCode() + "' existe déjà");
        }
        agence.setCode(donnees.getCode());
        agence.setNom(donnees.getNom());
        agence.setVille(donnees.getVille());
        Geo.verifier(donnees.getLatitude(), donnees.getLongitude());
        if (donnees.getRoutier() != null) {
            agence.setRoutier(donnees.getRoutier());
        }
        if (donnees.getPortuaire() != null) {
            agence.setPortuaire(donnees.getPortuaire());
        }
        if (donnees.getAeroport() != null) {
            agence.setAeroport(donnees.getAeroport());
        }
        if (donnees.getLatitude() != null && donnees.getLongitude() != null) {
            agence.setLatitude(donnees.getLatitude());
            agence.setLongitude(donnees.getLongitude());
        }
        journal.enregistrer("MODIFICATION_AGENCE", "id=" + id);
        return agenceRepository.save(agence);
    }

    @Transactional
    public void supprimer(Long id) {
        Agence agence = trouver(id);
        if (tarifRepository.existsByDestinationId(id) || livreurRepository.existsByAgenceId(id)
                || colisRepository.existsByAgenceOrigineIdOrAgenceDestinationId(id, id)) {
            throw new ConflitException("Suppression impossible : l'agence est utilisée par des tarifs, des livreurs ou des colis");
        }
        agenceRepository.delete(agence);
        journal.enregistrer("SUPPRESSION_AGENCE", agence.getCode());
    }
}
