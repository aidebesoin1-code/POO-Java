// TP10/ChampionnatClassique.java
public class ChampionnatClassique extends Championnat {

    public ChampionnatClassique(String id, String nom) {
        super(id, nom, new ScoreClassique());
    }
}
