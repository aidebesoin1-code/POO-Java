// TP10/Championnat.java
import java.util.HashMap;

public abstract class Championnat implements Identifiable, ObservateurRencontre {

    private String id;
    private String nom;
    private StrategieScore strategieScore;
    private Gestionnaire<Etablissement> etablissements = new Gestionnaire<>();
    private HashMap<String, Integer> classement = new HashMap<>();

    protected Championnat(String id, String nom, StrategieScore strategieScore) {
        this.id = id;
        this.nom = nom;
        this.strategieScore = strategieScore;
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

    public StrategieScore getStrategieScore() {
        return strategieScore;
    }

    public void setStrategieScore(StrategieScore strategieScore) {
        this.strategieScore = strategieScore;
    }

    public Gestionnaire<Etablissement> getEtablissements() {
        return etablissements;
    }

    public void setEtablissements(Gestionnaire<Etablissement> etablissements) {
        this.etablissements = etablissements;
    }

    public HashMap<String, Integer> getClassement() {
        return classement;
    }

    public void setClassement(HashMap<String, Integer> classement) {
        this.classement = classement;
    }

    public void inscrireEtablissement(Etablissement etablissement) throws DoublonException {
        if (etablissements.rechercher(etablissement.getId()) != null) {
            throw new DoublonException(etablissement.getNom() + " est deja inscrit au championnat.");
        }
        etablissements.ajouter(etablissement);
    }

    @Override
    public void notifierResultat(Rencontre rencontre) {
        Resultat r = rencontre.getResultat();
        classement.merge(rencontre.getEquipe1().getNom(),
                strategieScore.calculerPoints(r.getScoreJoueur1(), r.getScoreJoueur2()), Integer::sum);
        classement.merge(rencontre.getEquipe2().getNom(),
                strategieScore.calculerPoints(r.getScoreJoueur2(), r.getScoreJoueur1()), Integer::sum);
        System.out.println("[" + nom + "] " + rencontre.getEquipe1().getNom() + " "
                + r.getScoreJoueur1() + " - " + r.getScoreJoueur2() + " " + rencontre.getEquipe2().getNom());
    }

    public void afficherClassement() {
        System.out.println("Classement - " + nom + " :");
        classement.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                .forEach(e -> System.out.println("  " + e.getKey() + " : " + e.getValue() + " point(s)"));
    }
}
