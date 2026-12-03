package hotel;
public class Client {
    private String id, nom, email, motDePasse;
    public Client(String id,String nom,String email,String motDePasse){this.id=id;this.nom=nom;this.email=email;this.motDePasse=motDePasse;}
    public String getId(){return id;} public String getNom(){return nom;} public String getEmail(){return email;}
    public String getMotDePasse(){return motDePasse;}
    public void setNom(String v){nom=v;} public void setEmail(String v){email=v;}
    public void setMotDePasse(String v){motDePasse=v;}
    public String toString(){return nom+" ("+email+")";}
}
