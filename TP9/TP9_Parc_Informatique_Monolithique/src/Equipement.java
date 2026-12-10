import java.time.LocalDate;
public class Equipement {
 private int id;private String reference,designation,categorie;private double prixAchat;
 private LocalDate dateAchat;private StatutEquipement statut;
 public Equipement(int id,String reference,String designation,String categorie,double prixAchat,LocalDate dateAchat,StatutEquipement statut){
  this.id=id;this.reference=reference;this.designation=designation;this.categorie=categorie;
  this.prixAchat=prixAchat;this.dateAchat=dateAchat;this.statut=statut;
 }
 public int getId(){return id;}public String getReference(){return reference;}
 public String getDesignation(){return designation;}public String getCategorie(){return categorie;}
 public double getPrixAchat(){return prixAchat;}public LocalDate getDateAchat(){return dateAchat;}
 public StatutEquipement getStatut(){return statut;}
 public void setReference(String v){reference=v;}public void setDesignation(String v){designation=v;}
 public void setCategorie(String v){categorie=v;}public void setPrixAchat(double v){prixAchat=v;}
 public void setDateAchat(LocalDate v){dateAchat=v;}public void setStatut(StatutEquipement v){statut=v;}
}
