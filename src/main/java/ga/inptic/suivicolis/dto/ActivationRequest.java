package ga.inptic.suivicolis.dto;

import jakarta.validation.constraints.NotNull;

public record ActivationRequest(@NotNull(message = "La valeur 'actif' est obligatoire (true ou false)") Boolean actif) {
}
