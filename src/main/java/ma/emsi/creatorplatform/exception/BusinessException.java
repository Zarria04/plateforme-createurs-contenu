package ma.emsi.creatorplatform.exception;

/** Violation d'une regle metier ou d'une contrainte de validation (message affichable a l'utilisateur). */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
