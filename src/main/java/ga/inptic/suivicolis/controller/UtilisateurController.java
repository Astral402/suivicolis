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
@RequestMapping("/api/utilisateurs")
@PreAuthorize("hasRole('ADMIN')")
public class UtilisateurController {

    private final UtilisateurService utilisateurService;

    public UtilisateurController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    @GetMapping
    public List<UtilisateurReponse> lister() {
        return utilisateurService.lister();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UtilisateurReponse creer(@Valid @RequestBody UtilisateurRequest req) {
        return UtilisateurReponse.de(utilisateurService.creer(req));
    }

    @PatchMapping("/{id}/mot-de-passe")
    public UtilisateurReponse reinitialiserMotDePasse(@PathVariable Long id, @Valid @RequestBody MotDePasseRequest req) {
        return UtilisateurReponse.de(utilisateurService.reinitialiserMotDePasse(id, req.motDePasse()));
    }

    @PatchMapping("/{id}/actif")
    public UtilisateurReponse changerActivation(@PathVariable Long id, @Valid @RequestBody ActivationRequest req,
                                                Authentication auth) {
        return UtilisateurReponse.de(utilisateurService.changerActivation(id, req.actif(), auth.getName()));
    }
}
