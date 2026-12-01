package ga.inptic.suivicolis.dto;

import jakarta.validation.constraints.*;
import ga.inptic.suivicolis.model.ModeTransport;
import java.math.BigDecimal;

public record DemandeRequest(
        @NotNull(message = "L'agence de dépôt est obligatoire") Long agenceOrigineId,
        @NotNull(message = "L'agence de destination est obligatoire") Long agenceDestinationId,
        @NotBlank(message = "Le nom du destinataire est obligatoire") @Size(max = 60, message = "Le nom ne doit pas dépasser 60 caractères") String destinataireNom,
        @NotBlank(message = "Le prénom du destinataire est obligatoire") @Size(max = 60, message = "Le prénom ne doit pas dépasser 60 caractères") String destinatairePrenom,
        @NotBlank(message = "Le téléphone du destinataire est obligatoire") @Pattern(regexp = "^[+0-9 ]{8,20}$", message = "Numéro de téléphone invalide (8 à 20 chiffres)") String destinataireTelephone,
        @NotBlank(message = "L'adresse de livraison est obligatoire") @Size(max = 200, message = "L'adresse ne doit pas dépasser 200 caractères") String destinataireAdresse,
        @NotNull(message = "Choisissez le lieu de livraison sur la carte") Double destinataireLatitude,
        @NotNull(message = "Choisissez le lieu de livraison sur la carte") Double destinataireLongitude,
        @NotNull(message = "Le poids estimé est obligatoire")
        @DecimalMin(value = "0.01", message = "Le poids doit être supérieur à 0 kg")
        @DecimalMax(value = "200.00", message = "Le poids ne peut pas dépasser 200 kg") BigDecimal poidsEstime,
        @Size(max = 255, message = "La description ne doit pas dépasser 255 caractères") String description,
        ModeTransport modeTransport) {
}
