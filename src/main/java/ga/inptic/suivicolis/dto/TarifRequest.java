package ga.inptic.suivicolis.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record TarifRequest(
        @NotNull(message = "L'agence de destination est obligatoire") Long destinationId,
        @NotNull(message = "Le poids minimum est obligatoire") @DecimalMin(value = "0.00", message = "Le poids minimum ne peut pas être négatif") BigDecimal poidsMin,
        @NotNull(message = "Le poids maximum est obligatoire") @DecimalMin(value = "0.01", message = "Le poids maximum doit être supérieur à 0") BigDecimal poidsMax,
        @NotNull(message = "Le montant est obligatoire") @DecimalMin(value = "0.01", message = "Le montant doit être supérieur à 0") BigDecimal montant) {
}
