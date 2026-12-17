// TP10/ScoreCompetitif.java
public class ScoreCompetitif implements StrategieScore {

    @Override
    public int calculerPoints(int scoreJoueur, int scoreAdversaire) {
        if (scoreJoueur > scoreAdversaire) {
            return 5;
        }
        if (scoreJoueur == scoreAdversaire) {
            return 2;
        }
        return -1;
    }
}
