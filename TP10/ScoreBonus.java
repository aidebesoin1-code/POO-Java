// TP10/ScoreBonus.java
public class ScoreBonus implements StrategieScore {

    @Override
    public int calculerPoints(int scoreJoueur, int scoreAdversaire) {
        if (scoreJoueur > scoreAdversaire) {
            // Bonus de 2 points si la victoire est obtenue sans encaisser
            if (scoreAdversaire == 0) {
                return 5;
            }
            return 3;
        }
        if (scoreJoueur == scoreAdversaire) {
            return 1;
        }
        return 0;
    }
}
