package parc.model;

import java.time.LocalDate;
import java.util.Objects;

/** Entite metier : un equipement du parc informatique (objet immuable). */
public final class Equipement {
    private final int id;
    private final String reference;
    private final String designation;
    private final String categorie;
    private final double prixAchat;
    private final LocalDate dateAchat;
    private final StatutEquipement statut;

    public Equipement(int id, String reference, String designation, String categorie,
                      double prixAchat, LocalDate dateAchat, StatutEquipement statut) {
        this.id = id;
        this.reference = Objects.requireNonNull(reference);
        this.designation = Objects.requireNonNull(designation);
        this.categorie = Objects.requireNonNull(categorie);
        this.prixAchat = prixAchat;
        this.dateAchat = Objects.requireNonNull(dateAchat);
        this.statut = Objects.requireNonNull(statut);
    }

    public int getId() { return id; }
    public String getReference() { return reference; }
    public String getDesignation() { return designation; }
    public String getCategorie() { return categorie; }
    public double getPrixAchat() { return prixAchat; }
    public LocalDate getDateAchat() { return dateAchat; }
    public StatutEquipement getStatut() { return statut; }

    @Override public boolean equals(Object o) {
        return o instanceof Equipement && ((Equipement) o).id == id;
    }
    @Override public int hashCode() { return Integer.hashCode(id); }
    @Override public String toString() { return reference + " - " + designation; }
}
