package ga.inptic.suivicolis.dto;

import ga.inptic.suivicolis.model.Role;

public record LoginReponse(String token, String type, String username, String nomComplet, Role role, long expireDansMinutes) {
}
