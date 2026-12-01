package ga.inptic.suivicolis.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record AcceptationDemandeRequest(
        @DecimalMin(value = "0.01", message = "Le poids doit être supérieur à 0 kg")
        @DecimalMax(value = "200.00", message = "Le poids ne peut pas dépasser 200 kg") BigDecimal poidsReel) {
}
