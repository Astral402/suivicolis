package ga.inptic.suivicolis.controller;

import ga.inptic.suivicolis.dto.*;
import ga.inptic.suivicolis.model.*;
import ga.inptic.suivicolis.security.JwtService;
import ga.inptic.suivicolis.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UtilisateurService utilisateurService;
    private final ClientCompteService clientCompteService;
    private final JournalService journal;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService,
                          UtilisateurService utilisateurService, ClientCompteService clientCompteService,
                          JournalService journal) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.utilisateurService = utilisateurService;
        this.clientCompteService = clientCompteService;
        this.journal = journal;
    }

    /** Connexion : retourne un jeton JWT a placer dans l'en-tete Authorization: Bearer ... */
    @PostMapping("/login")
    public LoginReponse login(@Valid @RequestBody LoginRequest req) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(req.username(), req.motDePasse()));
        Utilisateur u = utilisateurService.trouverParUsername(req.username());
        journal.enregistrerPar(u.getUsername(), "CONNEXION", "Connexion réussie");
        return reponse(u);
    }

    /** Inscription libre d'un client : cree le compte (role CLIENT) et connecte directement. */
    @PostMapping("/inscription")
    @ResponseStatus(HttpStatus.CREATED)
    public LoginReponse inscription(@Valid @RequestBody InscriptionRequest req) {
        return reponse(clientCompteService.inscrire(req));
    }

    @GetMapping("/moi")
    public UtilisateurReponse moi(Authentication auth) {
        return UtilisateurReponse.de(utilisateurService.trouverParUsername(auth.getName()));
    }

    private LoginReponse reponse(Utilisateur u) {
        String token = jwtService.generer(u.getUsername(), u.getRole().name());
        return new LoginReponse(token, "Bearer", u.getUsername(), u.getNomComplet(), u.getRole(), jwtService.getDureeMinutes());
    }
}
