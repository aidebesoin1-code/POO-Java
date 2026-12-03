package hotel;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class Reservation {
    private int id;
    private String emailClient;
    private int numeroChambre;
    private int nbPersonnes;
    private LocalDate dateArrivee;
    private LocalDate dateDepart;
    private StatutReservation statut;

    public Reservation(int id, String emailClient, int numeroChambre, int nbPersonnes,
                       LocalDate dateArrivee, LocalDate dateDepart, StatutReservation statut) {
        this.id = id;
        this.emailClient = emailClient;
        this.numeroChambre = numeroChambre;
        this.nbPersonnes = nbPersonnes;
        this.dateArrivee = dateArrivee;
        this.dateDepart = dateDepart;
        this.statut = statut;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getEmailClient() { return emailClient; }
    public void setEmailClient(String emailClient) { this.emailClient = emailClient; }

    public int getNumeroChambre() { return numeroChambre; }
    public void setNumeroChambre(int numeroChambre) { this.numeroChambre = numeroChambre; }

    public int getNbPersonnes() { return nbPersonnes; }
    public void setNbPersonnes(int nbPersonnes) { this.nbPersonnes = nbPersonnes; }

    public LocalDate getDateArrivee() { return dateArrivee; }
    public void setDateArrivee(LocalDate dateArrivee) { this.dateArrivee = dateArrivee; }

    public LocalDate getDateDepart() { return dateDepart; }
    public void setDateDepart(LocalDate dateDepart) { this.dateDepart = dateDepart; }

    public StatutReservation getStatut() { return statut; }
    public void setStatut(StatutReservation statut) { this.statut = statut; }

    /** Une réservation est active tant qu'elle n'est ni annulée ni terminée. */
    public boolean estActive() {
        return statut != StatutReservation.ANNULEE && statut != StatutReservation.TERMINEE;
    }

    /**
     * Chevauchement de dates : le jour de départ est libre pour une autre arrivée.
     * Ex : 10→15 et 15→18 ne se chevauchent pas ; 10→15 et 13→17 oui.
     */
    public boolean chevauche(LocalDate autreArrivee, LocalDate autreDepart) {
        return dateArrivee.isBefore(autreDepart) && autreArrivee.isBefore(dateDepart);
    }

    public boolean chevauche(Reservation autre) {
        return chevauche(autre.getDateArrivee(), autre.getDateDepart());
    }

    /** Format fichier : id;emailClient;numeroChambre;nbPersonnes;arrivee;depart;statut (dates ISO yyyy-MM-dd) */
    public String toFileLine() {
        return id + ";" + emailClient + ";" + numeroChambre + ";" + nbPersonnes + ";"
                + dateArrivee + ";" + dateDepart + ";" + statut;
    }

    /** @throws IllegalArgumentException si la ligne est mal formée */
    public static Reservation fromFileLine(String line) {
        if (line == null) {
            throw new IllegalArgumentException("Ligne nulle");
        }
        String[] p = line.split(";", -1);
        if (p.length != 7) {
            throw new IllegalArgumentException("Ligne réservation invalide : " + line);
        }
        try {
            return new Reservation(
                    Integer.parseInt(p[0].trim()),
                    p[1].trim(),
                    Integer.parseInt(p[2].trim()),
                    Integer.parseInt(p[3].trim()),
                    LocalDate.parse(p[4].trim()),
                    LocalDate.parse(p[5].trim()),
                    StatutReservation.fromString(p[6]));
        } catch (NumberFormatException | DateTimeParseException e) {
            throw new IllegalArgumentException("Valeur invalide : " + line, e);
        }
    }

    @Override
    public String toString() {
        return "Réservation #" + id + " - chambre " + numeroChambre + " [" + statut + "]";
    }
}
