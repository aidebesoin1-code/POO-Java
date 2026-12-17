// TP10/TournoiElimination.java
public class TournoiElimination extends Tournoi {

    private static final String JEU_PAR_DEFAUT = "Non defini";
    private static final int CAPACITE_PAR_DEFAUT = 8;

    public TournoiElimination(String id, String nom) {
        this(id, nom, JEU_PAR_DEFAUT, CAPACITE_PAR_DEFAUT);
    }

    public TournoiElimination(String id, String nom, String jeu, int capaciteMax) {
        super(id, nom, jeu, capaciteMax);
    }

    @Override
    public String getRegles() {
        return "le perdant d'un match est elimine.";
    }
}
