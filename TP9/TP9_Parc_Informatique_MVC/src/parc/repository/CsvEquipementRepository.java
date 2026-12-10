package parc.repository;

import parc.model.Equipement;
import parc.model.StatutEquipement;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Persistance dans un fichier CSV (separateur ';', encodage UTF-8). */
public class CsvEquipementRepository implements EquipementRepository {
    private static final String ENTETE = "id;reference;designation;categorie;prix;date;statut";
    private final Path fichier;

    public CsvEquipementRepository(Path fichier) { this.fichier = fichier; }

    @Override
    public List<Equipement> charger() throws StockageException {
        List<Equipement> resultat = new ArrayList<>();
        try {
            Path dossier = fichier.toAbsolutePath().getParent();
            Files.createDirectories(dossier);
            if (!Files.exists(fichier)) {
                Files.write(fichier, List.of(ENTETE), StandardCharsets.UTF_8);
                return resultat;
            }
            List<String> lignes = Files.readAllLines(fichier, StandardCharsets.UTF_8);
            Set<Integer> idsVus = new HashSet<>();
            for (int i = 0; i < lignes.size(); i++) {
                String ligne = lignes.get(i);
                if (i == 0 && ligne.startsWith("\uFEFF")) ligne = ligne.substring(1); // BOM (Excel)
                ligne = ligne.trim();
                if (ligne.isEmpty() || ligne.toLowerCase().startsWith("id;")) continue;
                try {
                    Equipement e = lireLigne(ligne);
                    if (!idsVus.add(e.getId())) throw new IllegalArgumentException("identifiant " + e.getId() + " en double");
                    resultat.add(e);
                } catch (RuntimeException ex) {
                    throw new StockageException("Ligne " + (i + 1) + " invalide : " + ex.getMessage(), ex);
                }
            }
            return resultat;
        } catch (IOException ex) {
            throw new StockageException("Lecture impossible de " + fichier + " : " + ex.getMessage(), ex);
        }
    }

    private Equipement lireLigne(String ligne) {
        String[] t = ligne.split(";", -1);
        if (t.length != 7) throw new IllegalArgumentException("7 colonnes attendues, " + t.length + " trouvees");
        double prix = Double.parseDouble(t[4].trim());
        if (!Double.isFinite(prix) || prix <= 0) throw new IllegalArgumentException("prix invalide");
        return new Equipement(Integer.parseInt(t[0].trim()), t[1], t[2], t[3], prix,
                LocalDate.parse(t[5].trim()), StatutEquipement.valueOf(t[6].trim()));
    }

    @Override
    public void sauvegarder(List<Equipement> equipements) throws StockageException {
        List<String> lignes = new ArrayList<>();
        lignes.add(ENTETE);
        for (Equipement e : equipements) {
            lignes.add(e.getId() + ";" + e.getReference() + ";" + e.getDesignation() + ";" + e.getCategorie() + ";"
                    + e.getPrixAchat() + ";" + e.getDateAchat() + ";" + e.getStatut().name());
        }
        Path temp = null;
        try {
            Path dossier = fichier.toAbsolutePath().getParent();
            Files.createDirectories(dossier);
            temp = Files.createTempFile(dossier, "equip-", ".tmp");
            Files.write(temp, lignes, StandardCharsets.UTF_8);
            try {
                Files.move(temp, fichier, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temp, fichier, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            throw new StockageException("Ecriture impossible de " + fichier + " : " + ex.getMessage(), ex);
        } finally {
            try { if (temp != null) Files.deleteIfExists(temp); } catch (IOException ignored) { }
        }
    }
}
