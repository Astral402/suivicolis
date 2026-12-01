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
@RequestMapping("/api/journal")
@PreAuthorize("hasRole('ADMIN')")
public class JournalController {

    private static final Set<String> TRIS = Set.of("id", "dateHeure", "utilisateur", "action");

    private final JournalService journalService;

    public JournalController(JournalService journalService) {
        this.journalService = journalService;
    }

    @GetMapping
    public PageReponse<JournalAction> lister(@RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "20") int taille,
                                             @RequestParam(required = false) String tri,
                                             @RequestParam(defaultValue = "desc") String sens) {
        Pageable pageable = Pagination.creer(page, taille, tri, sens, TRIS, "dateHeure");
        return PageReponse.de(journalService.lister(pageable));
    }
}
