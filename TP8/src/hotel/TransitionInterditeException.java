package hotel;

/** Levee quand un changement de statut ne respecte pas le cycle de vie autorise. */
public class TransitionInterditeException extends MetierException {
    public TransitionInterditeException(String message) {
        super(message);
    }
}
