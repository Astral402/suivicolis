package ga.inptic.suivicolis.dto;

import ga.inptic.suivicolis.model.StatutColis;

public record PositionPubliqueReponse(
        String numeroSuivi,
        StatutColis statut,
        String statutLibelle,
        PointCarte agence,
        PointCarte agenceArrivee,
        PointCarte destination,
        PointCarte cible,
        PointCarte livreur,
        Double distanceRestanteKm,
        Long etaMinutes,
        Integer retardMinutes,
        String incident,
        String message,
        String mode,
        String modeLibelle,
        String vehicule,
        String vehiculeLibelle) {
}
