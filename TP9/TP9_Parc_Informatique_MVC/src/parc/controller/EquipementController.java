package parc.controller;

import parc.model.Equipement;
import parc.repository.StockageException;
import parc.service.EquipementService;
import parc.service.ValidationException;
import parc.view.GestionEquipementsFrame;

/** CONTROLEUR : relie les evenements de la vue aux operations du service. */
public class EquipementController {
    private final GestionEquipementsFrame vue;
    private final EquipementService service;

    @FunctionalInterface
    private interface Action { void executer() throws Exception; }

    public EquipementController(GestionEquipementsFrame vue, EquipementService service) {
        this.vue = vue;
        this.service = service;
        vue.onAjouter(() -> proteger(this::ajouter));
        vue.onModifier(() -> proteger(this::modifier));
        vue.onSupprimer(() -> proteger(this::supprimer));
        vue.onViderFormulaire(vue::viderFormulaire);
        vue.onRechercher(() -> proteger(this::rechercher));
        vue.onToutAfficher(() -> proteger(this::toutAfficher));
        vue.onStatistiques(() -> proteger(() -> vue.afficherStatistiques(service.statistiques())));
        vue.onSelection(() -> proteger(this::chargerSelection));
    }

    /** Charge les donnees puis affiche la fenetre. */
    public void demarrer() {
        try {
            service.charger();
        } catch (StockageException ex) {
            // On bloque les ecritures pour ne jamais ecraser un fichier illisible.
            vue.setEditionActive(false);
            vue.afficherErreur("Chargement impossible : " + ex.getMessage()
                    + "\nLes modifications sont desactivees pour proteger le fichier.");
        }
        vue.afficherEquipements(service.tous());
        vue.setVisible(true);
    }

    private void ajouter() throws Exception {
        service.ajouter(vue.lireSaisie());
        actualiser();
        vue.afficherInfo("Equipement ajoute.");
    }

    private void modifier() throws Exception {
        service.modifier(idRequis(), vue.lireSaisie());
        actualiser();
        vue.afficherInfo("Equipement modifie.");
    }

    private void supprimer() throws Exception {
        int id = idRequis();
        Equipement e = service.verifierSuppressionPossible(id);
        if (!vue.confirmer("Supprimer " + e.getReference() + " ?")) return;
        service.supprimer(id);
        actualiser();
        vue.afficherInfo("Equipement supprime.");
    }

    private void rechercher() {
        vue.afficherEquipements(service.rechercher(vue.getTexteRecherche()));
    }

    private void toutAfficher() {
        vue.viderRecherche();
        vue.afficherEquipements(service.tous());
    }

    private void chargerSelection() {
        Integer id = vue.getIdLigneSelectionnee();
        if (id != null) service.trouver(id).ifPresent(vue::remplirFormulaire);
    }

    private int idRequis() {
        Integer id = vue.getIdFormulaire();
        if (id == null) throw new ValidationException("Selectionnez un equipement dans le tableau.");
        return id;
    }

    private void actualiser() {
        vue.viderRecherche();
        vue.afficherEquipements(service.tous());
        vue.viderFormulaire();
    }

    private void proteger(Action action) {
        try {
            action.executer();
        } catch (ValidationException ex) {
            vue.afficherErreur(ex.getMessage());
        } catch (StockageException ex) {
            vue.afficherErreur("Erreur de stockage : " + ex.getMessage());
        } catch (Exception ex) {
            vue.afficherErreur("Erreur inattendue : " + ex);
        }
    }
}
