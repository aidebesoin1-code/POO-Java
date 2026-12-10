package parc.service;

import parc.model.StatutEquipement;

/** Donnees brutes (texte) saisies dans le formulaire, avant validation. */
public final class SaisieEquipement {
    public final String reference, designation, categorie, prix, date;
    public final StatutEquipement statut;

    public SaisieEquipement(String reference, String designation, String categorie,
                            String prix, String date, StatutEquipement statut) {
        this.reference = reference;
        this.designation = designation;
        this.categorie = categorie;
        this.prix = prix;
        this.date = date;
        this.statut = statut;
    }
}
