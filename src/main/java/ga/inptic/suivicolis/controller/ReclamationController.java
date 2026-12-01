package ga.inptic.suivicolis.controller;

import ga.inptic.suivicolis.dto.*;
import ga.inptic.suivicolis.model.*;
import ga.inptic.suivicolis.service.*;
import ga.inptic.suivicolis.util.Confirmation;
import ga.inptic.suivicolis.util.Pagination;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reclamations")
@PreAuthorize("hasAnyRole('ADMIN','AGENT')")
public class ReclamationController {

    private static final Set<String> TRIS = Set.of("id", "dateCreation", "statut", "objet");

    private final ReclamationService reclamationService;

    public ReclamationController(ReclamationService reclamationService) {
        this.reclamationService = reclamationService;
    }

    @GetMapping
    public PageReponse<Reclamation> lister(@RequestParam(required = false) StatutReclamation statut,
                                           @RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "10") int taille,
                                           @RequestParam(required = false) String tri,
                                           @RequestParam(defaultValue = "desc") String sens) {
        Pageable pageable = Pagination.creer(page, taille, tri, sens, TRIS, "dateCreation");
        return PageReponse.de(reclamationService.lister(statut, pageable));
    }

    @GetMapping("/{id}")
    public Reclamation trouver(@PathVariable Long id) {
        return reclamationService.trouver(id);
    }

    @PutMapping("/{id}/traitement")
    public Reclamation traiter(@PathVariable Long id, @Valid @RequestBody TraitementReclamationRequest req,
                               Authentication auth) {
        return reclamationService.traiter(id, req, auth.getName());
    }
}
