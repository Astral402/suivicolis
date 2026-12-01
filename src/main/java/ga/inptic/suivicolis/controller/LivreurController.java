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
@RequestMapping("/api/livreurs")
public class LivreurController {

    private final LivreurService livreurService;
    private final UtilisateurService utilisateurService;

    public LivreurController(LivreurService livreurService, UtilisateurService utilisateurService) {
        this.livreurService = livreurService;
        this.utilisateurService = utilisateurService;
    }

    /** Le livreur connecte envoie sa position (GPS reel ou simulation de trajet). */
    @PostMapping("/ma-position")
    @PreAuthorize("hasRole('LIVREUR')")
    public Livreur maPosition(@Valid @RequestBody PositionRequest req, Authentication auth) {
        return livreurService.mettreAJourPosition(utilisateurService.trouverParUsername(auth.getName()), req);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public List<Livreur> lister() {
        return livreurService.lister();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public Livreur trouver(@PathVariable Long id) {
        return livreurService.trouver(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public Livreur creer(@Valid @RequestBody LivreurRequest req) {
        return livreurService.creer(req);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Livreur modifier(@PathVariable Long id, @Valid @RequestBody LivreurRequest req) {
        return livreurService.modifier(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> supprimer(@PathVariable Long id, @RequestParam(defaultValue = "false") boolean confirmer) {
        Confirmation.exiger(confirmer);
        livreurService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
