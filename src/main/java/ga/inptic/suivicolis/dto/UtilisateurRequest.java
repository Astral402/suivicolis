package ga.inptic.suivicolis.dto;

import ga.inptic.suivicolis.model.Role;
import jakarta.validation.constraints.*;

public record UtilisateurRequest(
        @NotBlank(message = "Le nom d'utilisateur est obligatoire")
        @Size(min = 3, max = 30, message = "Le nom d'utilisateur doit contenir de 3 à 30 caractères")
        @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "Caractères autorisés : lettres, chiffres, point, tiret et underscore")
        String username,
        @NotBlank(message = "Le mot de passe est obligatoire")
        @Size(min = 8, max = 60, message = "Le mot de passe doit contenir de 8 à 60 caractères")
        String motDePasse,
        @NotBlank(message = "Le nom complet est obligatoire")
        @Size(max = 100, message = "Le nom complet ne doit pas dépasser 100 caractères")
        String nomComplet,
        @NotNull(message = "Le rôle est obligatoire (ADMIN, AGENT ou LIVREUR)") Role role) {
}
