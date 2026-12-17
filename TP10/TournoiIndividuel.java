// TP10/TournoiIndividuel.java
public class TournoiIndividuel extends Tournoi {

    private static final String JEU_PAR_DEFAUT = "Non defini";
    private static final int CAPACITE_PAR_DEFAUT = 16;

    public TournoiIndividuel(String id, String nom) {
        this(id, nom, JEU_PAR_DEFAUT, CAPACITE_PAR_DEFAUT);
    }

    public TournoiIndividuel(String id, String nom, String jeu, int capaciteMax) {
        super(id, nom, jeu, capaciteMax);
    }

    @Override
    public String getRegles() {
        return "chaque joueur joue pour lui-meme.";
    }
}
