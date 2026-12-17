// TP10/GestionJoueurs.java
import java.util.HashMap;

public class GestionJoueurs {

    private HashMap<String, Joueur> joueurs;

    public GestionJoueurs() {
        this.joueurs = new HashMap<>();
    }

    public HashMap<String, Joueur> getJoueurs() {
        return joueurs;
    }

    public void setJoueurs(HashMap<String, Joueur> joueurs) {
        this.joueurs = joueurs;
    }

    public void ajouterJoueur(Joueur joueur) {
        // Validation avant l'insertion : put() remplacerait le joueur existant
        if (joueurs.containsKey(joueur.getId())) {
            throw new IllegalArgumentException("Ajout refuse : l'id " + joueur.getId()
                    + " est deja utilise par " + joueurs.get(joueur.getId()).getPseudo() + ".");
        }
        joueurs.put(joueur.getId(), joueur);
        System.out.println("Joueur " + joueur.getPseudo() + " ajoute.");
    }

    public Joueur rechercherJoueur(String id) {
        // Acces direct par la cle, sans boucle
        return joueurs.get(id);
    }

    public void supprimerJoueur(String id) {
        Joueur supprime = joueurs.remove(id);
        if (supprime != null) {
            System.out.println("Joueur " + supprime.getPseudo() + " supprime.");
        } else {
            System.out.println("Aucun joueur avec l'id " + id + ".");
        }
    }

    public void modifierJoueur(String id, String pseudo, String email, int classement) {
        Joueur joueur = joueurs.get(id);
        if (joueur == null) {
            System.out.println("Aucun joueur avec l'id " + id + ".");
            return;
        }
        // setClassement en premier : s'il refuse la valeur, rien n'est modifie
        joueur.setClassement(classement);
        joueur.setPseudo(pseudo);
        joueur.setEmail(email);
        System.out.println("Joueur " + id + " modifie.");
    }

    public void afficherJoueurs() {
        if (joueurs.isEmpty()) {
            System.out.println("Aucun joueur enregistre.");
            return;
        }
        for (Joueur joueur : joueurs.values()) {
            joueur.afficherInformations();
        }
    }
}
