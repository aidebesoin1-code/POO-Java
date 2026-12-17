// TP10/ScoreClassique.java
public class ScoreClassique implements StrategieScore {

    @Override
    public int calculerPoints(int scoreJoueur, int scoreAdversaire) {
        if (scoreJoueur > scoreAdversaire) {
            return 3;
        }
        if (scoreJoueur == scoreAdversaire) {
            return 1;
        }
        return 0;
    }
}
