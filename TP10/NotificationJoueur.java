// TP10/NotificationJoueur.java
public class NotificationJoueur implements ObservateurMatch {

    @Override
    public void notifierResultat(Match match) {
        Resultat r = match.getResultat();
        String message = "le match " + match.getId() + " est termine ("
                + r.getScoreJoueur1() + " - " + r.getScoreJoueur2() + ")";
        System.out.println("[Notification] " + match.getJoueur1().getPseudo() + ", " + message);
        System.out.println("[Notification] " + match.getJoueur2().getPseudo() + ", " + message);
    }
}
