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
public class DashboardService {

    private final ColisRepository colisRepository;
    private final ReclamationRepository reclamationRepository;
    private final ClientRepository clientRepository;
    private final LivreurRepository livreurRepository;

    public DashboardService(ColisRepository colisRepository, ReclamationRepository reclamationRepository,
                            ClientRepository clientRepository, LivreurRepository livreurRepository) {
        this.colisRepository = colisRepository;
        this.reclamationRepository = reclamationRepository;
        this.clientRepository = clientRepository;
        this.livreurRepository = livreurRepository;
    }

    /** S7 : indicateurs du tableau de bord, dont les statistiques de delais (extension E2). */
    @Transactional(readOnly = true)
    public DashboardReponse synthese() {
        long total = colisRepository.count();
        java.util.Map<String, Long> parStatut = new java.util.LinkedHashMap<>();
        for (StatutColis s : StatutColis.values()) {
            parStatut.put(s.name(), colisRepository.countByStatut(s));
        }
        long livres = parStatut.get(StatutColis.LIVRE.name());
        double taux = total == 0 ? 0.0 : arrondir(livres * 100.0 / total);

        BigDecimal ca = colisRepository.totalMontant();
        if (ca == null) {
            ca = BigDecimal.ZERO;
        }
        long reclamations = reclamationRepository.countByStatut(StatutReclamation.OUVERTE)
                + reclamationRepository.countByStatut(StatutReclamation.EN_COURS);

        List<Colis> colisLivres = colisRepository.findByStatut(StatutColis.LIVRE);
        double delaiMoyen = colisLivres.stream()
                .filter(c -> c.getDateLivraison() != null)
                .mapToDouble(DashboardService::delaiHeures)
                .average().orElse(0.0);
        java.util.Map<String, Double> parDestination = new java.util.TreeMap<>(
                colisLivres.stream()
                        .filter(c -> c.getDateLivraison() != null)
                        .collect(java.util.stream.Collectors.groupingBy(
                                c -> c.getAgenceDestination().getVille(),
                                java.util.stream.Collectors.averagingDouble(DashboardService::delaiHeures))));
        parDestination.replaceAll((ville, valeur) -> arrondir(valeur));

        return new DashboardReponse(total, parStatut, taux, ca, reclamations, arrondir(delaiMoyen),
                parDestination, clientRepository.count(), livreurRepository.count());
    }

    private static double delaiHeures(Colis c) {
        return java.time.Duration.between(c.getDateEnregistrement(), c.getDateLivraison()).toMinutes() / 60.0;
    }

    private static double arrondir(double valeur) {
        return Math.round(valeur * 100.0) / 100.0;
    }
}
