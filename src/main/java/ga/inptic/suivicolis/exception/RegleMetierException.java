package ga.inptic.suivicolis.exception;

/** Violation d'une regle de gestion (transition de statut interdite, tarif introuvable...) : HTTP 400. */
public class RegleMetierException extends RuntimeException {
    public RegleMetierException(String message) {
        super(message);
    }
}
