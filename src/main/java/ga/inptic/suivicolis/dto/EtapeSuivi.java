package ga.inptic.suivicolis.dto;

import ga.inptic.suivicolis.model.StatutColis;
import java.time.LocalDateTime;

public record EtapeSuivi(StatutColis statut, String statutLibelle, LocalDateTime dateHeure, String lieu, String commentaire) {
}
