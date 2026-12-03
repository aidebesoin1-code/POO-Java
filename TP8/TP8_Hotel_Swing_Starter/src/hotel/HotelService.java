package hotel;
import java.time.LocalDate; import java.util.*;
/** Partie principale a completer : aucune logique metier dans les JFrame. */
public class HotelService {
    private final DepotTexte clients=new DepotTexte("clients.txt");
    private final DepotTexte chambres=new DepotTexte("chambres.txt");
    private final DepotTexte reservations=new DepotTexte("reservations.txt");

    // FORMAT clients.txt : id;nom;email;motDePasse (PEDAGOGIQUE UNIQUEMENT : en clair)
    // FORMAT chambres.txt : numero;type;capacite;prix
    // FORMAT reservations.txt : id;clientId;numeroChambre;personnes;arrivee;depart;statut
    // Dates ISO : AAAA-MM-JJ. Le champ statut correspond a Statut.name().
    // Astuce : String.split(";", -1), LocalDate.parse(), Integer.parseInt(), Statut.valueOf().

    public Client connecter(String email,String motDePasse) throws MetierException,StockageException {
        // TODO NIVEAU 1 : parcourir clients.lire(), comparer email et mot de passe.
        // Lever MetierException si identifiants incorrects.
        throw new UnsupportedOperationException("TODO connecter");
    }
    public Client inscrire(String nom,String email,String motDePasse) throws MetierException,StockageException {
        // TODO NIVEAU 1 : valider champs, email unique, generer identifiant, sauvegarder.
        // Ne jamais enregistrer des champs contenant ';' ou un retour ligne.
        throw new UnsupportedOperationException("TODO inscrire");
    }
    public List<Chambre> listerChambres() throws StockageException {
        // TODO NIVEAU 2 : convertir les lignes de chambres.txt en objets Chambre.
        throw new UnsupportedOperationException("TODO listerChambres");
    }
    public List<Reservation> listerReservations(String clientId) throws StockageException {
        // TODO NIVEAU 2 : parser les lignes et filtrer sur clientId.
        throw new UnsupportedOperationException("TODO listerReservations");
    }
    public Reservation ajouter(String clientId,int numeroChambre,int personnes,LocalDate arrivee,LocalDate depart)
            throws MetierException,StockageException {
        // TODO NIVEAU 3 : dates, personnes, existence chambre, capacite, chevauchement,
        // generer ID, statut EN_ATTENTE, reecrire reservations.txt.
        throw new UnsupportedOperationException("TODO ajouter");
    }
    public Reservation rechercher(String clientId,String id) throws MetierException,StockageException {
        // TODO NIVEAU 3 : trouver par id ET verifier que la reservation appartient au client.
        throw new UnsupportedOperationException("TODO rechercher");
    }
    public void modifier(String clientId,String id,int chambre,int personnes,LocalDate arrivee,LocalDate depart)
            throws MetierException,StockageException {
        // TODO NIVEAU 4 : retrouver, verifier statut modifiable, contraintes, chevauchement
        // (ignorer la reservation elle-meme), reecrire le fichier.
        throw new UnsupportedOperationException("TODO modifier");
    }
    public void supprimer(String clientId,String id) throws MetierException,StockageException {
        // TODO NIVEAU 4 : suppression physique autorisee uniquement si EN_ATTENTE.
        // Bonus : discuter suppression physique vs annulation conservee dans l'historique.
        throw new UnsupportedOperationException("TODO supprimer");
    }
    public void changerStatut(String clientId,String id,Statut cible) throws MetierException,StockageException {
        // TODO NIVEAU 5 : transitions autorisees EN_ATTENTE->CONFIRMEE/ANNULEE,
        // CONFIRMEE->EN_COURS/ANNULEE, EN_COURS->TERMINEE ; autres interdites.
        throw new UnsupportedOperationException("TODO changerStatut");
    }
}
