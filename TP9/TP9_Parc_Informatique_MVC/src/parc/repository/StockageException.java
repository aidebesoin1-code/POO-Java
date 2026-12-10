package parc.repository;

/** Erreur de lecture ou d'ecriture du stockage. */
public class StockageException extends Exception {
    public StockageException(String message) { super(message); }
    public StockageException(String message, Throwable cause) { super(message, cause); }
}
