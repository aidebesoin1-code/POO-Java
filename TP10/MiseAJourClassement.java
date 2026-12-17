// TP10/MiseAJourClassement.java
import java.util.HashMap;

public class MiseAJourClassement implements ObservateurMatch {

    private Tournoi tournoi;
    private HashMap<Joueur, Integer> points = new HashMap<>();

    public MiseAJourClassement(Tournoi tournoi) {
        this.tournoi = tournoi;
    }

    public Tournoi getTournoi() {
        return tournoi;
    }

    public void setTournoi(Tournoi tournoi) {
        this.tournoi = tournoi;
    }

    public HashMap<Joueur, Integer> getPoints() {
        return points;
    }

    public void setPoints(HashMap<Joueur, Integer> points) {
        this.points = points;
    }

    @Override
    public void notifierResultat(Match match) {
        Resultat r = match.getResultat();
        ajouter(match.getJoueur1(), tournoi.calculerPoints(r.getScoreJoueur1(), r.getScoreJoueur2()));
        ajouter(match.getJoueur2(), tournoi.calculerPoints(r.getScoreJoueur2(), r.getScoreJoueur1()));
    }

    private void ajouter(Joueur joueur, int gain) {
        points.merge(joueur, gain, Integer::sum);
        System.out.println("[Classement] " + joueur.getPseudo() + " : " + points.get(joueur) + " point(s)");
    }
}
