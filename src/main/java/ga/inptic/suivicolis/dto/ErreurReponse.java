package ga.inptic.suivicolis.dto;

import java.time.LocalDateTime;
import java.util.Map;

public record ErreurReponse(int statut, String message, Map<String, String> details, LocalDateTime horodatage) {
}
