// TP10/Equipe.java
import java.util.HashSet;

public class Equipe implements Identifiable {

    private String id;
    private String nom;
    private HashSet<Joueur> joueurs = new HashSet<>();

    public Equipe(String id, String nom) {
        this.id = id;
        this.nom = nom;
    }

    @Override
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public HashSet<Joueur> getJoueurs() {
        return joueurs;
    }

    public void setJoueurs(HashSet<Joueur> joueurs) {
        this.joueurs = joueurs;
    }

    public void ajouterJoueur(Joueur joueur) throws DoublonException {
        if (!joueurs.add(joueur)) {
            throw new DoublonException(joueur.getPseudo() + " est deja dans l'equipe " + nom + ".");
        }
    }
}
