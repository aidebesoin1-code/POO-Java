// TP10/Joueur.java
public class Joueur {

    private String id;
    private String pseudo;
    private String email;
    private int classement;

    public Joueur(String id, String pseudo, String email, int classement) {
        this.id = id;
        this.pseudo = pseudo;
        this.email = email;
        this.classement = classement;
    }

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
        this.classement = classement;
    }
}
