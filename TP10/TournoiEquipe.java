// TP10/TournoiEquipe.java
public class TournoiEquipe extends Tournoi {

    private static final String JEU_PAR_DEFAUT = "Non defini";
    private static final int CAPACITE_PAR_DEFAUT = 32;

    public TournoiEquipe(String id, String nom) {
        this(id, nom, JEU_PAR_DEFAUT, CAPACITE_PAR_DEFAUT);
    }

    public TournoiEquipe(String id, String nom, String jeu, int capaciteMax) {
        super(id, nom, jeu, capaciteMax);
    }

    @Override
    public String getRegles() {
        return "les joueurs sont regroupes en equipes.";
    }
}
