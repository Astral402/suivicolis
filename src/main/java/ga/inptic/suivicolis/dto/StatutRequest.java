package ga.inptic.suivicolis.dto;

import ga.inptic.suivicolis.model.StatutColis;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public record StatutRequest(
        @NotNull(message = "Le nouveau statut est obligatoire (EN_TRANSIT, ARRIVE ou LIVRE)") StatutColis statut,
        @Size(max = 255, message = "Le commentaire ne doit pas dépasser 255 caractères") String commentaire,
        @Size(max = 100, message = "Le nom du réceptionnaire ne doit pas dépasser 100 caractères") String nomReceptionnaire,
        @PastOrPresent(message = "L'heure de réception ne peut pas être dans le futur") LocalDateTime heureReception) {
}
