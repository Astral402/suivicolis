package ga.inptic.suivicolis.service;

import ga.inptic.suivicolis.dto.*;
import ga.inptic.suivicolis.exception.*;
import ga.inptic.suivicolis.model.*;
import ga.inptic.suivicolis.repository.*;
import ga.inptic.suivicolis.util.Geo;
import ga.inptic.suivicolis.util.Transport;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Vue d'ensemble pour l'administrateur : qui envoie quoi, a qui, et quel livreur livre quoi. */
@Service
public class SupervisionService {

    private final ColisRepository colisRepository;
    private final LivreurRepository livreurRepository;

    public SupervisionService(ColisRepository colisRepository, LivreurRepository livreurRepository) {
        this.colisRepository = colisRepository;
        this.livreurRepository = livreurRepository;
    }

    @Transactional(readOnly = true)
    public SupervisionReponse vue() {
        List<Colis> colis = colisRepository
                .findAll(PageRequest.of(0, 300, Sort.by(Sort.Direction.DESC, "dateEnregistrement"))).getContent();

        List<LigneSupervision> lignes = colis.stream().map(c -> new LigneSupervision(
                c.getNumeroSuivi(), c.getStatut(),
                nom(c.getExpediteur()), nom(c.getDestinataire()),
                c.getAgenceOrigine().getVille() + " → " + c.getAgenceDestination().getVille(),
                c.getModeTransport(),
                c.getLivreur() == null ? null : c.getLivreur().getMatricule() + " " + c.getLivreur().getNom(),
                c.getMontant(), c.getDateEnregistrement(),
                c.getRetardMinutes() == null ? 0 : c.getRetardMinutes(), c.getIncident())).toList();

        List<LivreurActivite> activites = livreurRepository.findAll().stream().map(l -> {
            List<String> enCours = colis.stream()
                    .filter(c -> c.getLivreur() != null && c.getLivreur().getId().equals(l.getId())
                            && c.getStatut() != StatutColis.LIVRE)
                    .map(Colis::getNumeroSuivi).toList();
            long livres = colis.stream()
                    .filter(c -> c.getLivreur() != null && c.getLivreur().getId().equals(l.getId())
                            && c.getStatut() == StatutColis.LIVRE)
                    .count();
            return new LivreurActivite(l.getId(), l.getMatricule(), l.getPrenom() + " " + l.getNom(),
                    l.getAgence() == null ? null : l.getAgence().getVille(), l.getLatitude(), l.getLongitude(),
                    l.getPositionMiseAJour(), enCours, livres);
        }).toList();

        return new SupervisionReponse(lignes, activites);
    }

    private String nom(Client c) {
        return c.getPrenom() + " " + c.getNom() + " (" + c.getTelephone() + ")";
    }
}
