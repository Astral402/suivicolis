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
public class LivreurService {

    private final LivreurRepository livreurRepository;
    private final AgenceRepository agenceRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ColisRepository colisRepository;
    private final JournalService journal;

    public LivreurService(LivreurRepository livreurRepository, AgenceRepository agenceRepository,
                          UtilisateurRepository utilisateurRepository, ColisRepository colisRepository,
                          JournalService journal) {
        this.livreurRepository = livreurRepository;
        this.agenceRepository = agenceRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.colisRepository = colisRepository;
        this.journal = journal;
    }

    @Transactional(readOnly = true)
    public List<Livreur> lister() {
        return livreurRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Livreur trouver(Long id) {
        return livreurRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Livreur introuvable (id = " + id + ")"));
    }

    @Transactional
    public Livreur creer(LivreurRequest req) {
        if (livreurRepository.existsByMatricule(req.matricule())) {
            throw new ConflitException("Le matricule '" + req.matricule() + "' existe déjà");
        }
        Livreur livreur = new Livreur();
        appliquer(livreur, req);
        Livreur enregistre = livreurRepository.save(livreur);
        journal.enregistrer("CREATION_LIVREUR", enregistre.getMatricule());
        return enregistre;
    }

    @Transactional
    public Livreur modifier(Long id, LivreurRequest req) {
        Livreur livreur = trouver(id);
        if (!livreur.getMatricule().equals(req.matricule()) && livreurRepository.existsByMatricule(req.matricule())) {
            throw new ConflitException("Le matricule '" + req.matricule() + "' existe déjà");
        }
        appliquer(livreur, req);
        journal.enregistrer("MODIFICATION_LIVREUR", "id=" + id);
        return livreurRepository.save(livreur);
    }

    @Transactional
    public void supprimer(Long id) {
        Livreur livreur = trouver(id);
        if (colisRepository.existsByLivreurId(id)) {
            throw new ConflitException("Suppression impossible : ce livreur est affecté à des colis");
        }
        livreurRepository.delete(livreur);
        journal.enregistrer("SUPPRESSION_LIVREUR", livreur.getMatricule());
    }

    /** Le livreur connecte transmet sa position (GPS reel ou simulation). */
    @Transactional
    public Livreur mettreAJourPosition(Utilisateur acteur, PositionRequest req) {
        Geo.verifier(req.latitude(), req.longitude());
        Livreur livreur = livreurRepository.findByUtilisateurId(acteur.getId())
                .orElseThrow(() -> new RessourceIntrouvableException("Aucun profil livreur n'est associé à ce compte"));
        livreur.setLatitude(req.latitude());
        livreur.setLongitude(req.longitude());
        livreur.setPositionMiseAJour(LocalDateTime.now());
        return livreurRepository.save(livreur);
    }

    private void appliquer(Livreur livreur, LivreurRequest req) {
        livreur.setMatricule(req.matricule());
        livreur.setNom(req.nom());
        livreur.setPrenom(req.prenom());
        livreur.setTelephone(req.telephone());
        livreur.setDisponible(req.disponible() == null || req.disponible());
        if (req.agenceId() != null) {
            livreur.setAgence(agenceRepository.findById(req.agenceId())
                    .orElseThrow(() -> new RessourceIntrouvableException("Agence introuvable (id = " + req.agenceId() + ")")));
        } else {
            livreur.setAgence(null);
        }
        if (req.utilisateurId() != null) {
            Utilisateur u = utilisateurRepository.findById(req.utilisateurId())
                    .orElseThrow(() -> new RessourceIntrouvableException("Utilisateur introuvable (id = " + req.utilisateurId() + ")"));
            if (u.getRole() != Role.LIVREUR) {
                throw new RegleMetierException("Le compte lié doit avoir le rôle LIVREUR");
            }
            boolean dejaLie = livreurRepository.findByUtilisateurId(u.getId())
                    .filter(autre -> !autre.getId().equals(livreur.getId())).isPresent();
            if (dejaLie) {
                throw new ConflitException("Ce compte est déjà lié à un autre livreur");
            }
            livreur.setUtilisateur(u);
        } else {
            livreur.setUtilisateur(null);
        }
    }
}
