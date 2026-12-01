package ga.inptic.suivicolis.dto;

import jakarta.validation.constraints.NotNull;

public record PositionRequest(
        @NotNull(message = "La latitude est obligatoire") Double latitude,
        @NotNull(message = "La longitude est obligatoire") Double longitude) {
}
