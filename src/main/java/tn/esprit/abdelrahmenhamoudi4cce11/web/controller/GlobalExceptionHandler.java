package tn.esprit.abdelrahmenhamoudi4cce11.web.controller;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tn.esprit.abdelrahmenhamoudi4cce11.exception.ResourceAlreadyExistsException;
import tn.esprit.abdelrahmenhamoudi4cce11.exception.ResourceNotFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    public record ErreurReponse(int statut, String message, LocalDateTime horodatage) {
    }

    /**
     * Bean Validation (@Valid) : une entrée (nom du champ -> message) par champ invalide.
     * Si un champ viole plusieurs contraintes, les messages sont concaténés.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            erreurs.merge(fieldError.getField(), String.valueOf(fieldError.getDefaultMessage()),
                    (ancien, nouveau) -> ancien + " ; " + nouveau);
        }
        return ResponseEntity.badRequest().body(erreurs);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErreurReponse handleResourceNotFound(ResourceNotFoundException ex) {
        return erreur(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(ResourceAlreadyExistsException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErreurReponse handleResourceAlreadyExists(ResourceAlreadyExistsException ex) {
        return erreur(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErreurReponse handleIllegalArgument(IllegalArgumentException ex) {
        return erreur(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    private static ErreurReponse erreur(HttpStatus statut, String message) {
        return new ErreurReponse(statut.value(), message, LocalDateTime.now(ZoneId.systemDefault()).withNano(0));
    }
}
