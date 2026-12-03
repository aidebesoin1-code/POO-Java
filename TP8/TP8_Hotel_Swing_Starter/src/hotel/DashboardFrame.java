package hotel;
import javax.swing.*; import javax.swing.table.DefaultTableModel; import java.awt.*;
import java.time.LocalDate; import java.time.format.DateTimeParseException;
public class DashboardFrame extends JFrame {
    private final HotelService service; private final Client client;
    private final JTextField id=new JTextField(), chambre=new JTextField("101"), personnes=new JTextField("2"),
        arrivee=new JTextField("2027-01-10"), depart=new JTextField("2027-01-12"), recherche=new JTextField();
    private final JComboBox<Statut> statut=new JComboBox<>(Statut.values());
    private final DefaultTableModel modele=new DefaultTableModel(new String[]{"ID","Chambre","Personnes","Arrivee","Depart","Statut"},0){
        public boolean isCellEditable(int r,int c){return false;}};
    private final JTable table=new JTable(modele);
    public DashboardFrame(HotelService service,Client client){super("Hotel - Reservations de "+client.getNom());
        this.service=service;this.client=client;setDefaultCloseOperation(EXIT_ON_CLOSE);setSize(1040,650);setLocationRelativeTo(null);
        JPanel form=new JPanel(new GridLayout(4,4,8,8));form.setBorder(BorderFactory.createTitledBorder("Formulaire reservation"));
        form.add(new JLabel("ID (modif/suppression)"));form.add(id);form.add(new JLabel("Numero chambre"));form.add(chambre);
        form.add(new JLabel("Personnes"));form.add(personnes);form.add(new JLabel("Arrivee AAAA-MM-JJ"));form.add(arrivee);
        form.add(new JLabel("Depart AAAA-MM-JJ"));form.add(depart);form.add(new JLabel("Statut cible"));form.add(statut);
        JButton ajouter=new JButton("Ajouter"),modifier=new JButton("Modifier"),supprimer=new JButton("Supprimer"),changer=new JButton("Changer statut");
        form.add(ajouter);form.add(modifier);form.add(supprimer);form.add(changer);
        JPanel haut=new JPanel(new BorderLayout());haut.add(form,BorderLayout.CENTER);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton chercher=new JButton("Rechercher"),actualiser=new JButton("Actualiser"),deconnexion=new JButton("Deconnexion");
        actions.add(new JLabel("ID recherche"));recherche.setColumns(12);actions.add(recherche);actions.add(chercher);
        actions.add(actualiser);actions.add(deconnexion);haut.add(actions,BorderLayout.SOUTH);
        add(haut,BorderLayout.NORTH);add(new JScrollPane(table),BorderLayout.CENTER);
        table.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting() && table.getSelectedRow()>=0){
            int r=table.getSelectedRow();id.setText(""+modele.getValueAt(r,0));chambre.setText(""+modele.getValueAt(r,1));
            personnes.setText(""+modele.getValueAt(r,2));arrivee.setText(""+modele.getValueAt(r,3));
            depart.setText(""+modele.getValueAt(r,4));statut.setSelectedItem(Statut.valueOf(""+modele.getValueAt(r,5)));}});
        ajouter.addActionListener(e->executer(()->service.ajouter(client.getId(),numeroChambre(),nombrePersonnes(),date(arrivee),date(depart))));
        modifier.addActionListener(e->executer(()->{service.modifier(client.getId(),id.getText().trim(),numeroChambre(),nombrePersonnes(),date(arrivee),date(depart));return null;}));
        supprimer.addActionListener(e->{if(JOptionPane.showConfirmDialog(this,"Supprimer cette reservation ?","Confirmation",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)
            executer(()->{service.supprimer(client.getId(),id.getText().trim());return null;});});
        chercher.addActionListener(e->executer(()->{Reservation r=service.rechercher(client.getId(),recherche.getText().trim());
            modele.setRowCount(0);ajouterLigne(r);return r;}));
        actualiser.addActionListener(e->rafraichir());
        changer.addActionListener(e->executer(()->{service.changerStatut(client.getId(),id.getText().trim(),(Statut)statut.getSelectedItem());return null;}));
        deconnexion.addActionListener(e->{new LoginFrame(service).setVisible(true);dispose();});
        rafraichir();
    }
    private int numeroChambre(){return Integer.parseInt(chambre.getText().trim());}
    private int nombrePersonnes(){return Integer.parseInt(personnes.getText().trim());}
    private LocalDate date(JTextField f){return LocalDate.parse(f.getText().trim());}
    private void ajouterLigne(Reservation r){modele.addRow(new Object[]{r.getId(),r.getChambreNumero(),r.getPersonnes(),r.getArrivee(),r.getDepart(),r.getStatut()});}
    private void rafraichir(){try {modele.setRowCount(0);for(Reservation r:service.listerReservations(client.getId())) ajouterLigne(r);
        } catch(StockageException ex){erreur(ex.getMessage());} catch(UnsupportedOperationException ex){/* TODO listerReservations */}}
    @FunctionalInterface private interface Action {Object lancer() throws MetierException,StockageException;}
    private void executer(Action action){try {action.lancer();rafraichir();}
        catch(MetierException ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Regle metier",JOptionPane.WARNING_MESSAGE);}
        catch(StockageException ex){erreur("Probleme technique : "+ex.getMessage());}
        catch(NumberFormatException | DateTimeParseException ex){erreur("Saisie incorrecte : nombres ou dates AAAA-MM-JJ.");}
        catch(UnsupportedOperationException ex){JOptionPane.showMessageDialog(this,"Fonction non implementee : "+ex.getMessage());}}
    private void erreur(String s){JOptionPane.showMessageDialog(this,s,"Erreur",JOptionPane.ERROR_MESSAGE);}
}
