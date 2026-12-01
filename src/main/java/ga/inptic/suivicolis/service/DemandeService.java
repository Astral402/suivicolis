package ga.inptic.suivicolis.service;

import ga.inptic.suivicolis.util.Transport;
import ga.inptic.suivicolis.dto.*;
import ga.inptic.suivicolis.exception.*;
import ga.inptic.suivicolis.model.*;
import ga.inptic.suivicolis.repository.*;
import ga.inptic.suivicolis.util.Geo;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Demandes d'envoi deposees par les clients, validees (ou refusees) par un agent. */
@Service
public class DemandeService {

    private final DemandeEnvoiRepository demandeRepository;
    private final ClientRepository clientRepository;
    private final AgenceRepository agenceRepository;
    private final ColisService colisService;
    private final TarifService tarifService;
    private final JournalService journal;

    public DemandeService(DemandeEnvoiRepository demandeRepository, ClientRepository clientRepository,
                          AgenceRepository agenceRepository, ColisService colisService,
                          TarifService tarifService, JournalService journal) {
        this.demandeRepository = demandeRepository;
        this.clientRepository = clientRepository;
        this.agenceRepository = agenceRepository;
        this.colisService = colisService;
        this.tarifService = tarifService;
        this.journal = journal;
    }

    @Transactional
    public DemandeEnvoi creer(Client client, DemandeRequest req) {
        Agence origine = agenceRepository.findById(req.agenceOrigineId())
                .orElseThrow(() -> new RessourceIntrouvableException("Agence de dépôt introuvable (id = " + req.agenceOrigineId() + ")"));
        Agence destination = agenceRepository.findById(req.agenceDestinationId())
                .orElseThrow(() -> new RessourceIntrouvableException("Agence de destination introuvable (id = " + req.agenceDestinationId() + ")"));
        Geo.verifier(req.destinataireLatitude(), req.destinataireLongitude());
        ModeTransport mode = Transport.resoudre(origine, destination, req.modeTransport());

        DemandeEnvoi d = new DemandeEnvoi();
        d.setClient(client);
        d.setAgenceOrigine(origine);
        d.setAgenceDestination(destination);
        d.setDestinataireNom(req.destinataireNom());
        d.setDestinatairePrenom(req.destinatairePrenom());
        d.setDestinataireTelephone(req.destinataireTelephone());
        d.setDestinataireAdresse(req.destinataireAdresse());
        d.setDestinataireLatitude(req.destinataireLatitude());
        d.setDestinataireLongitude(req.destinataireLongitude());
        d.setPoidsEstime(req.poidsEstime());
        d.setDescription(req.description());
        d.setModeTransport(mode);
        d.setMontantEstime(Transport.appliquerCoefficient(tarifService.calculerMontant(destination.getId(), req.poidsEstime()), mode));
        d.setStatut(StatutDemande.EN_ATTENTE);
        d.setDateCreation(LocalDateTime.now());
        DemandeEnvoi enregistree = demandeRepository.save(d);
        journal.enregistrer("DEMANDE_ENVOI", "client=" + client.getId() + " vers " + destination.getVille());
        return enregistree;
    }

    @Transactional(readOnly = true)
    public List<DemandeEnvoi> mesDemandes(Client client) {
        return demandeRepository.findByClientIdOrderByDateCreationDesc(client.getId());
    }

    @Transactional(readOnly = true)
    public Page<DemandeEnvoi> lister(StatutDemande statut, Pageable pageable) {
        return statut == null ? demandeRepository.findAll(pageable) : demandeRepository.findByStatut(statut, pageable);
    }

    @Transactional(readOnly = true)
    public DemandeEnvoi trouver(Long id) {
        return demandeRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Demande introuvable (id = " + id + ")"));
    }

    /** L'agent accepte : le colis est enregistre (numero de suivi, tarif) et lie a la demande. */
    @Transactional
    public DemandeEnvoi accepter(Long id, BigDecimal poidsReel, String auteur) {
        DemandeEnvoi d = trouver(id);
        verifierEnAttente(d);
        Client destinataire = trouverOuCreerDestinataire(d);
        BigDecimal poids = poidsReel != null ? poidsReel : d.getPoidsEstime();
        Colis colis = colisService.enregistrer(new ColisRequest(d.getClient().getId(), destinataire.getId(),
                d.getAgenceOrigine().getId(), d.getAgenceDestination().getId(), poids, d.getDescription(), d.getModeTransport()), auteur);
        d.setColis(colis);
        d.setStatut(StatutDemande.ACCEPTEE);
        d.setDateTraitement(LocalDateTime.now());
        d.setTraitePar(auteur);
        journal.enregistrer("ACCEPTATION_DEMANDE", "demande=" + id + " colis=" + colis.getNumeroSuivi());
        return demandeRepository.save(d);
    }

    @Transactional
    public DemandeEnvoi refuser(Long id, String motif, String auteur) {
        DemandeEnvoi d = trouver(id);
        verifierEnAttente(d);
        if (motif == null || motif.isBlank()) {
            throw new RegleMetierException("Le motif du refus est obligatoire");
        }
        d.setStatut(StatutDemande.REFUSEE);
        d.setMotifRefus(motif);
        d.setDateTraitement(LocalDateTime.now());
        d.setTraitePar(auteur);
        journal.enregistrer("REFUS_DEMANDE", "demande=" + id);
        return demandeRepository.save(d);
    }

    private void verifierEnAttente(DemandeEnvoi d) {
        if (d.getStatut() != StatutDemande.EN_ATTENTE) {
            throw new ConflitException("Cette demande a déjà été traitée (" + d.getStatut() + ")");
        }
    }

    private Client trouverOuCreerDestinataire(DemandeEnvoi d) {
        Optional<Client> existant = clientRepository.findFirstByTelephone(d.getDestinataireTelephone());
        if (existant.isPresent()) {
            Client c = existant.get();
            if (c.getLatitude() == null || c.getLongitude() == null) {
                c.setLatitude(d.getDestinataireLatitude());
                c.setLongitude(d.getDestinataireLongitude());
                if (c.getAdresse() == null || c.getAdresse().isBlank()) {
                    c.setAdresse(d.getDestinataireAdresse());
                }
                return clientRepository.save(c);
            }
            return c;
        }
        Client c = new Client();
        c.setNom(d.getDestinataireNom());
        c.setPrenom(d.getDestinatairePrenom());
        c.setTelephone(d.getDestinataireTelephone());
        c.setAdresse(d.getDestinataireAdresse());
        c.setLatitude(d.getDestinataireLatitude());
        c.setLongitude(d.getDestinataireLongitude());
        return clientRepository.save(c);
    }
}
