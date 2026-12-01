package ga.inptic.suivicolis.dto;

import ga.inptic.suivicolis.model.StatutColis;
import java.time.LocalDateTime;
import java.util.List;

public record SuiviPublicReponse(
        String numeroSuivi,
        StatutColis statut,
        String statutLibelle,
        String villeOrigine,
        String villeDestination,
        LocalDateTime dateEnregistrement,
        LocalDateTime dateLivraison,
        List<EtapeSuivi> historique) {
}
