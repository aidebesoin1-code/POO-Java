package hotel;

public class Client {
    private String nom;
    private String email;
    private String motDePasse;

    public Client(String nom, String email, String motDePasse) {
        this.nom = nom;
        this.email = email;
        this.motDePasse = motDePasse;
    }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    /** Format fichier : nom;email;motDePasse */
    public String toFileLine() {
        return nom + ";" + email + ";" + motDePasse;
    }

    /** @throws IllegalArgumentException si la ligne est mal formée */
    public static Client fromFileLine(String line) {
        if (line == null) {
            throw new IllegalArgumentException("Ligne nulle");
        }
        String[] p = line.split(";", -1);
        if (p.length != 3) {
            throw new IllegalArgumentException("Ligne client invalide : " + line);
        }
        return new Client(p[0].trim(), p[1].trim(), p[2].trim());
    }

    @Override
    public String toString() {
        return nom + " (" + email + ")";
    }
}
