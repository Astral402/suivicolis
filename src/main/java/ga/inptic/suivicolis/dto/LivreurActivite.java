package ga.inptic.suivicolis.dto;

import java.time.LocalDateTime;
import java.util.List;

public record LivreurActivite(
        Long id,
        String matricule,
        String nom,
        String agence,
        Double latitude,
        Double longitude,
        LocalDateTime positionMiseAJour,
        List<String> colisEnCours,
        long colisLivres) {
}
