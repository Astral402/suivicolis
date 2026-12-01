package ga.inptic.suivicolis.service;

import ga.inptic.suivicolis.util.Transport;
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
public class ColisService {

    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private final ColisRepository colisRepository;
    private final SuiviColisRepository suiviRepository;
    private final ClientRepository clientRepository;
    private final AgenceRepository agenceRepository;
    private final LivreurRepository livreurRepository;
    private final ReclamationRepository reclamationRepository;
    private final TarifService tarifService;
    private final JournalService journal;
    private final java.security.SecureRandom random = new java.security.SecureRandom();

    public ColisService(ColisRepository colisRepository, SuiviColisRepository suiviRepository,
                        ClientRepository clientRepository, AgenceRepository agenceRepository,
                        LivreurRepository livreurRepository, ReclamationRepository reclamationRepository,
                        TarifService tarifService, JournalService journal) {
        this.colisRepository = colisRepository;
        this.suiviRepository = suiviRepository;
        this.clientRepository = clientRepository;
        this.agenceRepository = agenceRepository;
        this.livreurRepository = livreurRepository;
        this.reclamationRepository = reclamationRepository;
        this.tarifService = tarifService;
        this.journal = journal;
    }

    // ------------------------------------------------------------ F1 + F2 + F3 : enregistrement
    @Transactional
    public Colis enregistrer(ColisRequest req, String auteur) {
        Colis colis = new Colis();
        appliquer(colis, req);
        colis.setNumeroSuivi(genererNumeroSuivi());
        colis.setStatut(StatutColis.ENREGISTRE);
        colis.setDateEnregistrement(LocalDateTime.now());
        colis.setEnregistrePar(auteur);
        Colis enregistre = colisRepository.save(colis);
        ajouterEtape(enregistre, StatutColis.ENREGISTRE, enregistre.getAgenceOrigine(),
                "Colis enregistré à l'agence " + enregistre.getAgenceOrigine().getVille(), auteur);
        journal.enregistrer("ENREGISTREMENT_COLIS", enregistre.getNumeroSuivi());
        return enregistre;
    }

    @Transactional
    public Colis modifier(Long id, ColisRequest req) {
        Colis colis = trouver(id);
        verifierNonLivre(colis);
        if (colis.getStatut() != StatutColis.ENREGISTRE) {
            throw new RegleMetierException("Un colis ne peut être modifié que tant qu'il est au statut ENREGISTRE");
        }
        appliquer(colis, req);
        journal.enregistrer("MODIFICATION_COLIS", colis.getNumeroSuivi());
        return colisRepository.save(colis);
    }

    @Transactional
    public void supprimer(Long id) {
        Colis colis = trouver(id);
        verifierNonLivre(colis);
        if (colis.getStatut() != StatutColis.ENREGISTRE) {
            throw new RegleMetierException("Seul un colis au statut ENREGISTRE peut être supprimé");
        }
        if (reclamationRepository.existsByColisId(id)) {
            throw new ConflitException("Suppression impossible : des réclamations sont liées à ce colis");
        }
        suiviRepository.deleteByColisId(id);
        colisRepository.delete(colis);
        journal.enregistrer("SUPPRESSION_COLIS", colis.getNumeroSuivi());
    }

    // ------------------------------------------------------------ consultation
    @Transactional(readOnly = true)
    public Colis trouver(Long id) {
        return colisRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Colis introuvable (id = " + id + ")"));
    }

    @Transactional(readOnly = true)
    public Colis trouverPour(Long id, Utilisateur acteur) {
        Colis colis = trouver(id);
        verifierPropriete(colis, acteur);
        return colis;
    }

    @Transactional(readOnly = true)
    public Page<Colis> rechercher(String q, StatutColis statut, Pageable pageable) {
        String terme = q == null ? "" : q.trim();
        return colisRepository.rechercher(terme, statut, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Colis> mesColis(Utilisateur acteur, Pageable pageable) {
        Livreur livreur = livreurRepository.findByUtilisateurId(acteur.getId())
                .orElseThrow(() -> new RessourceIntrouvableException("Aucun profil livreur n'est associé à ce compte"));
        return colisRepository.findByLivreurId(livreur.getId(), pageable);
    }

    @Transactional(readOnly = true)
    public List<SuiviColis> historique(Long id, Utilisateur acteur) {
        trouverPour(id, acteur);
        return suiviRepository.findByColisIdOrderByDateHeureAscIdAsc(id);
    }

    /** F6 : historique public d'un colis a partir de son numero de suivi (aucune donnee personnelle). */
    @Transactional(readOnly = true)
    public SuiviPublicReponse suiviPublic(String numeroSuivi) {
        Colis colis = colisRepository.findByNumeroSuivi(numeroSuivi == null ? "" : numeroSuivi.trim().toUpperCase())
                .orElseThrow(() -> new RessourceIntrouvableException("Aucun colis ne correspond à ce numéro de suivi"));
        List<EtapeSuivi> etapes = suiviRepository.findByColisIdOrderByDateHeureAscIdAsc(colis.getId()).stream()
                .map(s -> new EtapeSuivi(s.getStatut(), s.getStatut().getLibelle(), s.getDateHeure(),
                        s.getAgence() != null ? s.getAgence().getVille() : null, s.getCommentaire()))
                .toList();
        return new SuiviPublicReponse(colis.getNumeroSuivi(), colis.getStatut(), colis.getStatut().getLibelle(),
                colis.getAgenceOrigine().getVille(), colis.getAgenceDestination().getVille(),
                colis.getDateEnregistrement(), colis.getDateLivraison(), etapes);
    }

    // ------------------------------------------------------------ F5 : affectation du livreur
    @Transactional
    public Colis affecterLivreur(Long colisId, Long livreurId) {
        Colis colis = trouver(colisId);
        verifierNonLivre(colis);
        Livreur livreur = livreurRepository.findById(livreurId)
                .orElseThrow(() -> new RessourceIntrouvableException("Livreur introuvable (id = " + livreurId + ")"));
        colis.setLivreur(livreur);
        journal.enregistrer("AFFECTATION_LIVREUR", colis.getNumeroSuivi() + " -> " + livreur.getMatricule());
        return colisRepository.save(colis);
    }

    // ------------------------------------------------------------ F4 : changement de statut (R1, R2)
    @Transactional
    public Colis changerStatut(Long id, StatutRequest req, Utilisateur acteur) {
        Colis colis = trouver(id);
        verifierNonLivre(colis);                      // R2 : un colis livre est verrouille
        verifierPropriete(colis, acteur);             // un livreur ne touche qu'a ses colis

        StatutColis attendu = colis.getStatut().suivant();
        if (req.statut() != attendu) {                // R1 : ordre strict, pas de retour en arriere
            throw new RegleMetierException("Transition interdite : " + colis.getStatut() + " -> " + req.statut()
                    + ". Le prochain statut autorisé est " + attendu);
        }

        String auteur = acteur != null ? acteur.getUsername() : "systeme";
        Agence lieu = colis.getAgenceOrigine();
        String commentaire = req.commentaire();

        switch (req.statut()) {
            case EN_TRANSIT -> {
                lieu = colis.getAgenceOrigine();
                if (commentaire == null || commentaire.isBlank()) {
                    commentaire = "Colis expédié depuis " + colis.getAgenceOrigine().getVille()
                            + (colis.getModeTransport() != null ? " (" + colis.getModeTransport().getLibelle() + ")" : "");
                }
            }
            case ARRIVE -> {
                lieu = colis.getAgenceDestination();
                if (commentaire == null || commentaire.isBlank()) {
                    commentaire = "Colis arrivé à l'agence de " + colis.getAgenceDestination().getVille();
                }
            }
            case LIVRE -> {
                if (colis.getLivreur() == null) {
                    throw new RegleMetierException("Impossible de livrer : aucun livreur n'est affecté à ce colis");
                }
                if (req.nomReceptionnaire() == null || req.nomReceptionnaire().isBlank()) {
                    throw new RegleMetierException("Le nom de la personne qui réceptionne le colis est obligatoire");
                }
                lieu = colis.getAgenceDestination();
                LocalDateTime maintenant = LocalDateTime.now();
                colis.setDateLivraison(maintenant);
                colis.setNomReceptionnaire(req.nomReceptionnaire().trim());
                colis.setDateReception(req.heureReception() != null ? req.heureReception() : maintenant);
                if (commentaire == null || commentaire.isBlank()) {
                    commentaire = "Colis remis à " + colis.getNomReceptionnaire();
                }
            }
            default -> throw new RegleMetierException("Statut cible invalide");
        }

        colis.setStatut(req.statut());
        Colis enregistre = colisRepository.save(colis);
        ajouterEtape(enregistre, req.statut(), lieu, commentaire, auteur);
        journal.enregistrer("CHANGEMENT_STATUT", enregistre.getNumeroSuivi() + " -> " + req.statut());
        return enregistre;
    }

    // ------------------------------------------------------------ imprevus (retard, panne, embouteillage...)
    @Transactional
    public Colis signalerIncident(Long id, IncidentRequest req, Utilisateur acteur) {
        Colis colis = trouver(id);
        verifierNonLivre(colis);
        verifierPropriete(colis, acteur);
        colis.setIncident(req.motif());
        colis.setRetardMinutes(req.retardMinutes());
        colis.setDateIncident(LocalDateTime.now());
        Colis enregistre = colisRepository.save(colis);
        String auteur = acteur != null ? acteur.getUsername() : "systeme";
        ajouterEtape(enregistre, enregistre.getStatut(), null,
                "Imprévu : " + req.motif() + " (retard estimé : " + req.retardMinutes() + " min)", auteur);
        journal.enregistrer("INCIDENT_LIVRAISON", enregistre.getNumeroSuivi() + " : " + req.motif());
        return enregistre;
    }

    // ------------------------------------------------------------ methodes privees
    private void appliquer(Colis colis, ColisRequest req) {
        Client expediteur = clientRepository.findById(req.expediteurId())
                .orElseThrow(() -> new RessourceIntrouvableException("Expéditeur introuvable (id = " + req.expediteurId() + ")"));
        Client destinataire = clientRepository.findById(req.destinataireId())
                .orElseThrow(() -> new RessourceIntrouvableException("Destinataire introuvable (id = " + req.destinataireId() + ")"));
        Agence origine = agenceRepository.findById(req.agenceOrigineId())
                .orElseThrow(() -> new RessourceIntrouvableException("Agence d'origine introuvable (id = " + req.agenceOrigineId() + ")"));
        Agence destination = agenceRepository.findById(req.agenceDestinationId())
                .orElseThrow(() -> new RessourceIntrouvableException("Agence de destination introuvable (id = " + req.agenceDestinationId() + ")"));
        colis.setExpediteur(expediteur);
        colis.setDestinataire(destinataire);
        colis.setAgenceOrigine(origine);
        colis.setAgenceDestination(destination);
        colis.setPoids(req.poids());
        colis.setDescription(req.description());
        ModeTransport mode = Transport.resoudre(origine, destination, req.modeTransport());
        colis.setModeTransport(mode);
        colis.setMontant(Transport.appliquerCoefficient(tarifService.calculerMontant(destination.getId(), req.poids()), mode));
    }

    private void verifierNonLivre(Colis colis) {
        if (colis.getStatut() == StatutColis.LIVRE) {
            throw new ConflitException("Ce colis est livré : il est verrouillé et ne peut plus être modifié");
        }
    }

    private void verifierPropriete(Colis colis, Utilisateur acteur) {
        if (acteur != null && acteur.getRole() == Role.LIVREUR) {
            boolean estLeSien = colis.getLivreur() != null
                    && colis.getLivreur().getUtilisateur() != null
                    && colis.getLivreur().getUtilisateur().getId().equals(acteur.getId());
            if (!estLeSien) {
                throw new AccessDeniedException("Ce colis n'est pas affecté à votre compte de livreur");
            }
        }
    }

    private void ajouterEtape(Colis colis, StatutColis statut, Agence agence, String commentaire, String auteur) {
        SuiviColis etape = new SuiviColis();
        etape.setColis(colis);
        etape.setStatut(statut);
        etape.setDateHeure(LocalDateTime.now());
        etape.setAgence(agence);
        etape.setCommentaire(commentaire);
        etape.setAuteur(auteur);
        suiviRepository.save(etape);
    }

    private String genererNumeroSuivi() {
        String date = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE);
        String numero;
        do {
            StringBuilder sb = new StringBuilder("GAB").append(date).append('-');
            for (int i = 0; i < 6; i++) {
                sb.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
            }
            numero = sb.toString();
        } while (colisRepository.existsByNumeroSuivi(numero));
        return numero;
    }
}
