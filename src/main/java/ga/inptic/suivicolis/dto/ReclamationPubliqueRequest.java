package ga.inptic.suivicolis.dto;

import jakarta.validation.constraints.*;

public record ReclamationPubliqueRequest(
        @NotBlank(message = "Le numéro de suivi est obligatoire") String numeroSuivi,
        @NotBlank(message = "Votre nom est obligatoire") @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères") String nomClient,
        @NotBlank(message = "Un moyen de contact (téléphone ou e-mail) est obligatoire") @Size(max = 100, message = "Le contact ne doit pas dépasser 100 caractères") String contact,
        @NotBlank(message = "L'objet de la réclamation est obligatoire") @Size(max = 150, message = "L'objet ne doit pas dépasser 150 caractères") String objet,
        @NotBlank(message = "Le message est obligatoire") @Size(max = 1000, message = "Le message ne doit pas dépasser 1000 caractères") String message) {
}
