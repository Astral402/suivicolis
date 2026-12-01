package ga.inptic.suivicolis.dto;

import ga.inptic.suivicolis.model.StatutReclamation;

public record ReclamationCreee(Long id, String numeroSuivi, StatutReclamation statut, String message) {
}
