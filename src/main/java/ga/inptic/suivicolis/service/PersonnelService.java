package ga.inptic.suivicolis.service;

import ga.inptic.suivicolis.dto.*;
import ga.inptic.suivicolis.exception.*;
import ga.inptic.suivicolis.model.*;
import ga.inptic.suivicolis.repository.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Enregistrement du personnel par l'administrateur : un compte, et pour un livreur, sa fiche rattachee. */
@Service
public class PersonnelService {

    private final UtilisateurService utilisateurService;
    private final LivreurService livreurService;
    private final LivreurRepository livreurRepository;
    private final UtilisateurRepository utilisateurRepository;

    public PersonnelService(UtilisateurService utilisateurService, LivreurService livreurService,
                            LivreurRepository livreurRepository, UtilisateurRepository utilisateurRepository) {
        this.utilisateurService = utilisateurService;
        this.livreurService = livreurService;
        this.livreurRepository = livreurRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    @Transactional
    public PersonnelReponse creer(PersonnelRequest req) {
        if (req.role() == Role.CLIENT) {
            throw new RegleMetierException("Les clients s'inscrivent eux-mêmes : seul le personnel est enregistré ici");
        }
        boolean livreur = req.role() == Role.LIVREUR;
        if (livreur && (req.telephone() == null || req.telephone().isBlank())) {
            throw new RegleMetierException("Le numéro de téléphone du livreur est obligatoire");
        }
        Utilisateur compte = utilisateurService.creer(new UtilisateurRequest(
                req.username(), req.motDePasse(), req.prenom() + " " + req.nom(), req.role()));
        Livreur fiche = null;
        if (livreur) {
            String matricule = req.matricule() == null || req.matricule().isBlank()
                    ? genererMatricule() : req.matricule().trim();
            fiche = livreurService.creer(new LivreurRequest(matricule, req.nom(), req.prenom(), req.telephone(),
                    true, req.agenceId(), compte.getId()));
        }
        return reponse(compte, fiche);
    }

    @Transactional(readOnly = true)
    public List<PersonnelReponse> lister() {
        Map<Long, Livreur> parCompte = new HashMap<>();
        for (Livreur l : livreurRepository.findAll()) {
            if (l.getUtilisateur() != null) {
                parCompte.putIfAbsent(l.getUtilisateur().getId(), l);
            }
        }
        List<PersonnelReponse> personnel = new ArrayList<>();
        for (Utilisateur u : utilisateurRepository.findAll()) {
            if (u.getRole() != Role.CLIENT) {
                personnel.add(reponse(u, parCompte.get(u.getId())));
            }
        }
        return personnel;
    }

    private String genererMatricule() {
        long n = livreurRepository.count() + 1;
        String matricule;
        do {
            matricule = String.format("LIV-%03d", n++);
        } while (livreurRepository.existsByMatricule(matricule));
        return matricule;
    }

    private PersonnelReponse reponse(Utilisateur u, Livreur l) {
        return new PersonnelReponse(u.getId(), u.getUsername(), u.getNomComplet(), u.getRole(), u.getActif(),
                l == null ? null : l.getId(), l == null ? null : l.getMatricule(), l == null ? null : l.getTelephone(),
                l == null || l.getAgence() == null ? null : l.getAgence().getVille());
    }
}
