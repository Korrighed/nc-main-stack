package nc.annuaire.exception;

/**
 * Ressource demandée absente (ex. fiche inconnue). Traduite en HTTP 404 par GlobalExceptionHandler.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
