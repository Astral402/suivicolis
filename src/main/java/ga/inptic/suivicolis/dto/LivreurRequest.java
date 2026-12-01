package ga.inptic.suivicolis.dto;

import jakarta.validation.constraints.*;

public record LivreurRequest(
        @NotBlank(message = "Le matricule est obligatoire") @Size(max = 20, message = "Le matricule ne doit pas dépasser 20 caractères") String matricule,
        @NotBlank(message = "Le nom est obligatoire") @Size(max = 60, message = "Le nom ne doit pas dépasser 60 caractères") String nom,
        @NotBlank(message = "Le prénom est obligatoire") @Size(max = 60, message = "Le prénom ne doit pas dépasser 60 caractères") String prenom,
        @NotBlank(message = "Le numéro de téléphone est obligatoire")
        @Pattern(regexp = "^[+0-9 ]{8,20}$", message = "Numéro de téléphone invalide (8 à 20 chiffres)") String telephone,
        Boolean disponible,
        Long agenceId,
        Long utilisateurId) {
}
