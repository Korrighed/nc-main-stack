package nc.annuaire.exception;

import lombok.Getter;

/**
 * Identifiant envoyé par le front qui ne correspond à rien en base (métier ou commune inconnus).
 * Traduite en HTTP 400 par GlobalExceptionHandler, avec le champ concerné.
 */
@Getter
public class InvalidReferenceException extends RuntimeException {

    /** Nom du champ du DTO en erreur (ex. "professionId"). */
    private final String field;

    public InvalidReferenceException(String field, String message) {
        super(message);
        this.field = field;
    }
}
