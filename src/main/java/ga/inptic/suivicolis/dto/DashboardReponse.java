package ga.inptic.suivicolis.dto;

import java.math.BigDecimal;
import java.util.Map;

public record DashboardReponse(
        long totalColis,
        Map<String, Long> colisParStatut,
        double tauxLivraisonPourcent,
        BigDecimal chiffreAffairesFcfa,
        long reclamationsEnCours,
        double delaiMoyenLivraisonHeures,
        Map<String, Double> delaiMoyenParDestinationHeures,
        long totalClients,
        long totalLivreurs) {
}
