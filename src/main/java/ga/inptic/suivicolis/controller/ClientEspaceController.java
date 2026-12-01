package ga.inptic.suivicolis.controller;

import ga.inptic.suivicolis.dto.*;
import ga.inptic.suivicolis.model.*;
import ga.inptic.suivicolis.service.*;
import ga.inptic.suivicolis.util.Pagination;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/** Espace du client connecte : profil, demandes d'envoi et colis. */
@RestController
@RequestMapping("/api/client")
@PreAuthorize("hasRole('CLIENT')")
public class ClientEspaceController {

    private static final Set<String> TRIS = Set.of("id", "dateEnregistrement", "statut", "montant");

    private final ClientCompteService clientCompteService;
    private final DemandeService demandeService;
    private final UtilisateurService utilisateurService;

    public ClientEspaceController(ClientCompteService clientCompteService, DemandeService demandeService,
                                  UtilisateurService utilisateurService) {
        this.clientCompteService = clientCompteService;
        this.demandeService = demandeService;
        this.utilisateurService = utilisateurService;
    }

    private Utilisateur courant(Authentication auth) {
        return utilisateurService.trouverParUsername(auth.getName());
    }

    @GetMapping("/profil")
    public Client profil(Authentication auth) {
        return clientCompteService.profil(courant(auth));
    }

    @PutMapping("/profil")
    public Client modifierProfil(@Valid @RequestBody ProfilClientRequest req, Authentication auth) {
        return clientCompteService.modifierProfil(courant(auth), req);
    }

    @PostMapping("/demandes")
    @ResponseStatus(HttpStatus.CREATED)
    public DemandeEnvoi creerDemande(@Valid @RequestBody DemandeRequest req, Authentication auth) {
        return demandeService.creer(clientCompteService.profil(courant(auth)), req);
    }

    @GetMapping("/demandes")
    public List<DemandeEnvoi> mesDemandes(Authentication auth) {
        return demandeService.mesDemandes(clientCompteService.profil(courant(auth)));
    }

    @GetMapping("/colis")
    public PageReponse<ColisClientReponse> mesColis(Authentication auth,
                                                    @RequestParam(defaultValue = "0") int page,
                                                    @RequestParam(defaultValue = "20") int taille,
                                                    @RequestParam(required = false) String tri,
                                                    @RequestParam(defaultValue = "desc") String sens) {
        Pageable pageable = Pagination.creer(page, taille, tri, sens, TRIS, "dateEnregistrement");
        return PageReponse.de(clientCompteService.mesColis(courant(auth), pageable));
    }
}
