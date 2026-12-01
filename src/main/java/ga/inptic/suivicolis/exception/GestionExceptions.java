package ga.inptic.suivicolis.exception;

import ga.inptic.suivicolis.dto.ErreurReponse;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/** Gestion centralisee des erreurs (S5) : toutes les erreurs sortent au meme format JSON, en francais. */
@RestControllerAdvice
public class GestionExceptions {

    private static final Logger LOG = LoggerFactory.getLogger(GestionExceptions.class);

    private ResponseEntity<ErreurReponse> reponse(HttpStatus statut, String message, Map<String, String> details) {
        return ResponseEntity.status(statut)
                .body(new ErreurReponse(statut.value(), message, details, LocalDateTime.now()));
    }

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ResponseEntity<ErreurReponse> introuvable(RessourceIntrouvableException e) {
        return reponse(HttpStatus.NOT_FOUND, e.getMessage(), null);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErreurReponse> routeInconnue(NoResourceFoundException e) {
        return reponse(HttpStatus.NOT_FOUND, "Ressource introuvable", null);
    }

    @ExceptionHandler(ConflitException.class)
    public ResponseEntity<ErreurReponse> conflit(ConflitException e) {
        return reponse(HttpStatus.CONFLICT, e.getMessage(), null);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErreurReponse> integrite(DataIntegrityViolationException e) {
        LOG.warn("Violation d'integrite : {}", e.getMostSpecificCause().getMessage());
        return reponse(HttpStatus.CONFLICT, "Opération impossible : elle viole une contrainte de la base de données (doublon ou donnée liée)", null);
    }

    @ExceptionHandler(RegleMetierException.class)
    public ResponseEntity<ErreurReponse> regleMetier(RegleMetierException e) {
        return reponse(HttpStatus.BAD_REQUEST, e.getMessage(), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurReponse> validation(MethodArgumentNotValidException e) {
        Map<String, String> details = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(f -> details.putIfAbsent(f.getField(), f.getDefaultMessage()));
        return reponse(HttpStatus.BAD_REQUEST, "Les données envoyées sont invalides", details);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErreurReponse> corpsIllisible(HttpMessageNotReadableException e) {
        return reponse(HttpStatus.BAD_REQUEST, "Corps de requête absent, mal formé ou contenant une valeur invalide (date, statut...)", null);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErreurReponse> typeParametre(MethodArgumentTypeMismatchException e) {
        return reponse(HttpStatus.BAD_REQUEST, "Valeur invalide pour le paramètre '" + e.getName() + "'", null);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErreurReponse> parametreManquant(MissingServletRequestParameterException e) {
        return reponse(HttpStatus.BAD_REQUEST, "Paramètre obligatoire manquant : '" + e.getParameterName() + "'", null);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErreurReponse> accesRefuse(AccessDeniedException e) {
        String message = e.getMessage() != null && e.getMessage().startsWith("Ce colis")
                ? e.getMessage() : "Accès refusé : vos droits sont insuffisants pour cette opération";
        return reponse(HttpStatus.FORBIDDEN, message, null);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErreurReponse> authentification(AuthenticationException e) {
        return reponse(HttpStatus.UNAUTHORIZED, "Authentification échouée : identifiants invalides ou compte désactivé", null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErreurReponse> inattendue(Exception e) {
        LOG.error("Erreur inattendue", e);
        return reponse(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", null);
    }
}
