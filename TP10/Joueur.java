// TP10/Joueur.java
public class Joueur implements Identifiable {

    private String id;
    private String pseudo;
    private String email;
    private int classement;

    public Joueur(String id, String pseudo, String email, int classement) {
        this.id = id;
        this.pseudo = pseudo;
        this.email = email;
        setClassement(classement);
    }

    @Override
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPseudo() {
        return pseudo;
    }

    public void setPseudo(String pseudo) {
        this.pseudo = pseudo;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getClassement() {
        return classement;
    }

    public void setClassement(int classement) {
        if (classement < 0) {
            throw new IllegalArgumentException("Le classement doit etre positif ou nul : " + classement);
        }
        this.classement = classement;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Joueur)) return false;
        Joueur autre = (Joueur) obj;
        return id.equals(autre.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public void afficherInformations() {
        System.out.println("ID : " + id + " | Pseudo : " + pseudo
                + " | Email : " + email + " | Classement : " + classement);
    }
}
