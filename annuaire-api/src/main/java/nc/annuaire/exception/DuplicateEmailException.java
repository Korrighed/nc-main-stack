package nc.annuaire.exception;

/**
 * Email déjà utilisé par une autre fiche. Traduite en HTTP 409 par GlobalExceptionHandler.
 */
public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String email) {
        super("L'email " + email + " est déjà utilisé par une autre fiche.");
    }
}
