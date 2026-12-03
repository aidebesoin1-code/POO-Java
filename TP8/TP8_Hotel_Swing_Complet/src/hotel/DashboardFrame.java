package hotel;
import javax.swing.*; import javax.swing.table.DefaultTableModel; import java.awt.*;
import java.time.LocalDate; import java.time.format.DateTimeParseException;
import java.util.List;
public class DashboardFrame extends JFrame {
    private final HotelService service; private final Client client;
    private final JTextField id=new JTextField(), personnes=new JTextField("2"),
        arrivee=new JTextField("2027-01-10"), depart=new JTextField("2027-01-12"), recherche=new JTextField();
    private final JComboBox<Chambre> chambre=new JComboBox<>();                       // partie 6 : JComboBox
    private final JComboBox<Statut> statut=new JComboBox<>(Statut.values());
    private final JTextField filtreDu=new JTextField(9), filtreAu=new JTextField(9);   // partie 6 : filtres
    private final JComboBox<Object> filtreStatut=new JComboBox<>();
    private final JLabel info=new JLabel(" ");
    private final DefaultTableModel modele=new DefaultTableModel(new String[]{"ID","Chambre","Personnes","Arrivee","Depart","Statut"},0){
        public boolean isCellEditable(int r,int c){return false;}};
    private final JTable table=new JTable(modele);
    public DashboardFrame(HotelService service,Client client){super("Hotel - Reservations de "+client.getNom());
        this.service=service;this.client=client;setDefaultCloseOperation(EXIT_ON_CLOSE);setSize(1100,700);setLocationRelativeTo(null);
        JPanel form=new JPanel(new GridLayout(4,4,8,8));form.setBorder(BorderFactory.createTitledBorder("Formulaire reservation"));
        form.add(new JLabel("ID (modif/suppression)"));form.add(id);form.add(new JLabel("Chambre"));form.add(chambre);
        form.add(new JLabel("Personnes"));form.add(personnes);form.add(new JLabel("Arrivee AAAA-MM-JJ"));form.add(arrivee);
        form.add(new JLabel("Depart AAAA-MM-JJ"));form.add(depart);form.add(new JLabel("Statut cible"));form.add(statut);
        JButton ajouter=new JButton("Ajouter"),modifier=new JButton("Modifier"),supprimer=new JButton("Supprimer"),changer=new JButton("Changer statut");
        form.add(ajouter);form.add(modifier);form.add(supprimer);form.add(changer);
        JPanel haut=new JPanel(new BorderLayout());haut.add(form,BorderLayout.CENTER);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton chercher=new JButton("Rechercher"),actualiser=new JButton("Actualiser"),annuler=new JButton("Annuler la reservation"),
            profil=new JButton("Mon profil"),deconnexion=new JButton("Deconnexion");
        actions.add(new JLabel("ID recherche"));recherche.setColumns(10);actions.add(recherche);actions.add(chercher);
        actions.add(actualiser);actions.add(annuler);actions.add(profil);actions.add(deconnexion);
        JPanel filtres=new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtreStatut.addItem("Tous");for(Statut s:Statut.values()) filtreStatut.addItem(s);
        JButton filtrer=new JButton("Filtrer");
        filtres.add(new JLabel("Sejour du"));filtres.add(filtreDu);filtres.add(new JLabel("au"));filtres.add(filtreAu);
        filtres.add(new JLabel("Statut"));filtres.add(filtreStatut);filtres.add(filtrer);
        filtres.add(new JLabel("(dates AAAA-MM-JJ, facultatives)"));
        JPanel sud=new JPanel(new GridLayout(2,1));sud.add(actions);sud.add(filtres);haut.add(sud,BorderLayout.SOUTH);
        info.setForeground(Color.RED.darker());info.setBorder(BorderFactory.createEmptyBorder(4,8,4,8));
        add(haut,BorderLayout.NORTH);add(new JScrollPane(table),BorderLayout.CENTER);add(info,BorderLayout.SOUTH);
        table.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting() && table.getSelectedRow()>=0){
            int r=table.getSelectedRow();id.setText(""+modele.getValueAt(r,0));selectionnerChambre(Integer.parseInt(""+modele.getValueAt(r,1)));
            personnes.setText(""+modele.getValueAt(r,2));arrivee.setText(""+modele.getValueAt(r,3));
            depart.setText(""+modele.getValueAt(r,4));statut.setSelectedItem(Statut.valueOf(""+modele.getValueAt(r,5)));}});
        ajouter.addActionListener(e->executer(()->service.ajouter(client.getId(),numeroChambre(),nombrePersonnes(),date(arrivee),date(depart)),true));
        modifier.addActionListener(e->executer(()->{service.modifier(client.getId(),id.getText().trim(),numeroChambre(),nombrePersonnes(),date(arrivee),date(depart));return null;},true));
        supprimer.addActionListener(e->{if(JOptionPane.showConfirmDialog(this,"Supprimer cette reservation ?","Confirmation",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)
            executer(()->{service.supprimer(client.getId(),id.getText().trim());return null;},true);});
        annuler.addActionListener(e->{if(JOptionPane.showConfirmDialog(this,"Annuler cette reservation ? Elle restera dans l'historique.","Confirmation",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)
            executer(()->{service.annuler(client.getId(),id.getText().trim());return null;},true);});
        // false : on ne rafraichit pas apres une recherche, sinon le resultat serait immediatement ecrase
        chercher.addActionListener(e->executer(()->{Reservation r=service.rechercher(client.getId(),recherche.getText().trim());
            remplir(List.of(r));return r;},false));
        filtrer.addActionListener(e->executer(()->{List<Reservation> l=service.rechercher(client.getId(),dateOuNull(filtreDu),dateOuNull(filtreAu),statutFiltre());
            remplir(l);return l;},false));
        actualiser.addActionListener(e->{recherche.setText("");filtreDu.setText("");filtreAu.setText("");filtreStatut.setSelectedIndex(0);
            chargerChambres();rafraichir();});
        changer.addActionListener(e->executer(()->{service.changerStatut(client.getId(),id.getText().trim(),(Statut)statut.getSelectedItem());return null;},true));
        profil.addActionListener(e->new ProfilFrame(service,client,()->setTitle("Hotel - Reservations de "+client.getNom())).setVisible(true));
        deconnexion.addActionListener(e->{new LoginFrame(service).setVisible(true);dispose();});
        chargerChambres();rafraichir();
        Theme.appliquer(this,null);
    }
    private void chargerChambres(){
        try {Object choix=chambre.getSelectedItem();chambre.removeAllItems();
            for(Chambre c:service.listerChambres()) chambre.addItem(c);
            if(choix instanceof Chambre) selectionnerChambre(((Chambre)choix).getNumero());
        } catch(StockageException ex){erreur(ex.getMessage());}
    }
    private void selectionnerChambre(int numero){
        for(int i=0;i<chambre.getItemCount();i++) if(chambre.getItemAt(i).getNumero()==numero){chambre.setSelectedIndex(i);return;}
    }
    private int numeroChambre() throws MetierException {
        Chambre c=(Chambre)chambre.getSelectedItem();
        if(c==null) throw new MetierException("Aucune chambre selectionnee.");
        return c.getNumero();
    }
    private int nombrePersonnes(){return Integer.parseInt(personnes.getText().trim());}
    private LocalDate date(JTextField f){return LocalDate.parse(f.getText().trim());}
    private LocalDate dateOuNull(JTextField f){return f.getText().isBlank()?null:LocalDate.parse(f.getText().trim());}
    private Statut statutFiltre(){Object o=filtreStatut.getSelectedItem();return o instanceof Statut?(Statut)o:null;}
    private void ajouterLigne(Reservation r){modele.addRow(new Object[]{r.getId(),r.getChambreNumero(),r.getPersonnes(),r.getArrivee(),r.getDepart(),r.getStatut()});}
    private void remplir(List<Reservation> liste){
        modele.setRowCount(0);for(Reservation r:liste) ajouterLigne(r);
        int n=service.getLignesIgnoreesReservations();   // partie 6 : fichier corrompu
        info.setText(n>0?n+" ligne(s) corrompue(s) ignoree(s) dans reservations.txt (copiees dans reservations.corrompu.txt)":" ");
    }
    private void rafraichir(){try {remplir(service.listerReservations(client.getId()));
        } catch(StockageException ex){erreur(ex.getMessage());}}
    @FunctionalInterface private interface Action {Object lancer() throws MetierException,StockageException;}
    private void executer(Action action,boolean rafraichirApres){try {action.lancer();if(rafraichirApres) rafraichir();}
        catch(MetierException ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Regle metier",JOptionPane.WARNING_MESSAGE);}
        catch(StockageException ex){erreur("Probleme technique : "+ex.getMessage());}
        catch(NumberFormatException | DateTimeParseException ex){erreur("Saisie incorrecte : nombres ou dates AAAA-MM-JJ.");}
        catch(UnsupportedOperationException ex){JOptionPane.showMessageDialog(this,"Fonction non implementee : "+ex.getMessage());}}
    private void erreur(String s){JOptionPane.showMessageDialog(this,s,"Erreur",JOptionPane.ERROR_MESSAGE);}
}
