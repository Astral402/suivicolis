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
@RequestMapping("/api/colis")
public class ColisController {

    private static final Set<String> TRIS = Set.of("id", "numeroSuivi", "dateEnregistrement", "poids", "montant", "statut");

    private final ColisService colisService;
    private final UtilisateurService utilisateurService;

    public ColisController(ColisService colisService, UtilisateurService utilisateurService) {
        this.colisService = colisService;
        this.utilisateurService = utilisateurService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    @ResponseStatus(HttpStatus.CREATED)
    public Colis enregistrer(@Valid @RequestBody ColisRequest req, Authentication auth) {
        return colisService.enregistrer(req, auth.getName());
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public PageReponse<Colis> lister(@RequestParam(required = false) String q,
                                     @RequestParam(required = false) StatutColis statut,
                                     @RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "10") int taille,
                                     @RequestParam(required = false) String tri,
                                     @RequestParam(defaultValue = "desc") String sens) {
        Pageable pageable = Pagination.creer(page, taille, tri, sens, TRIS, "dateEnregistrement");
        return PageReponse.de(colisService.rechercher(q, statut, pageable));
    }

    @GetMapping("/mes-colis")
    @PreAuthorize("hasRole('LIVREUR')")
    public PageReponse<Colis> mesColis(Authentication auth,
                                       @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "10") int taille,
                                       @RequestParam(required = false) String tri,
                                       @RequestParam(defaultValue = "desc") String sens) {
        Pageable pageable = Pagination.creer(page, taille, tri, sens, TRIS, "dateEnregistrement");
        return PageReponse.de(colisService.mesColis(utilisateurService.trouverParUsername(auth.getName()), pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','LIVREUR')")
    public Colis trouver(@PathVariable Long id, Authentication auth) {
        return colisService.trouverPour(id, utilisateurService.trouverParUsername(auth.getName()));
    }

    @GetMapping("/{id}/historique")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','LIVREUR')")
    public List<SuiviColis> historique(@PathVariable Long id, Authentication auth) {
        return colisService.historique(id, utilisateurService.trouverParUsername(auth.getName()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public Colis modifier(@PathVariable Long id, @Valid @RequestBody ColisRequest req) {
        return colisService.modifier(id, req);
    }

    @PatchMapping("/{id}/livreur")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public Colis affecterLivreur(@PathVariable Long id, @Valid @RequestBody AffectationRequest req) {
        return colisService.affecterLivreur(id, req.livreurId());
    }

    @PatchMapping("/{id}/statut")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','LIVREUR')")
    public Colis changerStatut(@PathVariable Long id, @Valid @RequestBody StatutRequest req, Authentication auth) {
        return colisService.changerStatut(id, req, utilisateurService.trouverParUsername(auth.getName()));
    }

    @PatchMapping("/{id}/incident")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','LIVREUR')")
    public Colis signalerIncident(@PathVariable Long id, @Valid @RequestBody IncidentRequest req, Authentication auth) {
        return colisService.signalerIncident(id, req, utilisateurService.trouverParUsername(auth.getName()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> supprimer(@PathVariable Long id, @RequestParam(defaultValue = "false") boolean confirmer) {
        Confirmation.exiger(confirmer);
        colisService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
