// TP10/Inscription.java
public class Inscription {

    private Joueur joueur;
    private Tournoi tournoi;

    public Inscription(Joueur joueur, Tournoi tournoi) {
        this.joueur = joueur;
        this.tournoi = tournoi;
    }

    public Joueur getJoueur() {
        return joueur;
    }

    public void setJoueur(Joueur joueur) {
        this.joueur = joueur;
    }

    public Tournoi getTournoi() {
        return tournoi;
    }

    public void setTournoi(Tournoi tournoi) {
        this.tournoi = tournoi;
    }
}
