// TP10/Tournoi.java
import java.util.ArrayList;

public class Tournoi {

    private String id;
    private String nom;
    private String jeu;
    private int capaciteMax;
    private ArrayList<Joueur> joueurs;

    public Tournoi(String id, String nom, String jeu, int capaciteMax) {
        this.id = id;
        this.nom = nom;
        this.jeu = jeu;
        this.capaciteMax = capaciteMax;
        this.joueurs = new ArrayList<>();
    }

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

    public String getJeu() {
        return jeu;
    }

    public void setJeu(String jeu) {
        this.jeu = jeu;
    }

    public int getCapaciteMax() {
        return capaciteMax;
    }

    public void setCapaciteMax(int capaciteMax) {
        this.capaciteMax = capaciteMax;
    }

    public ArrayList<Joueur> getJoueurs() {
        return joueurs;
    }

    public void setJoueurs(ArrayList<Joueur> joueurs) {
        this.joueurs = joueurs;
    }

    public void inscrireJoueur(Joueur joueur) throws CapaciteDepasseeException {
        if (joueurs.size() >= capaciteMax) {
            throw new CapaciteDepasseeException("Inscription de " + joueur.getPseudo()
                    + " refusee : le tournoi " + nom + " est complet (" + capaciteMax + " joueurs).");
        }
        joueurs.add(joueur);
        System.out.println("Inscription de " + joueur.getPseudo() + " acceptee.");
    }

    public void desinscrireJoueur(String id) {
        boolean supprime = joueurs.removeIf(joueur -> joueur.getId().equals(id));
        if (supprime) {
            System.out.println("Joueur " + id + " desinscrit.");
        } else {
            System.out.println("Aucun joueur inscrit avec l'id " + id + ".");
        }
    }

    public void afficherParticipants() {
        System.out.println("Participants du tournoi " + nom + " (" + jeu + ") : "
                + nombreParticipants() + "/" + capaciteMax);
        for (Joueur joueur : joueurs) {
            joueur.afficherInformations();
        }
    }

    public int nombreParticipants() {
        return joueurs.size();
    }
}
