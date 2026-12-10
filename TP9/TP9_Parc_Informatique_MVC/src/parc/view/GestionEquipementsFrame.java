package parc.view;

import parc.model.Equipement;
import parc.model.StatistiquesParc;
import parc.model.StatutEquipement;
import parc.service.SaisieEquipement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/**
 * VUE : uniquement de l'affichage et de la lecture des champs.
 * Aucune validation, aucun acces fichier, aucune collection metier.
 */
public class GestionEquipementsFrame extends JFrame {
    private final JTextField id = new JTextField(), reference = new JTextField(), designation = new JTextField(),
            categorie = new JTextField(), prix = new JTextField(), date = new JTextField(LocalDate.now().toString()),
            recherche = new JTextField(20);
    private final JComboBox<StatutEquipement> statut = new JComboBox<>(StatutEquipement.values());
    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{"ID", "Reference", "Designation", "Categorie", "Prix (DH)", "Date achat", "Statut"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
        @Override public Class<?> getColumnClass(int c) { return c == 0 ? Integer.class : c == 4 ? Double.class : String.class; }
    };
    private final JTable table = new JTable(modele);
    private final JButton ajouter = new JButton("Ajouter"), modifier = new JButton("Modifier"),
            supprimer = new JButton("Supprimer"), vider = new JButton("Vider formulaire"),
            chercher = new JButton("Rechercher"), tout = new JButton("Tout afficher"),
            statistiques = new JButton("Statistiques");

    public GestionEquipementsFrame() {
        super("Gestion du parc informatique - MVC");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1150, 670);
        setLocationRelativeTo(null);

        JPanel form = new JPanel(new GridLayout(5, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Equipement"));
        id.setEditable(false);
        form.add(new JLabel("ID (auto)")); form.add(id);
        form.add(new JLabel("Reference")); form.add(reference);
        form.add(new JLabel("Designation")); form.add(designation);
        form.add(new JLabel("Categorie")); form.add(categorie);
        form.add(new JLabel("Prix achat")); form.add(prix);
        form.add(new JLabel("Date achat AAAA-MM-JJ")); form.add(date);
        form.add(new JLabel("Statut")); form.add(statut);
        form.add(new JLabel("")); form.add(new JLabel(""));
        form.add(ajouter); form.add(modifier); form.add(supprimer); form.add(vider);

        JPanel nord = new JPanel(new BorderLayout());
        nord.setBorder(BorderFactory.createEmptyBorder(6, 6, 0, 6));
        nord.add(form, BorderLayout.CENTER);
        JPanel outils = new JPanel(new FlowLayout(FlowLayout.LEFT));
        outils.add(new JLabel("Reference ou designation"));
        outils.add(recherche);
        outils.add(chercher); outils.add(tout); outils.add(statistiques);
        nord.add(outils, BorderLayout.SOUTH);

        add(nord, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        // Prix affiche sans separateur de milliers ambigu (ex. 8500.00), tri numerique conserve.
        table.getColumnModel().getColumn(4).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            { setHorizontalAlignment(SwingConstants.RIGHT); }
            @Override protected void setValue(Object v) {
                setText(v instanceof Number ? String.format(Locale.ROOT, "%.2f", ((Number) v).doubleValue()) : "");
            }
        });
        getRootPane().setDefaultButton(chercher);
    }

    // ---------- enregistrement des ecouteurs (le controleur fournit le comportement) ----------
    public void onAjouter(Runnable r) { ajouter.addActionListener(e -> r.run()); }
    public void onModifier(Runnable r) { modifier.addActionListener(e -> r.run()); }
    public void onSupprimer(Runnable r) { supprimer.addActionListener(e -> r.run()); }
    public void onViderFormulaire(Runnable r) { vider.addActionListener(e -> r.run()); }
    public void onRechercher(Runnable r) { chercher.addActionListener(e -> r.run()); }
    public void onToutAfficher(Runnable r) { tout.addActionListener(e -> r.run()); }
    public void onStatistiques(Runnable r) { statistiques.addActionListener(e -> r.run()); }
    public void onSelection(Runnable r) {
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) r.run();
        });
    }

    // ---------- lecture de l'etat de la vue ----------
    public SaisieEquipement lireSaisie() {
        return new SaisieEquipement(reference.getText(), designation.getText(), categorie.getText(),
                prix.getText(), date.getText(), (StatutEquipement) statut.getSelectedItem());
    }

    /** Identifiant de l'equipement charge dans le formulaire, ou null si aucun. */
    public Integer getIdFormulaire() {
        String t = id.getText().trim();
        return t.isEmpty() ? null : Integer.valueOf(t);
    }

    /** Identifiant de la ligne selectionnee dans le tableau, ou null si aucune. */
    public Integer getIdLigneSelectionnee() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        return (Integer) modele.getValueAt(table.convertRowIndexToModel(row), 0);
    }

    public String getTexteRecherche() { return recherche.getText(); }

    // ---------- mise a jour de l'affichage ----------
    public void afficherEquipements(List<Equipement> liste) {
        modele.setRowCount(0);
        for (Equipement e : liste) {
            modele.addRow(new Object[]{e.getId(), e.getReference(), e.getDesignation(), e.getCategorie(),
                    e.getPrixAchat(), e.getDateAchat().toString(), e.getStatut().name()});
        }
    }

    public void remplirFormulaire(Equipement e) {
        id.setText(String.valueOf(e.getId()));
        reference.setText(e.getReference());
        designation.setText(e.getDesignation());
        categorie.setText(e.getCategorie());
        prix.setText(String.valueOf(e.getPrixAchat()));
        date.setText(e.getDateAchat().toString());
        statut.setSelectedItem(e.getStatut());
    }

    public void viderFormulaire() {
        id.setText(""); reference.setText(""); designation.setText(""); categorie.setText(""); prix.setText("");
        date.setText(LocalDate.now().toString());
        statut.setSelectedItem(StatutEquipement.DISPONIBLE);
        table.clearSelection();
    }

    public void viderRecherche() { recherche.setText(""); }

    public void setEditionActive(boolean actif) {
        ajouter.setEnabled(actif); modifier.setEnabled(actif); supprimer.setEnabled(actif);
    }

    // ---------- dialogues ----------
    public void afficherStatistiques(StatistiquesParc s) {
        String message = "Total : " + s.getTotal()
                + "\nDisponibles : " + s.getNombre(StatutEquipement.DISPONIBLE)
                + "\nAffectes : " + s.getNombre(StatutEquipement.AFFECTE)
                + "\nMaintenance : " + s.getNombre(StatutEquipement.EN_MAINTENANCE)
                + "\nHors service : " + s.getNombre(StatutEquipement.HORS_SERVICE)
                + "\nValeur : " + String.format(Locale.FRANCE, "%.2f", s.getValeurTotale()) + " DH";
        JOptionPane.showMessageDialog(this, message, "Statistiques", JOptionPane.INFORMATION_MESSAGE);
    }

    public void afficherErreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    public void afficherInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    public boolean confirmer(String message) {
        return JOptionPane.showConfirmDialog(this, message, "Confirmation", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }
}
