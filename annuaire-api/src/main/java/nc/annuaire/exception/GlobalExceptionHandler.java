package nc.annuaire.exception;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.TypeMismatchException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Traduit les exceptions en réponses HTTP au format ProblemDetail (RFC 9457, application/problem+json).
 * La classe parente gère déjà les erreurs standard de Spring MVC (JSON illisible, paramètre de type
 * invalide comme province=OUEST...) au même format.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    /** Clé ajoutée au ProblemDetail : message d'erreur par champ du formulaire. */
    private static final String ERRORS = "errors";

    /** 400 : un ou plusieurs champs du DTO ne respectent pas leurs annotations (@NotBlank, @Pattern...). */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
            // Un seul message par champ : le premier rencontré.
            errors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Un ou plusieurs champs sont invalides.");
        problem.setTitle("Données invalides");
        problem.setProperty(ERRORS, errors);
        return ResponseEntity.badRequest().body(problem);
    }

    /**
     * 400 : paramètre d'URL d'un type inattendu (ex. province=OUEST, professionId=abc).
     * Pour un enum, le message liste les valeurs acceptées.
     */
    @Override
    protected ResponseEntity<Object> handleTypeMismatch(
            TypeMismatchException exception, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        String parameter = exception instanceof MethodArgumentTypeMismatchException mismatch
                ? mismatch.getName() : exception.getPropertyName();
        String detail = "Valeur invalide pour le paramètre " + parameter + " : " + exception.getValue() + ".";
        Class<?> expectedType = exception.getRequiredType();
        if (expectedType != null && expectedType.isEnum()) {
            String accepted = Arrays.stream(expectedType.getEnumConstants())
                    .map(Object::toString)
                    .collect(Collectors.joining(", "));
            detail += " Valeurs acceptées : " + accepted + ".";
        }
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
        problem.setTitle("Paramètre invalide");
        return ResponseEntity.badRequest().body(problem);
    }

    /** 400 : corps de requête absent ou JSON mal formé. */
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException exception, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Le corps de la requête est absent ou n'est pas un JSON valide.");
        problem.setTitle("Requête illisible");
        return ResponseEntity.badRequest().body(problem);
    }

    /** 400 : métier ou commune inconnus. */
    @ExceptionHandler(InvalidReferenceException.class)
    public ProblemDetail handleInvalidReference(InvalidReferenceException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
        problem.setTitle("Données invalides");
        problem.setProperty(ERRORS, Map.of(exception.getField(), exception.getMessage()));
        return problem;
    }

    /** 404 : fiche inconnue. */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleNotFound(ResourceNotFoundException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
        problem.setTitle("Ressource introuvable");
        return problem;
    }

    /** 409 : email déjà pris, détecté par le service avant l'écriture. */
    @ExceptionHandler(DuplicateEmailException.class)
    public ProblemDetail handleDuplicateEmail(DuplicateEmailException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
        problem.setTitle("Conflit");
        problem.setProperty(ERRORS, Map.of("email", exception.getMessage()));
        return problem;
    }

    /**
     * 409 : contrainte de la base violée malgré les vérifications du service
     * (ex. deux créations simultanées avec le même email). Filet de sécurité.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrity(DataIntegrityViolationException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "L'enregistrement viole une contrainte de la base de données.");
        problem.setTitle("Conflit");
        return problem;
    }
}
