// TP10/ChampionnatFactory.java
public class ChampionnatFactory {

    public static Championnat creerChampionnat(String type, String id, String nom) {
        switch (type) {
            case "CLASSIQUE":
                return new ChampionnatClassique(id, nom);
            case "COMPETITIF":
                return new ChampionnatCompetitif(id, nom);
            default:
                throw new IllegalArgumentException("Type de championnat inconnu : " + type);
        }
    }
}
