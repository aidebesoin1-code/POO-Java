// TP10/Etablissement.java
public class Etablissement implements Identifiable {

    private String id;
    private String nom;
    private Gestionnaire<Equipe> equipes = new Gestionnaire<>();

    public Etablissement(String id, String nom) {
        this.id = id;
        this.nom = nom;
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

    public Gestionnaire<Equipe> getEquipes() {
        return equipes;
    }

    public void setEquipes(Gestionnaire<Equipe> equipes) {
        this.equipes = equipes;
    }

    public void ajouterEquipe(Equipe equipe) throws DoublonException {
        if (equipes.rechercher(equipe.getId()) != null) {
            throw new DoublonException("L'equipe " + equipe.getId() + " existe deja dans " + nom + ".");
        }
        equipes.ajouter(equipe);
    }
}
