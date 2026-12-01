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
@RequestMapping("/api/clients")
@PreAuthorize("hasAnyRole('ADMIN','AGENT')")
public class ClientController {

    private static final Set<String> TRIS = Set.of("id", "nom", "prenom", "telephone");

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping
    public PageReponse<Client> lister(@RequestParam(required = false) String q,
                                      @RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "10") int taille,
                                      @RequestParam(required = false) String tri,
                                      @RequestParam(defaultValue = "asc") String sens) {
        Pageable pageable = Pagination.creer(page, taille, tri, sens, TRIS, "nom");
        return PageReponse.de(clientService.rechercher(q, pageable));
    }

    @GetMapping("/{id}")
    public Client trouver(@PathVariable Long id) {
        return clientService.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Client creer(@Valid @RequestBody Client client) {
        return clientService.creer(client);
    }

    @PutMapping("/{id}")
    public Client modifier(@PathVariable Long id, @Valid @RequestBody Client client) {
        return clientService.modifier(id, client);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id, @RequestParam(defaultValue = "false") boolean confirmer) {
        Confirmation.exiger(confirmer);
        clientService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
