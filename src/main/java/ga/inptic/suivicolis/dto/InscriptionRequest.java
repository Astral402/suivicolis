package ga.inptic.suivicolis.dto;

import jakarta.validation.constraints.*;

public record InscriptionRequest(
        @NotBlank(message = "Le nom d'utilisateur est obligatoire")
        @Size(min = 3, max = 30, message = "Le nom d'utilisateur doit contenir de 3 à 30 caractères")
        @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "Caractères autorisés : lettres, chiffres, point, tiret et underscore")
        String username,
        @NotBlank(message = "Le mot de passe est obligatoire")
        @Size(min = 8, max = 60, message = "Le mot de passe doit contenir de 8 à 60 caractères")
        String motDePasse,
        @NotBlank(message = "Le nom est obligatoire") @Size(max = 60, message = "Le nom ne doit pas dépasser 60 caractères") String nom,
        @NotBlank(message = "Le prénom est obligatoire") @Size(max = 60, message = "Le prénom ne doit pas dépasser 60 caractères") String prenom,
        @NotBlank(message = "Le numéro de téléphone est obligatoire") @Pattern(regexp = "^[+0-9 ]{8,20}$", message = "Numéro de téléphone invalide (8 à 20 chiffres)") String telephone,
        @Email(message = "Le format de l'adresse e-mail est invalide") @Size(max = 120, message = "L'e-mail ne doit pas dépasser 120 caractères") String email,
        @NotBlank(message = "L'adresse est obligatoire") @Size(max = 200, message = "L'adresse ne doit pas dépasser 200 caractères") String adresse,
        @Size(max = 100, message = "Le quartier ne doit pas dépasser 100 caractères") String quartier,
        @NotNull(message = "Choisissez votre position sur la carte") Double latitude,
        @NotNull(message = "Choisissez votre position sur la carte") Double longitude) {
}
