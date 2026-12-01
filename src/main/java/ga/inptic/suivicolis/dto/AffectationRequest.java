package ga.inptic.suivicolis.dto;

import jakarta.validation.constraints.NotNull;

public record AffectationRequest(@NotNull(message = "Le livreur est obligatoire") Long livreurId) {
}
