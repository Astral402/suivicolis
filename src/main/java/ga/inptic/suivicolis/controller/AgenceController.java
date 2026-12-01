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
@RequestMapping("/api/agences")
public class AgenceController {

    private final AgenceService agenceService;

    public AgenceController(AgenceService agenceService) {
        this.agenceService = agenceService;
    }

    @GetMapping
    public List<Agence> lister() {
        return agenceService.lister();
    }

    @GetMapping("/{id}")
    public Agence trouver(@PathVariable Long id) {
        return agenceService.trouver(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public Agence creer(@Valid @RequestBody Agence agence) {
        return agenceService.creer(agence);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Agence modifier(@PathVariable Long id, @Valid @RequestBody Agence agence) {
        return agenceService.modifier(id, agence);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> supprimer(@PathVariable Long id, @RequestParam(defaultValue = "false") boolean confirmer) {
        Confirmation.exiger(confirmer);
        agenceService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
