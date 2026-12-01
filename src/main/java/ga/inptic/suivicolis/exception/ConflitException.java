package ga.inptic.suivicolis.exception;

/** Conflit avec l'etat des donnees (doublon, colis livre verrouille...) : traduit en HTTP 409. */
public class ConflitException extends RuntimeException {
    public ConflitException(String message) {
        super(message);
    }
}
