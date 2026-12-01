package ga.inptic.suivicolis.dto;

import ga.inptic.suivicolis.model.Role;
import ga.inptic.suivicolis.model.Utilisateur;

public record UtilisateurReponse(Long id, String username, String nomComplet, Role role, Boolean actif) {

    public static UtilisateurReponse de(Utilisateur u) {
        return new UtilisateurReponse(u.getId(), u.getUsername(), u.getNomComplet(), u.getRole(), u.getActif());
    }
}
