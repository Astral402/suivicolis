package ga.inptic.suivicolis.dto;

import ga.inptic.suivicolis.model.ModeTransport;
import ga.inptic.suivicolis.model.StatutColis;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LigneSupervision(
        String numeroSuivi,
        StatutColis statut,
        String expediteur,
        String destinataire,
        String trajet,
        ModeTransport modeTransport,
        String livreur,
        BigDecimal montant,
        LocalDateTime dateEnregistrement,
        Integer retardMinutes,
        String incident) {
}
