package hotel;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class HotelService {

    private static final String FICHIER_CLIENTS = "data/clients.txt";
    private static final String FICHIER_CHAMBRES = "data/chambres.txt";
    private static final String FICHIER_RESERVATIONS = "data/reservations.txt";

    // ---------- Partie 1 : Connexion / inscription ----------

    /** Retourne le client connecté, ou lève IllegalArgumentException si identifiants invalides. */
    public Client connecter(String email, String motDePasse) throws IOException {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    /** Crée un compte (champs obligatoires, email unique) et l'écrit dans clients.txt. */
    public void inscrire(String nom, String email, String motDePasse) throws IOException {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    // ---------- Partie 2 : Lecture ----------

    public List<Chambre> listerChambres() throws IOException {
        // TODO
        return new ArrayList<>();
    }

    /** Un client ne voit que ses propres réservations. */
    public List<Reservation> listerReservations(Client client) throws IOException {
        // TODO
        return new ArrayList<>();
    }

    // ---------- Partie 3 : Ajout / recherche ----------

    public Reservation ajouter(Client client, int numeroChambre, int nbPersonnes,
                               LocalDate arrivee, LocalDate depart)
            throws IOException, ChambreIndisponibleException {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public List<Reservation> rechercher(Client client, Integer idReservation, Integer numeroChambre,
                                        LocalDate arrivee, LocalDate depart, StatutReservation statut)
            throws IOException {
        // TODO
        return new ArrayList<>();
    }

    // ---------- Partie 4 : Modification / suppression ----------

    public void modifier(Client client, int idReservation, int numeroChambre, int nbPersonnes,
                         LocalDate arrivee, LocalDate depart)
            throws IOException, ChambreIndisponibleException {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public void supprimer(Client client, int idReservation) throws IOException {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    // ---------- Partie 5 : Statuts ----------

    public void changerStatut(Client client, int idReservation, StatutReservation nouveauStatut)
            throws IOException, TransitionInterditeException {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }
}
