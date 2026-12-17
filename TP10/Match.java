// TP10/Match.java
import java.util.ArrayList;
import java.util.List;

public class Match {

    private String id;
    private Joueur joueur1;
    private Joueur joueur2;
    private Resultat resultat;
    private boolean termine = false;
    private List<ObservateurMatch> observateurs = new ArrayList<>();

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

    public boolean isTermine() {
        return termine;
    }

    public void setTermine(boolean termine) {
        this.termine = termine;
    }

    public List<ObservateurMatch> getObservateurs() {
        return observateurs;
    }

    public void setObservateurs(List<ObservateurMatch> observateurs) {
        this.observateurs = observateurs;
    }

    public void ajouterObservateur(ObservateurMatch observateur) {
        observateurs.add(observateur);
    }

    public void supprimerObservateur(ObservateurMatch observateur) {
        observateurs.remove(observateur);
    }

    public void notifierObservateurs() {
        for (ObservateurMatch observateur : observateurs) {
            observateur.notifierResultat(this);
        }
    }

    public void terminerMatch() {
        if (termine) {
            throw new IllegalStateException("Le match " + id + " est deja termine.");
        }
        if (resultat == null) {
            throw new IllegalStateException("Le match " + id + " n'a pas de resultat.");
        }
        termine = true;
        notifierObservateurs();
    }
}
