package ma.emsi.creatorplatform.exception;

/** Action non autorisee pour l'utilisateur courant (traduite en erreur HTTP 403). */
public class AccessDeniedException extends RuntimeException {
    public AccessDeniedException(String message) {
        super(message);
    }
}
