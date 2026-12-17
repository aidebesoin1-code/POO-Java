// TP10/Match.java
public class Match {

    private String id;
    private Joueur joueur1;
    private Joueur joueur2;
    private Resultat resultat;

    public Match(String id, Joueur joueur1, Joueur joueur2, Resultat resultat) {
        this.id = id;
        this.joueur1 = joueur1;
        this.joueur2 = joueur2;
        this.resultat = resultat;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Joueur getJoueur1() {
        return joueur1;
    }

    public void setJoueur1(Joueur joueur1) {
        this.joueur1 = joueur1;
    }

    public Joueur getJoueur2() {
        return joueur2;
    }

    public void setJoueur2(Joueur joueur2) {
        this.joueur2 = joueur2;
    }

    public Resultat getResultat() {
        return resultat;
    }

    public void setResultat(Resultat resultat) {
        this.resultat = resultat;
    }
}
