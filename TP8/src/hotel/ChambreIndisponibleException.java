package hotel;

/** Levee quand une chambre est deja reservee sur la periode demandee. */
public class ChambreIndisponibleException extends MetierException {
    public ChambreIndisponibleException(String message) {
        super(message);
    }
}
