package ga.inptic.suivicolis.service;

import ga.inptic.suivicolis.util.Transport;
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
public class TarifService {

    private final TarifRepository tarifRepository;
    private final AgenceRepository agenceRepository;
    private final JournalService journal;

    public TarifService(TarifRepository tarifRepository, AgenceRepository agenceRepository, JournalService journal) {
        this.tarifRepository = tarifRepository;
        this.agenceRepository = agenceRepository;
        this.journal = journal;
    }

    @Transactional(readOnly = true)
    public List<Tarif> lister() {
        return tarifRepository.findAllByOrderByDestinationVilleAscPoidsMinAsc();
    }

    @Transactional(readOnly = true)
    public Tarif trouver(Long id) {
        return tarifRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Tarif introuvable (id = " + id + ")"));
    }

    /** Regle R3 : montant = grille poids x destination. */
    @Transactional(readOnly = true)
    public BigDecimal calculerMontant(Long destinationId, BigDecimal poids) {
        return tarifRepository
                .findFirstByDestinationIdAndPoidsMinLessThanAndPoidsMaxGreaterThanEqual(destinationId, poids, poids)
                .map(Tarif::getMontant)
                .orElseThrow(() -> new RegleMetierException(
                        "Aucun tarif défini pour cette destination et ce poids (" + poids + " kg)"));
    }

    @Transactional(readOnly = true)
    public TarifCalculReponse calculer(Long destinationId, BigDecimal poids) {
        Agence destination = agenceRepository.findById(destinationId)
                .orElseThrow(() -> new RessourceIntrouvableException("Agence introuvable (id = " + destinationId + ")"));
        return new TarifCalculReponse(destination.getVille(), poids, calculerMontant(destinationId, poids));
    }

    /** Modes de transport disponibles entre deux agences, avec prix et duree estimee pour un poids donne. */
    @Transactional(readOnly = true)
    public List<OffreTransport> offres(Long origineId, Long destinationId, BigDecimal poids) {
        Agence origine = agenceRepository.findById(origineId)
                .orElseThrow(() -> new RessourceIntrouvableException("Agence introuvable (id = " + origineId + ")"));
        Agence destination = agenceRepository.findById(destinationId)
                .orElseThrow(() -> new RessourceIntrouvableException("Agence introuvable (id = " + destinationId + ")"));
        BigDecimal base = calculerMontant(destinationId, poids);
        ModeTransport moinsCher = Transport.resoudre(origine, destination, null);
        return Transport.disponibles(origine, destination).stream()
                .map(m -> new OffreTransport(m, m.getLibelle(), Transport.appliquerCoefficient(base, m),
                        Transport.dureeEstimeeMinutes(origine, destination, m), m == moinsCher))
                .toList();
    }

    @Transactional
    public Tarif creer(TarifRequest req) {
        Tarif tarif = new Tarif();
        appliquer(tarif, req, -1L);
        Tarif enregistre = tarifRepository.save(tarif);
        journal.enregistrer("CREATION_TARIF", enregistre.getDestination().getVille() + " " + req.poidsMin() + "-" + req.poidsMax() + " kg");
        return enregistre;
    }

    @Transactional
    public Tarif modifier(Long id, TarifRequest req) {
        Tarif tarif = trouver(id);
        appliquer(tarif, req, id);
        journal.enregistrer("MODIFICATION_TARIF", "id=" + id);
        return tarifRepository.save(tarif);
    }

    @Transactional
    public void supprimer(Long id) {
        Tarif tarif = trouver(id);
        tarifRepository.delete(tarif);
        journal.enregistrer("SUPPRESSION_TARIF", "id=" + id);
    }

    private void appliquer(Tarif tarif, TarifRequest req, Long exclureId) {
        if (req.poidsMax().compareTo(req.poidsMin()) <= 0) {
            throw new RegleMetierException("Le poids maximum doit être strictement supérieur au poids minimum");
        }
        Agence destination = agenceRepository.findById(req.destinationId())
                .orElseThrow(() -> new RessourceIntrouvableException("Agence introuvable (id = " + req.destinationId() + ")"));
        if (tarifRepository.existeChevauchement(destination.getId(), req.poidsMin(), req.poidsMax(), exclureId)) {
            throw new ConflitException("Cette tranche de poids chevauche une tranche existante pour cette destination");
        }
        tarif.setDestination(destination);
        tarif.setPoidsMin(req.poidsMin());
        tarif.setPoidsMax(req.poidsMax());
        tarif.setMontant(req.montant());
    }
}
