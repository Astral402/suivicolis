package ga.inptic.suivicolis.dto;

import ga.inptic.suivicolis.model.StatutReclamation;
import jakarta.validation.constraints.*;

public record TraitementReclamationRequest(
        @NotNull(message = "Le statut est obligatoire (EN_COURS, RESOLUE ou REJETEE)") StatutReclamation statut,
        @Size(max = 1000, message = "La réponse ne doit pas dépasser 1000 caractères") String reponse) {
}
