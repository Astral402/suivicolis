package ga.inptic.suivicolis.dto;

import ga.inptic.suivicolis.model.Role;
import jakarta.validation.constraints.*;

/** Enregistrement d'un membre du personnel par l'administrateur (agent, livreur ou administrateur). */
public record PersonnelRequest(
        @NotBlank(message = "Le nom d'utilisateur est obligatoire")
        @Size(min = 3, max = 30, message = "Le nom d'utilisateur doit contenir de 3 à 30 caractères")
        @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "Caractères autorisés : lettres, chiffres, point, tiret et underscore")
        String username,
        @NotBlank(message = "Le mot de passe est obligatoire")
        @Size(min = 8, max = 60, message = "Le mot de passe doit contenir de 8 à 60 caractères")
        String motDePasse,
        @NotBlank(message = "Le nom est obligatoire") @Size(max = 60, message = "Le nom ne doit pas dépasser 60 caractères") String nom,
        @NotBlank(message = "Le prénom est obligatoire") @Size(max = 60, message = "Le prénom ne doit pas dépasser 60 caractères") String prenom,
        @NotNull(message = "Le rôle est obligatoire (ADMIN, AGENT ou LIVREUR)") Role role,
        @Pattern(regexp = "^[+0-9 ]{8,20}$", message = "Numéro de téléphone invalide (8 à 20 chiffres)") String telephone,
        @Size(max = 20, message = "Le matricule ne doit pas dépasser 20 caractères") String matricule,
        Long agenceId) {
}
