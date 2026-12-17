// TP10/JournalEvenements.java
import java.util.ArrayList;
import java.util.List;

public class JournalEvenements implements ObservateurMatch {

    private List<String> evenements = new ArrayList<>();

    public List<String> getEvenements() {
        return evenements;
    }

    public void setEvenements(List<String> evenements) {
        this.evenements = evenements;
    }

    @Override
    public void notifierResultat(Match match) {
        String evenement = match.getId() + " : " + match.getJoueur1().getPseudo() + " "
                + match.getResultat().getScoreJoueur1() + " - "
                + match.getResultat().getScoreJoueur2() + " " + match.getJoueur2().getPseudo();
        evenements.add(evenement);
        System.out.println("[Journal] " + evenement);
    }
}
