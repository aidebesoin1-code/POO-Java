package hotel;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.FontUIResource;
import javax.swing.table.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.*;

/**
 * Charte graphique de l'application : bleu (identite), vert (actions positives), orange (attention / accent).
 * Utilisation : Theme.installer() dans Main, puis Theme.appliquer(this, "Titre") a la fin du constructeur d'une JFrame.
 */
public final class Theme {
    public static final Color BLEU = new Color(0x1E5AA8);
    public static final Color BLEU_CLAIR = new Color(0xE8F1FB);
    public static final Color VERT = new Color(0x2E9E5B);
    public static final Color ORANGE = new Color(0xF28C28);
    public static final Color ORANGE_CLAIR = new Color(0xFFE2C2);
    public static final Color TEXTE = new Color(0x22303F);
    public static final Color GRIS = new Color(0x5F6B7A);
    public static final Color ROUGE = new Color(0xC0392B);
    private static final String COULEUR_BASE = "theme.couleurBase";

    private Theme() {}

    /** A appeler une fois, avant de creer la premiere fenetre. */
    public static void installer() {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception e) { /* on garde le look par defaut */ }
        Font normal = new Font("SansSerif", Font.PLAIN, 13);
        Font gras = normal.deriveFont(Font.BOLD);
        for (String k : new String[]{"Label.font", "TextField.font", "PasswordField.font", "ComboBox.font",
                "Table.font", "OptionPane.messageFont", "TitledBorder.font"})
            UIManager.put(k, new FontUIResource(normal));
        UIManager.put("Button.font", new FontUIResource(gras));
        UIManager.put("Panel.background", BLEU_CLAIR);
        UIManager.put("OptionPane.background", BLEU_CLAIR);
        UIManager.put("OptionPane.messageForeground", TEXTE);
        UIManager.put("Label.foreground", TEXTE);
        UIManager.put("Button.background", BLEU);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.select", BLEU.darker());
        UIManager.put("Button.focus", new Color(0, 0, 0, 0));
        UIManager.put("TextField.selectionBackground", ORANGE_CLAIR);
        UIManager.put("TextField.selectionForeground", TEXTE);
        UIManager.put("PasswordField.selectionBackground", ORANGE_CLAIR);
        UIManager.put("PasswordField.selectionForeground", TEXTE);
    }

    /** Habille toute la fenetre. Si titreBandeau != null, ajoute un bandeau bleu en haut (si la place est libre). */
    public static void appliquer(JFrame f, String titreBandeau) {
        f.getContentPane().setBackground(BLEU_CLAIR);
        if (titreBandeau != null && f.getContentPane().getLayout() instanceof BorderLayout) {
            BorderLayout bl = (BorderLayout) f.getContentPane().getLayout();
            if (bl.getLayoutComponent(BorderLayout.NORTH) == null) f.add(bandeau(titreBandeau), BorderLayout.NORTH);
        }
        styliser(f.getContentPane());
        f.revalidate();
    }

    private static JComponent bandeau(String titre) {
        JLabel l = new JLabel(titre, SwingConstants.LEFT);
        l.setOpaque(true);
        l.setBackground(BLEU);
        l.setForeground(Color.WHITE);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 20f));
        l.setBorder(new EmptyBorder(14, 20, 14, 20));
        JPanel p = new JPanel(new BorderLayout());
        p.add(l, BorderLayout.CENTER);
        p.setBorder(new MatteBorder(0, 0, 4, 0, ORANGE));
        return p;
    }

    // ---------------------------------------------------------------- parcours recursif

    private static void styliser(Component c) {
        if (c instanceof JTable) { styliserTable((JTable) c); return; }
        if (c instanceof JButton) styliserBouton((JButton) c);
        else if (c instanceof JTextComponent) styliserChamp((JTextComponent) c);
        else if (c instanceof JComboBox) { c.setBackground(Color.WHITE); c.setForeground(TEXTE); }
        else if (c instanceof JLabel) {
            JLabel l = (JLabel) c;
            // on ne touche pas aux libelles deja colores (ex : message d'avertissement rouge)
            if (l.getForeground().equals(UIManager.getColor("Label.foreground")) && !l.isOpaque()) l.setForeground(TEXTE);
        } else if (c instanceof JScrollPane) {
            ((JScrollPane) c).setBorder(new LineBorder(BLEU, 1));
            ((JScrollPane) c).getViewport().setBackground(Color.WHITE);
        } else if (c instanceof JPanel) {
            JPanel p = (JPanel) c;
            if (!(p.getBackground().equals(BLEU) || p.getBorder() instanceof MatteBorder)) p.setBackground(BLEU_CLAIR);
            if (p.getBorder() instanceof TitledBorder) {
                TitledBorder tb = (TitledBorder) p.getBorder();
                tb.setTitleColor(BLEU);
                tb.setTitleFont(tb.getTitleFont().deriveFont(Font.BOLD));
                tb.setBorder(new LineBorder(BLEU, 1, true));
            }
        }
        if (c instanceof Container) for (Component enfant : ((Container) c).getComponents()) styliser(enfant);
    }

    // ---------------------------------------------------------------- boutons

    private static Color couleurPour(String texte) {
        String t = texte == null ? "" : texte.toLowerCase();
        if (t.contains("ajouter") || t.contains("creer") || t.contains("se connecter") || t.contains("enregistrer")) return VERT;
        if (t.contains("supprimer") || t.contains("annuler") || t.contains("deconnexion")) return ORANGE;
        return BLEU;
    }

    private static void styliserBouton(JButton b) {
        if (b.getClientProperty(COULEUR_BASE) != null) return;   // deja habille
        Color base = couleurPour(b.getText());
        b.putClientProperty(COULEUR_BASE, base);
        b.setBackground(base);
        b.setForeground(Color.WHITE);
        b.setFont(b.getFont().deriveFont(Font.BOLD));
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(8, 16, 8, 16));
        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { b.setBackground(base.darker()); }
            @Override public void mouseExited(MouseEvent e) { b.setBackground(base); }
        });
    }

    // ---------------------------------------------------------------- champs de saisie

    private static Border bordureChamp(Color liseré) {
        return new CompoundBorder(new LineBorder(liseré, 1), new EmptyBorder(4, 6, 4, 6));
    }

    private static void styliserChamp(JTextComponent t) {
        t.setBackground(Color.WHITE);
        t.setForeground(TEXTE);
        t.setCaretColor(BLEU);
        t.setBorder(bordureChamp(new Color(0xA9C4E4)));
        t.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { t.setBorder(bordureChamp(ORANGE)); }
            @Override public void focusLost(FocusEvent e) { t.setBorder(bordureChamp(new Color(0xA9C4E4))); }
        });
    }

    // ---------------------------------------------------------------- tableau

    private static Color couleurStatut(String s) {
        switch (s) {
            case "CONFIRMEE": return VERT;
            case "EN_ATTENTE": return ORANGE;
            case "EN_COURS": return BLEU;
            case "TERMINEE": return GRIS;
            case "ANNULEE": return ROUGE;
            default: return null;
        }
    }

    private static void styliserTable(JTable t) {
        t.setRowHeight(28);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(ORANGE_CLAIR);
        t.setSelectionForeground(TEXTE);
        t.setFillsViewportHeight(true);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setPreferredSize(new Dimension(0, 32));
        t.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(tb, v, false, false, r, c);
                setOpaque(true);
                setBackground(BLEU);
                setForeground(Color.WHITE);
                setFont(getFont().deriveFont(Font.BOLD));
                setHorizontalAlignment(SwingConstants.LEFT);
                setBorder(new CompoundBorder(new MatteBorder(0, 0, 3, 0, ORANGE), new EmptyBorder(0, 8, 0, 8)));
                return this;
            }
        });
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean f, int r, int c) {
                super.getTableCellRendererComponent(tb, v, sel, false, r, c);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                if (!sel) setBackground(r % 2 == 0 ? Color.WHITE : BLEU_CLAIR);
                setForeground(TEXTE);
                setFont(tb.getFont());
                Color cs = v == null ? null : couleurStatut(v.toString());
                if (cs != null) { setForeground(cs); setFont(tb.getFont().deriveFont(Font.BOLD)); }
                return this;
            }
        });
    }
}
