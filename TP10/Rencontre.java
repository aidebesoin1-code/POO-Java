// TP10/Rencontre.java
import java.util.ArrayList;
import java.util.List;

public class Rencontre implements Identifiable {

    private String id;
    private Equipe equipe1;
    private Equipe equipe2;
    private Resultat resultat;
    private List<ObservateurRencontre> observateurs = new ArrayList<>();

    public Rencontre(String id, Equipe equipe1, Equipe equipe2) {
        if (equipe1.getId().equals(equipe2.getId())) {
            throw new IllegalArgumentException("Une equipe ne peut pas jouer contre elle-meme.");
        }
        this.id = id;
        this.equipe1 = equipe1;
        this.equipe2 = equipe2;
    }

    @Override
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Equipe getEquipe1() {
        return equipe1;
    }

    public void setEquipe1(Equipe equipe1) {
        this.equipe1 = equipe1;
    }

    public Equipe getEquipe2() {
        return equipe2;
    }

    public void setEquipe2(Equipe equipe2) {
        this.equipe2 = equipe2;
    }

    public Resultat getResultat() {
        return resultat;
    }

    public void setResultat(Resultat resultat) {
        this.resultat = resultat;
    }

    public List<ObservateurRencontre> getObservateurs() {
        return observateurs;
    }

    public void setObservateurs(List<ObservateurRencontre> observateurs) {
        this.observateurs = observateurs;
    }

    public void ajouterObservateur(ObservateurRencontre observateur) {
        observateurs.add(observateur);
    }

    public void supprimerObservateur(ObservateurRencontre observateur) {
        observateurs.remove(observateur);
    }

    public void terminer(int score1, int score2) {
        if (resultat != null) {
            throw new IllegalStateException("La rencontre " + id + " est deja terminee.");
        }
        if (score1 < 0 || score2 < 0) {
            throw new IllegalArgumentException("Un score ne peut pas etre negatif.");
        }
        resultat = new Resultat(score1, score2);
        for (ObservateurRencontre observateur : observateurs) {
            observateur.notifierResultat(this);
        }
    }
}
