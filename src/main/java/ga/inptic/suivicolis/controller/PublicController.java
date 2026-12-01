package ga.inptic.suivicolis.controller;

import ga.inptic.suivicolis.dto.*;
import ga.inptic.suivicolis.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** Acces public (sans compte) : suivi par numero, position sur la carte et depot de reclamation. */
@RestController
@RequestMapping("/api/public")
public class PublicController {

    private final ColisService colisService;
    private final ReclamationService reclamationService;
    private final PositionService positionService;

    public PublicController(ColisService colisService, ReclamationService reclamationService,
                            PositionService positionService) {
        this.colisService = colisService;
        this.reclamationService = reclamationService;
        this.positionService = positionService;
    }

    @GetMapping("/suivi/{numeroSuivi}")
    public SuiviPublicReponse suivre(@PathVariable String numeroSuivi) {
        return colisService.suiviPublic(numeroSuivi);
    }

    @GetMapping("/suivi/{numeroSuivi}/position")
    public PositionPubliqueReponse position(@PathVariable String numeroSuivi) {
        return positionService.position(numeroSuivi);
    }

    @PostMapping("/reclamations")
    @ResponseStatus(HttpStatus.CREATED)
    public ReclamationCreee reclamer(@Valid @RequestBody ReclamationPubliqueRequest req) {
        return reclamationService.deposer(req);
    }
}
