package ga.inptic.suivicolis.dto;

import jakarta.validation.constraints.*;

public record IncidentRequest(
        @NotBlank(message = "Le motif de l'imprévu est obligatoire") @Size(max = 200, message = "Le motif ne doit pas dépasser 200 caractères") String motif,
        @NotNull(message = "Le retard estimé (en minutes) est obligatoire")
        @Min(value = 0, message = "Le retard ne peut pas être négatif")
        @Max(value = 480, message = "Le retard ne peut pas dépasser 480 minutes") Integer retardMinutes) {
}
