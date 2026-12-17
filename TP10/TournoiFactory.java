// TP10/TournoiFactory.java
public class TournoiFactory {

    public static Tournoi creerTournoi(String type, String id, String nom) {
        switch (type) {
            case "INDIVIDUEL":
                return new TournoiIndividuel(id, nom);
            case "EQUIPE":
                return new TournoiEquipe(id, nom);
            case "ELIMINATION":
                return new TournoiElimination(id, nom);
            default:
                throw new IllegalArgumentException("Type de tournoi inconnu : " + type);
        }
    }
}
