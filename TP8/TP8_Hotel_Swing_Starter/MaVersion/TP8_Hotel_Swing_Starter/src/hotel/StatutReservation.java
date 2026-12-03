package hotel;

public enum StatutReservation {
    EN_ATTENTE,
    CONFIRMEE,
    EN_COURS,
    TERMINEE,
    ANNULEE;

    /** Convertit un texte du fichier en statut (insensible à la casse). */
    public static StatutReservation fromString(String s) {
        if (s == null) {
            throw new IllegalArgumentException("Statut manquant");
        }
        return StatutReservation.valueOf(s.trim().toUpperCase());
    }
}
