package ga.inptic.suivicolis.dto;

import ga.inptic.suivicolis.model.Role;

public record PersonnelReponse(
        Long id,
        String username,
        String nomComplet,
        Role role,
        Boolean actif,
        Long livreurId,
        String matricule,
        String telephone,
        String agence) {
}
