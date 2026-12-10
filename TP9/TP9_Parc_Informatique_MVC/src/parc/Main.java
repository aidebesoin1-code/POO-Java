package parc;

import parc.controller.EquipementController;
import parc.repository.CsvEquipementRepository;
import parc.service.EquipementService;
import parc.view.GestionEquipementsFrame;

import javax.swing.SwingUtilities;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Point d'entree : assemble Modele / Vue / Controleur. Argument optionnel : chemin du fichier CSV. */
public class Main {
    public static void main(String[] args) {
        Path fichier = args.length > 0 ? Paths.get(args[0]) : Paths.get("data", "equipements.csv");
        SwingUtilities.invokeLater(() -> {
            EquipementService service = new EquipementService(new CsvEquipementRepository(fichier));
            GestionEquipementsFrame vue = new GestionEquipementsFrame();
            new EquipementController(vue, service).demarrer();
        });
    }
}
