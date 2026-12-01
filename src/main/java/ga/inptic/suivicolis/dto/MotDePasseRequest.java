package ga.inptic.suivicolis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MotDePasseRequest(
        @NotBlank(message = "Le nouveau mot de passe est obligatoire")
        @Size(min = 8, max = 60, message = "Le mot de passe doit contenir de 8 à 60 caractères") String motDePasse) {
}
