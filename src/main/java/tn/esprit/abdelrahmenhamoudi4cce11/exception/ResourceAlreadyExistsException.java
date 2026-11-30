package tn.esprit.abdelrahmenhamoudi4cce11.exception;

/**
 * Exception métier : la ressource à créer ou modifier entre en conflit avec une ressource existante (HTTP 409).
 */
public class ResourceAlreadyExistsException extends RuntimeException {

    public ResourceAlreadyExistsException(String message) {
        super(message);
    }
}
