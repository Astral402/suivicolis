package ga.inptic.suivicolis.dto;

import ga.inptic.suivicolis.model.ModeTransport;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ColisRequest(
        @NotNull(message = "L'expéditeur est obligatoire") Long expediteurId,
        @NotNull(message = "Le destinataire est obligatoire") Long destinataireId,
        @NotNull(message = "L'agence d'origine est obligatoire") Long agenceOrigineId,
        @NotNull(message = "L'agence de destination est obligatoire") Long agenceDestinationId,
        @NotNull(message = "Le poids est obligatoire")
        @DecimalMin(value = "0.01", message = "Le poids doit être supérieur à 0 kg")
        @DecimalMax(value = "200.00", message = "Le poids ne peut pas dépasser 200 kg")
        BigDecimal poids,
        @Size(max = 255, message = "La description ne doit pas dépasser 255 caractères") String description,
        ModeTransport modeTransport) {
}
