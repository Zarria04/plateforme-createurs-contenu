package ma.emsi.creatorplatform.exception;

/** Ressource introuvable (traduite en erreur HTTP 404). */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
