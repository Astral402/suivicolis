package ga.inptic.suivicolis.dto;

import ga.inptic.suivicolis.model.ModeTransport;
import ga.inptic.suivicolis.model.StatutColis;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ColisClientReponse(
        Long id,
        String numeroSuivi,
        StatutColis statut,
        String statutLibelle,
        String villeOrigine,
        String villeDestination,
        BigDecimal poids,
        BigDecimal montant,
        boolean expediteur,
        String autrePartie,
        LocalDateTime dateEnregistrement,
        LocalDateTime dateLivraison,
        Integer retardMinutes,
        String incident,
        ModeTransport modeTransport) {
}
