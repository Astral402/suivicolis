package ga.inptic.suivicolis.service;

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

/** Espace client : inscription, profil (avec position sur la carte) et consultation de ses colis. */
@Service
public class ClientCompteService {

    private final UtilisateurRepository utilisateurRepository;
    private final ClientRepository clientRepository;
    private final ColisRepository colisRepository;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;
    private final JournalService journal;

    public ClientCompteService(UtilisateurRepository utilisateurRepository, ClientRepository clientRepository,
                               ColisRepository colisRepository,
                               org.springframework.security.crypto.password.PasswordEncoder passwordEncoder,
                               JournalService journal) {
        this.utilisateurRepository = utilisateurRepository;
        this.clientRepository = clientRepository;
        this.colisRepository = colisRepository;
        this.passwordEncoder = passwordEncoder;
        this.journal = journal;
    }

    /**
     * Cree le compte et la fiche client. Si un agent avait deja enregistre une fiche avec le meme telephone
     * (par exemple comme destinataire), elle est rattachee au compte : le client retrouve ses colis.
     */
    @Transactional
    public Utilisateur inscrire(InscriptionRequest req) {
        if (utilisateurRepository.existsByUsername(req.username())) {
            throw new ConflitException("Le nom d'utilisateur '" + req.username() + "' est déjà pris");
        }
        if (clientRepository.existsByTelephoneAndUtilisateurIsNotNull(req.telephone())) {
            throw new ConflitException("Un compte existe déjà pour ce numéro de téléphone");
        }
        Geo.verifier(req.latitude(), req.longitude());

        Utilisateur u = new Utilisateur();
        u.setUsername(req.username());
        u.setPassword(passwordEncoder.encode(req.motDePasse()));
        u.setNomComplet(req.prenom() + " " + req.nom());
        u.setRole(Role.CLIENT);
        u.setActif(true);
        u = utilisateurRepository.save(u);

        Client client = clientRepository.findFirstByTelephoneAndUtilisateurIsNull(req.telephone()).orElseGet(Client::new);
        client.setNom(req.nom());
        client.setPrenom(req.prenom());
        client.setTelephone(req.telephone());
        client.setEmail(req.email());
        client.setAdresse(req.adresse());
        client.setQuartier(req.quartier());
        client.setLatitude(req.latitude());
        client.setLongitude(req.longitude());
        client.setUtilisateur(u);
        clientRepository.save(client);

        journal.enregistrerPar(u.getUsername(), "INSCRIPTION_CLIENT", u.getUsername());
        return u;
    }

    @Transactional(readOnly = true)
    public Client profil(Utilisateur utilisateur) {
        return clientRepository.findByUtilisateurId(utilisateur.getId())
                .orElseThrow(() -> new RessourceIntrouvableException("Aucun profil client n'est associé à ce compte"));
    }

    @Transactional
    public Client modifierProfil(Utilisateur utilisateur, ProfilClientRequest req) {
        Client client = profil(utilisateur);
        Geo.verifier(req.latitude(), req.longitude());
        client.setNom(req.nom());
        client.setPrenom(req.prenom());
        client.setTelephone(req.telephone());
        client.setEmail(req.email());
        client.setAdresse(req.adresse());
        client.setQuartier(req.quartier());
        client.setLatitude(req.latitude());
        client.setLongitude(req.longitude());
        journal.enregistrer("MODIFICATION_PROFIL_CLIENT", utilisateur.getUsername());
        return clientRepository.save(client);
    }

    /** Colis envoyes ou recus par le client, sans reveler les coordonnees de l'autre partie. */
    @Transactional(readOnly = true)
    public Page<ColisClientReponse> mesColis(Utilisateur utilisateur, Pageable pageable) {
        Client client = profil(utilisateur);
        return colisRepository.findByExpediteurIdOrDestinataireId(client.getId(), client.getId(), pageable).map(c -> {
            boolean expediteur = c.getExpediteur().getId().equals(client.getId());
            Client autre = expediteur ? c.getDestinataire() : c.getExpediteur();
            return new ColisClientReponse(c.getId(), c.getNumeroSuivi(), c.getStatut(), c.getStatut().getLibelle(),
                    c.getAgenceOrigine().getVille(), c.getAgenceDestination().getVille(), c.getPoids(), c.getMontant(),
                    expediteur, autre.getPrenom() + " " + autre.getNom(), c.getDateEnregistrement(),
                    c.getDateLivraison(), c.getRetardMinutes() == null ? 0 : c.getRetardMinutes(), c.getIncident(), c.getModeTransport());
        });
    }
}
