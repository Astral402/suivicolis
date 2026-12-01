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
@RequestMapping("/api/tarifs")
public class TarifController {

    private final TarifService tarifService;

    public TarifController(TarifService tarifService) {
        this.tarifService = tarifService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public List<Tarif> lister() {
        return tarifService.lister();
    }

    @GetMapping("/calcul")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','CLIENT')")
    public TarifCalculReponse calculer(@RequestParam Long destinationId, @RequestParam BigDecimal poids) {
        return tarifService.calculer(destinationId, poids);
    }

    /** Modes de transport possibles entre deux agences, avec prix et duree estimee. */
    @GetMapping("/modes")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','CLIENT')")
    public List<OffreTransport> modes(@RequestParam Long origineId, @RequestParam Long destinationId,
                                      @RequestParam BigDecimal poids) {
        return tarifService.offres(origineId, destinationId, poids);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public Tarif trouver(@PathVariable Long id) {
        return tarifService.trouver(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public Tarif creer(@Valid @RequestBody TarifRequest req) {
        return tarifService.creer(req);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Tarif modifier(@PathVariable Long id, @Valid @RequestBody TarifRequest req) {
        return tarifService.modifier(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> supprimer(@PathVariable Long id, @RequestParam(defaultValue = "false") boolean confirmer) {
        Confirmation.exiger(confirmer);
        tarifService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
