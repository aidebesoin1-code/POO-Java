package parc.service;

/** Une regle metier ou une saisie utilisateur est invalide ; le message est affichable tel quel. */
public class ValidationException extends RuntimeException {
    public ValidationException(String message) { super(message); }
}
