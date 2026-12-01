package ga.inptic.suivicolis.dto;

import java.time.LocalDateTime;

public record PointCarte(String libelle, Double latitude, Double longitude, LocalDateTime misAJour) {
}
