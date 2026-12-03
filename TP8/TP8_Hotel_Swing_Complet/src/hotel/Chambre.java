package hotel;
public class Chambre {
    private int numero,capacite; 
    private String type; 
    private double prix;
    
    public Chambre(int numero,String type,int capacite,double prix){this.numero=numero;this.type=type;this.capacite=capacite;this.prix=prix;}
    public int getNumero(){return numero;} public String getType(){return type;} public int getCapacite(){return capacite;}
    public double getPrix(){return prix;} public String toString(){return numero+" - "+type+" ("+capacite+" pers.)";}
}
