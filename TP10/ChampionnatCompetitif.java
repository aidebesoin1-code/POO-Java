// TP10/ChampionnatCompetitif.java
public class ChampionnatCompetitif extends Championnat {

    public ChampionnatCompetitif(String id, String nom) {
        super(id, nom, new ScoreCompetitif());
    }
}
