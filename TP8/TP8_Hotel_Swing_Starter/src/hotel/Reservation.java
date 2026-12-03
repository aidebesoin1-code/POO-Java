package hotel;
import java.time.LocalDate;
public class Reservation {
    private String id,clientId; private int chambreNumero,personnes; private LocalDate arrivee,depart; private Statut statut;
    public Reservation(String id,String clientId,int chambreNumero,int personnes,LocalDate arrivee,LocalDate depart,Statut statut){
        this.id=id;this.clientId=clientId;this.chambreNumero=chambreNumero;this.personnes=personnes;
        this.arrivee=arrivee;this.depart=depart;this.statut=statut;
    }
    public String getId(){return id;} public String getClientId(){return clientId;} public int getChambreNumero(){return chambreNumero;}
    public int getPersonnes(){return personnes;} public LocalDate getArrivee(){return arrivee;}
    public LocalDate getDepart(){return depart;} public Statut getStatut(){return statut;}
    public void setChambreNumero(int n){chambreNumero=n;} public void setPersonnes(int n){personnes=n;}
    public void setArrivee(LocalDate d){arrivee=d;} public void setDepart(LocalDate d){depart=d;}
    public void setStatut(Statut s){statut=s;}
}
