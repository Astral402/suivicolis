package ga.inptic.suivicolis.dto;

import jakarta.validation.constraints.*;

public record RefusDemandeRequest(
        @NotBlank(message = "Le motif du refus est obligatoire") @Size(max = 255, message = "Le motif ne doit pas dépasser 255 caractères") String motif) {
}
