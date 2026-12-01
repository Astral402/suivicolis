package ga.inptic.suivicolis.dto;

import java.util.List;

public record SupervisionReponse(List<LigneSupervision> colis, List<LivreurActivite> livreurs) {
}
