package ga.inptic.suivicolis.service;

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
public class ReclamationService {

    private final ReclamationRepository reclamationRepository;
    private final ColisRepository colisRepository;
    private final JournalService journal;

    public ReclamationService(ReclamationRepository reclamationRepository, ColisRepository colisRepository,
                              JournalService journal) {
        this.reclamationRepository = reclamationRepository;
        this.colisRepository = colisRepository;
        this.journal = journal;
    }

    /** F7 : le client depose une reclamation a partir du numero de suivi (acces public). */
    @Transactional
    public ReclamationCreee deposer(ReclamationPubliqueRequest req) {
        Colis colis = colisRepository.findByNumeroSuivi(req.numeroSuivi().trim().toUpperCase())
                .orElseThrow(() -> new RessourceIntrouvableException("Aucun colis ne correspond à ce numéro de suivi"));
        Reclamation r = new Reclamation();
        r.setColis(colis);
        r.setNomClient(req.nomClient());
        r.setContact(req.contact());
        r.setObjet(req.objet());
        r.setMessage(req.message());
        r.setStatut(StatutReclamation.OUVERTE);
        r.setDateCreation(LocalDateTime.now());
        Reclamation enregistree = reclamationRepository.save(r);
        journal.enregistrer("DEPOT_RECLAMATION", colis.getNumeroSuivi() + " : " + req.objet());
        return new ReclamationCreee(enregistree.getId(), colis.getNumeroSuivi(), enregistree.getStatut(),
                "Votre réclamation a bien été enregistrée. Référence : " + enregistree.getId());
    }

    @Transactional(readOnly = true)
    public Page<Reclamation> lister(StatutReclamation statut, Pageable pageable) {
        return statut == null ? reclamationRepository.findAll(pageable)
                : reclamationRepository.findByStatut(statut, pageable);
    }

    @Transactional(readOnly = true)
    public Reclamation trouver(Long id) {
        return reclamationRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Réclamation introuvable (id = " + id + ")"));
    }

    @Transactional
    public Reclamation traiter(Long id, TraitementReclamationRequest req, String auteur) {
        Reclamation r = trouver(id);
        if (r.getStatut() == StatutReclamation.RESOLUE || r.getStatut() == StatutReclamation.REJETEE) {
            throw new ConflitException("Cette réclamation est clôturée : elle ne peut plus être modifiée");
        }
        if (req.statut() == StatutReclamation.OUVERTE) {
            throw new RegleMetierException("Une réclamation en cours de traitement ne peut pas revenir au statut OUVERTE");
        }
        boolean cloture = req.statut() == StatutReclamation.RESOLUE || req.statut() == StatutReclamation.REJETEE;
        if (cloture && (req.reponse() == null || req.reponse().isBlank())) {
            throw new RegleMetierException("Une réponse est obligatoire pour clôturer une réclamation");
        }
        r.setStatut(req.statut());
        r.setReponse(req.reponse());
        r.setTraitePar(auteur);
        r.setDateTraitement(LocalDateTime.now());
        journal.enregistrer("TRAITEMENT_RECLAMATION", "id=" + id + " -> " + req.statut());
        return reclamationRepository.save(r);
    }
}
