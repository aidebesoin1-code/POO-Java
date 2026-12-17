// TP10/Tournoi.java
import java.util.HashSet;

public abstract class Tournoi implements Identifiable {

    private String id;
    private String nom;
    private String jeu;
    private int capaciteMax;
    private HashSet<Joueur> participants;
    private StrategieScore strategieScore;

    public Tournoi(String id, String nom, String jeu, int capaciteMax) {
        this.id = id;
        this.nom = nom;
        this.jeu = jeu;
        this.capaciteMax = capaciteMax;
        this.participants = new HashSet<>();
    }

    @Override
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getJeu() {
        return jeu;
    }

    public void setJeu(String jeu) {
        this.jeu = jeu;
    }

    public int getCapaciteMax() {
        return capaciteMax;
    }

    public void setCapaciteMax(int capaciteMax) {
        this.capaciteMax = capaciteMax;
    }

    public HashSet<Joueur> getParticipants() {
        return participants;
    }

    public void setParticipants(HashSet<Joueur> participants) {
        this.participants = participants;
    }

    public abstract String getRegles();

    public StrategieScore getStrategieScore() {
        return strategieScore;
    }

    public void setStrategieScore(StrategieScore strategieScore) {
        this.strategieScore = strategieScore;
    }

    public int calculerPoints(int scoreJoueur, int scoreAdversaire) {
        if (strategieScore == null) {
            throw new IllegalStateException("Aucune strategie de score definie pour " + nom + ".");
        }
        return strategieScore.calculerPoints(scoreJoueur, scoreAdversaire);
    }

    public void inscrireJoueur(Joueur joueur) throws CapaciteDepasseeException {
        if (participants.contains(joueur)) {
            System.out.println("Inscription de " + joueur.getPseudo() + " refusee : deja inscrit.");
            return;
        }
        if (participants.size() >= capaciteMax) {
            throw new CapaciteDepasseeException("Inscription de " + joueur.getPseudo()
                    + " refusee : le tournoi " + nom + " est complet (" + capaciteMax + " joueurs).");
        }
        participants.add(joueur);
        System.out.println("Inscription de " + joueur.getPseudo() + " acceptee.");
    }

    public void desinscrireJoueur(String id) {
        boolean supprime = participants.removeIf(joueur -> joueur.getId().equals(id));
        if (supprime) {
            System.out.println("Joueur " + id + " desinscrit.");
        } else {
            System.out.println("Aucun joueur inscrit avec l'id " + id + ".");
        }
    }

    public void afficherParticipants() {
        System.out.println("Participants du tournoi " + nom + " (" + jeu + ") : "
                + nombreParticipants() + "/" + capaciteMax);
        for (Joueur joueur : participants) {
            joueur.afficherInformations();
        }
    }

    public int nombreParticipants() {
        return participants.size();
    }
}
