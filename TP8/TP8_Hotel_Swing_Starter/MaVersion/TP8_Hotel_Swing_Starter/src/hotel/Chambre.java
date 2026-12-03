package hotel;

public class Chambre {
    private int numero;
    private String type;
    private int capacite;
    private double prixParNuit;

    public Chambre(int numero, String type, int capacite, double prixParNuit) {
        this.numero = numero;
        this.type = type;
        this.capacite = capacite;
        this.prixParNuit = prixParNuit;
    }

    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getCapacite() { return capacite; }
    public void setCapacite(int capacite) { this.capacite = capacite; }

    public double getPrixParNuit() { return prixParNuit; }
    public void setPrixParNuit(double prixParNuit) { this.prixParNuit = prixParNuit; }

    /** Format fichier : numero;type;capacite;prixParNuit */
    public String toFileLine() {
        return numero + ";" + type + ";" + capacite + ";" + prixParNuit;
    }

    /** @throws IllegalArgumentException si la ligne est mal formée */
    public static Chambre fromFileLine(String line) {
        if (line == null) {
            throw new IllegalArgumentException("Ligne nulle");
        }
        String[] p = line.split(";", -1);
        if (p.length != 4) {
            throw new IllegalArgumentException("Ligne chambre invalide : " + line);
        }
        try {
            return new Chambre(
                    Integer.parseInt(p[0].trim()),
                    p[1].trim(),
                    Integer.parseInt(p[2].trim()),
                    Double.parseDouble(p[3].trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Nombre invalide : " + line, e);
        }
    }

    @Override
    public String toString() {
        return "Chambre " + numero + " (" + type + ", " + capacite + " pers.)";
    }
}
