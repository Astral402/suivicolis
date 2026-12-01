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
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;
    private final JournalService journal;

    public UtilisateurService(UtilisateurRepository utilisateurRepository,
                              org.springframework.security.crypto.password.PasswordEncoder passwordEncoder,
                              JournalService journal) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.journal = journal;
    }

    @Transactional(readOnly = true)
    public List<UtilisateurReponse> lister() {
        return utilisateurRepository.findAll().stream().map(UtilisateurReponse::de).toList();
    }

    @Transactional(readOnly = true)
    public Utilisateur trouverParUsername(String username) {
        return utilisateurRepository.findByUsername(username)
                .orElseThrow(() -> new RessourceIntrouvableException("Utilisateur introuvable : " + username));
    }

    @Transactional
    public Utilisateur creer(UtilisateurRequest req) {
        if (utilisateurRepository.existsByUsername(req.username())) {
            throw new ConflitException("Le nom d'utilisateur '" + req.username() + "' est déjà pris");
        }
        Utilisateur u = new Utilisateur();
        u.setUsername(req.username());
        u.setPassword(passwordEncoder.encode(req.motDePasse()));
        u.setNomComplet(req.nomComplet());
        u.setRole(req.role());
        u.setActif(true);
        Utilisateur enregistre = utilisateurRepository.save(u);
        journal.enregistrer("CREATION_UTILISATEUR", enregistre.getUsername() + " (" + enregistre.getRole() + ")");
        return enregistre;
    }

    /** Reinitialisation du mot de passe d'un membre du personnel par l'administrateur. */
    @Transactional
    public Utilisateur reinitialiserMotDePasse(Long id, String nouveauMotDePasse) {
        Utilisateur u = utilisateurRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Utilisateur introuvable (id = " + id + ")"));
        u.setPassword(passwordEncoder.encode(nouveauMotDePasse));
        journal.enregistrer("REINITIALISATION_MOT_DE_PASSE", u.getUsername());
        return utilisateurRepository.save(u);
    }

    @Transactional
    public Utilisateur changerActivation(Long id, boolean actif, String usernameActeur) {
        Utilisateur u = utilisateurRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Utilisateur introuvable (id = " + id + ")"));
        if (!actif && u.getUsername().equals(usernameActeur)) {
            throw new RegleMetierException("Vous ne pouvez pas désactiver votre propre compte");
        }
        u.setActif(actif);
        journal.enregistrer(actif ? "ACTIVATION_UTILISATEUR" : "DESACTIVATION_UTILISATEUR", u.getUsername());
        return utilisateurRepository.save(u);
    }
}
