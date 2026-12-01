package ga.inptic.suivicolis.controller;

import ga.inptic.suivicolis.dto.*;
import ga.inptic.suivicolis.model.*;
import ga.inptic.suivicolis.service.*;
import ga.inptic.suivicolis.util.Pagination;
import jakarta.validation.Valid;
import java.util.Set;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/** Traitement des demandes d'envoi par les agents. */
@RestController
@RequestMapping("/api/demandes")
@PreAuthorize("hasAnyRole('ADMIN','AGENT')")
public class DemandeController {

    private static final Set<String> TRIS = Set.of("id", "dateCreation", "statut");

    private final DemandeService demandeService;

    public DemandeController(DemandeService demandeService) {
        this.demandeService = demandeService;
    }

    @GetMapping
    public PageReponse<DemandeEnvoi> lister(@RequestParam(required = false) StatutDemande statut,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "20") int taille,
                                            @RequestParam(required = false) String tri,
                                            @RequestParam(defaultValue = "desc") String sens) {
        Pageable pageable = Pagination.creer(page, taille, tri, sens, TRIS, "dateCreation");
        return PageReponse.de(demandeService.lister(statut, pageable));
    }

    @GetMapping("/{id}")
    public DemandeEnvoi trouver(@PathVariable Long id) {
        return demandeService.trouver(id);
    }

    @PostMapping("/{id}/accepter")
    public DemandeEnvoi accepter(@PathVariable Long id,
                                 @Valid @RequestBody(required = false) AcceptationDemandeRequest req,
                                 Authentication auth) {
        return demandeService.accepter(id, req == null ? null : req.poidsReel(), auth.getName());
    }

    @PostMapping("/{id}/refuser")
    public DemandeEnvoi refuser(@PathVariable Long id, @Valid @RequestBody RefusDemandeRequest req,
                                Authentication auth) {
        return demandeService.refuser(id, req.motif(), auth.getName());
    }
}
