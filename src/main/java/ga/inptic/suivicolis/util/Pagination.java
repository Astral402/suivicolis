package ga.inptic.suivicolis.util;

import ga.inptic.suivicolis.exception.RegleMetierException;
import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/** Construit un Pageable sur et valide (S3 : tri et pagination). */
public final class Pagination {

    private Pagination() {
    }

    public static Pageable creer(int page, int taille, String tri, String sens, Set<String> champsAutorises, String champParDefaut) {
        if (page < 0) {
            throw new RegleMetierException("Le numéro de page doit être supérieur ou égal à 0");
        }
        int tailleValide = Math.min(Math.max(taille, 1), 100);
        String champ = (tri == null || tri.isBlank()) ? champParDefaut : tri;
        if (!champsAutorises.contains(champ)) {
            throw new RegleMetierException("Tri impossible sur '" + champ + "'. Champs autorisés : " + champsAutorises);
        }
        Sort.Direction direction = "asc".equalsIgnoreCase(sens) ? Sort.Direction.ASC : Sort.Direction.DESC;
        return PageRequest.of(page, tailleValide, Sort.by(direction, champ));
    }
}
