package parc;

import parc.model.Equipement;
import parc.model.StatistiquesParc;
import parc.model.StatutEquipement;
import parc.repository.CsvEquipementRepository;
import parc.repository.StockageException;
import parc.service.EquipementService;
import parc.service.SaisieEquipement;
import parc.service.ValidationException;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/** Tests sans dependance externe : java -cp out:out-tests parc.TestsParc */
public class TestsParc {
    private static int ok = 0, ko = 0;
    private static final LocalDate JOUR = LocalDate.of(2026, 6, 1);

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("parc-test");
        Path csv = dir.resolve("data").resolve("equipements.csv");
        CsvEquipementRepository repo = new CsvEquipementRepository(csv);
        EquipementService s = new EquipementService(repo, () -> JOUR);

        s.charger();
        verifie("fichier absent -> liste vide et fichier cree", s.tous().isEmpty() && Files.exists(csv));

        Equipement a = s.ajouter(saisie("PC001", "Dell", "Portable", "8500", "2025-09-12", StatutEquipement.AFFECTE));
        Equipement b = s.ajouter(saisie("pc002", "HP", "Fixe", "6200,50", "2025-10-03", StatutEquipement.DISPONIBLE));
        verifie("ids auto 1 et 2", a.getId() == 1 && b.getId() == 2);
        verifie("prix avec virgule accepte", b.getPrixAchat() == 6200.5);

        leve("reference en double (insensible a la casse)", () -> s.ajouter(saisie("PC002", "X", "Y", "10", "2025-01-01", StatutEquipement.DISPONIBLE)));
        leve("champ vide", () -> s.ajouter(saisie("", "X", "Y", "10", "2025-01-01", StatutEquipement.DISPONIBLE)));
        leve("point-virgule interdit", () -> s.ajouter(saisie("R;1", "X", "Y", "10", "2025-01-01", StatutEquipement.DISPONIBLE)));
        leve("retour chariot interdit", () -> s.ajouter(saisie("R1", "X\rZ", "Y", "10", "2025-01-01", StatutEquipement.DISPONIBLE)));
        leve("prix negatif", () -> s.ajouter(saisie("R1", "X", "Y", "-5", "2025-01-01", StatutEquipement.DISPONIBLE)));
        leve("prix zero", () -> s.ajouter(saisie("R1", "X", "Y", "0", "2025-01-01", StatutEquipement.DISPONIBLE)));
        leve("prix NaN", () -> s.ajouter(saisie("R1", "X", "Y", "NaN", "2025-01-01", StatutEquipement.DISPONIBLE)));
        leve("prix texte", () -> s.ajouter(saisie("R1", "X", "Y", "abc", "2025-01-01", StatutEquipement.DISPONIBLE)));
        leve("date invalide", () -> s.ajouter(saisie("R1", "X", "Y", "10", "12/01/2025", StatutEquipement.DISPONIBLE)));
        leve("date future", () -> s.ajouter(saisie("R1", "X", "Y", "10", "2026-06-02", StatutEquipement.DISPONIBLE)));
        verifie("aucun ajout invalide n'a modifie la liste", s.tous().size() == 2);

        s.modifier(2, saisie("PC002", "HP ProDesk", "Fixe", "6300", "2025-10-03", StatutEquipement.EN_MAINTENANCE));
        verifie("modification (meme reference autorisee)", s.trouver(2).get().getDesignation().equals("HP ProDesk"));
        leve("modifier un id inconnu", () -> s.modifier(99, saisie("Z", "Z", "Z", "1", "2025-01-01", StatutEquipement.DISPONIBLE)));
        leve("modifier vers une reference existante", () -> s.modifier(2, saisie("pc001", "HP", "Fixe", "1", "2025-01-01", StatutEquipement.DISPONIBLE)));

        leve("suppression d'un equipement affecte", () -> s.supprimer(1));
        s.supprimer(2);
        verifie("suppression ok", s.tous().size() == 1);
        Equipement c = s.ajouter(saisie("PC003", "Lenovo ThinkPad", "Portable", "9900", "2026-02-14", StatutEquipement.DISPONIBLE));
        verifie("id = max + 1 apres suppression", c.getId() == 2);

        verifie("recherche par designation", s.rechercher("lenovo").size() == 1);
        verifie("recherche par reference", s.rechercher("PC00").size() == 2);
        verifie("recherche vide = tout", s.rechercher("  ").size() == 2);
        StatistiquesParc st = s.statistiques();
        verifie("statistiques", st.getTotal() == 2 && st.getNombre(StatutEquipement.AFFECTE) == 1
                && st.getNombre(StatutEquipement.DISPONIBLE) == 1 && st.getValeurTotale() == 18400.0);

        // persistance : un nouveau service relit exactement les memes donnees
        EquipementService s2 = new EquipementService(new CsvEquipementRepository(csv), () -> JOUR);
        s2.charger();
        verifie("rechargement depuis le CSV", s2.tous().size() == 2 && s2.trouver(2).get().getReference().equals("PC003"));

        // fichier fourni avec le TP
        Path fourni = Path.of("data", "equipements.csv");
        if (Files.exists(fourni)) {
            EquipementService s3 = new EquipementService(new CsvEquipementRepository(fourni), () -> JOUR);
            s3.charger();
            verifie("fichier data/equipements.csv fourni : 8 equipements", s3.tous().size() == 8);
        }

        // fichiers corrompus : erreur explicite, jamais d'ecrasement
        erreurChargement(dir, "7 colonnes", "id;reference;designation;categorie;prix;date;statut\n1;A;B;C;10\n");
        erreurChargement(dir, "statut inconnu", "1;A;B;C;10;2025-01-01;INCONNU\n");
        erreurChargement(dir, "id en double", "1;A;B;C;10;2025-01-01;AFFECTE\n1;D;E;F;10;2025-01-01;AFFECTE\n");
        Path bom = dir.resolve("bom.csv");
        Files.write(bom, "\uFEFFid;reference;designation;categorie;prix;date;statut\r\n1;A;B;C;10;2025-01-01;AFFECTE\r\n".getBytes(StandardCharsets.UTF_8));
        verifie("fichier avec BOM et CRLF lisible", new CsvEquipementRepository(bom).charger().size() == 1);

        // echec d'ecriture : l'etat en memoire est restaure
        Path bloque = dir.resolve("bloque");
        Files.createFile(bloque); // un fichier a la place du dossier -> ecriture impossible
        EquipementService s4 = new EquipementService(new CsvEquipementRepository(bloque.resolve("x.csv")), () -> JOUR);
        try {
            s4.ajouter(saisie("R1", "X", "Y", "10", "2025-01-01", StatutEquipement.DISPONIBLE));
            verifie("echec d'ecriture signale", false);
        } catch (StockageException ex) {
            verifie("echec d'ecriture signale et ajout annule", s4.tous().isEmpty());
        }

        System.out.println("\n" + ok + " tests reussis, " + ko + " echecs");
        if (ko > 0) System.exit(1);
    }

    private static SaisieEquipement saisie(String ref, String des, String cat, String prix, String date, StatutEquipement st) {
        return new SaisieEquipement(ref, des, cat, prix, date, st);
    }

    private interface Code { void run() throws Exception; }

    private static void leve(String nom, Code c) {
        try { c.run(); verifie(nom + " (exception attendue)", false); }
        catch (ValidationException ex) { verifie(nom + " -> \"" + ex.getMessage() + "\"", true); }
        catch (Exception ex) { verifie(nom + " (mauvaise exception " + ex + ")", false); }
    }

    private static void erreurChargement(Path dir, String nom, String contenu) throws Exception {
        Path f = dir.resolve("corrompu.csv");
        Files.write(f, contenu.getBytes(StandardCharsets.UTF_8));
        try { new CsvEquipementRepository(f).charger(); verifie("fichier corrompu : " + nom, false); }
        catch (StockageException ex) { verifie("fichier corrompu : " + nom + " -> " + ex.getMessage(), true); }
    }

    private static void verifie(String nom, boolean condition) {
        if (condition) ok++; else ko++;
        System.out.println((condition ? "[OK]  " : "[KO]  ") + nom);
    }
}
