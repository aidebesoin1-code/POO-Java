import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/** VERSION INITIALE MONOLITHIQUE : volontairement mal organisee pour le TP MVC.
 * Cette JFrame gere l'interface, les validations, les collections et les fichiers.
 * Le code fonctionne, mais les responsabilites sont melangees.
 */
public class GestionEquipementsFrame extends JFrame {
 private final ArrayList<Equipement> equipements=new ArrayList<>();
 private final Path fichier=Paths.get("data","equipements.csv");
 private final JTextField id=new JTextField(),reference=new JTextField(),designation=new JTextField(),
  categorie=new JTextField(),prix=new JTextField(),date=new JTextField("2026-01-15"),recherche=new JTextField();
 private final JComboBox<StatutEquipement> statut=new JComboBox<>(StatutEquipement.values());
 private final DefaultTableModel modele=new DefaultTableModel(new String[]{"ID","Reference","Designation","Categorie","Prix (DH)","Date achat","Statut"},0){
  @Override public boolean isCellEditable(int row,int col){return false;}
 };
 private final JTable table=new JTable(modele);
 public GestionEquipementsFrame(){super("Gestion du parc informatique - version initiale");
  setDefaultCloseOperation(EXIT_ON_CLOSE);setSize(1150,670);setLocationRelativeTo(null);
  JPanel form=new JPanel(new GridLayout(4,4,8,8));form.setBorder(BorderFactory.createTitledBorder("Equipement"));
  id.setEditable(false);
  form.add(new JLabel("ID (auto)"));form.add(id);form.add(new JLabel("Reference"));form.add(reference);
  form.add(new JLabel("Designation"));form.add(designation);form.add(new JLabel("Categorie"));form.add(categorie);
  form.add(new JLabel("Prix achat"));form.add(prix);form.add(new JLabel("Date achat AAAA-MM-JJ"));form.add(date);
  form.add(new JLabel("Statut"));form.add(statut);
  JButton ajouter=new JButton("Ajouter"),modifier=new JButton("Modifier"),supprimer=new JButton("Supprimer"),vider=new JButton("Vider formulaire");
  form.add(ajouter);form.add(modifier);form.add(supprimer);form.add(vider);
  JPanel nord=new JPanel(new BorderLayout());nord.add(form,BorderLayout.CENTER);
  JPanel outils=new JPanel(new FlowLayout(FlowLayout.LEFT));
  JButton chercher=new JButton("Rechercher"),tout=new JButton("Tout afficher"),statistiques=new JButton("Statistiques");
  recherche.setColumns(20);outils.add(new JLabel("Reference ou designation"));outils.add(recherche);
  outils.add(chercher);outils.add(tout);outils.add(statistiques);nord.add(outils,BorderLayout.SOUTH);
  add(nord,BorderLayout.NORTH);add(new JScrollPane(table),BorderLayout.CENTER);
  table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
  table.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&table.getSelectedRow()>=0){
   int r=table.convertRowIndexToModel(table.getSelectedRow());
   id.setText(""+modele.getValueAt(r,0));reference.setText(""+modele.getValueAt(r,1));
   designation.setText(""+modele.getValueAt(r,2));categorie.setText(""+modele.getValueAt(r,3));
   prix.setText(""+modele.getValueAt(r,4));date.setText(""+modele.getValueAt(r,5));
   statut.setSelectedItem(StatutEquipement.valueOf(""+modele.getValueAt(r,6)));
  }});
  ajouter.addActionListener(e->ajouterEquipement());modifier.addActionListener(e->modifierEquipement());
  supprimer.addActionListener(e->supprimerEquipement());vider.addActionListener(e->viderFormulaire());
  chercher.addActionListener(e->rechercherEquipement());tout.addActionListener(e->afficherTous());
  statistiques.addActionListener(e->afficherStatistiques());
  try{chargerFichier();afficherTous();}catch(Exception ex){erreur("Chargement impossible : "+ex.getMessage());}
 }
 // -------- VALIDATION METIER DANS LA FENETRE (a extraire en MVC) --------
 private Equipement lireFormulaire(int identifiant){
  String ref=reference.getText().trim(),nom=designation.getText().trim(),cat=categorie.getText().trim();
  if(ref.isEmpty()||nom.isEmpty()||cat.isEmpty())throw new IllegalArgumentException("Reference, designation et categorie obligatoires.");
  if(ref.contains(";")||nom.contains(";")||cat.contains(";")||ref.contains("\n")||nom.contains("\n")||cat.contains("\n"))
   throw new IllegalArgumentException("Caractere interdit dans les champs texte.");
  double p=Double.parseDouble(prix.getText().trim());LocalDate d=LocalDate.parse(date.getText().trim());
  if(!Double.isFinite(p)||p<=0)throw new IllegalArgumentException("Prix strictement positif requis.");
  if(d.isAfter(LocalDate.now()))throw new IllegalArgumentException("Date d'achat future interdite.");
  return new Equipement(identifiant,ref,nom,cat,p,d,(StatutEquipement)statut.getSelectedItem());
 }
 private void verifierReferenceUnique(String ref,int idExclu){
  for(Equipement e:equipements)if(e.getId()!=idExclu&&e.getReference().equalsIgnoreCase(ref))
   throw new IllegalArgumentException("Reference deja utilisee : "+ref);
 }
 // -------- CRUD + PERSISTANCE DIRECTEMENT DANS JFRAME --------
 private void ajouterEquipement(){try{
  int prochainId=equipements.stream().mapToInt(Equipement::getId).max().orElse(0)+1;
  Equipement e=lireFormulaire(prochainId);verifierReferenceUnique(e.getReference(),-1);
  equipements.add(e);
  try{sauvegarderFichier();}catch(IOException ex){equipements.remove(e);throw ex;}
  afficherTous();viderFormulaire();info("Equipement ajoute.");
 }catch(Exception ex){erreurLisible(ex);}}
 private void modifierEquipement(){try{
  int identifiant=Integer.parseInt(id.getText().trim());Equipement ancien=trouverId(identifiant);
  if(ancien==null)throw new IllegalArgumentException("Equipement introuvable.");
  Equipement nouveau=lireFormulaire(identifiant);verifierReferenceUnique(nouveau.getReference(),identifiant);
  int index=equipements.indexOf(ancien);equipements.set(index,nouveau);
  try{sauvegarderFichier();}catch(IOException ex){equipements.set(index,ancien);throw ex;}
  afficherTous();viderFormulaire();info("Equipement modifie.");
 }catch(Exception ex){erreurLisible(ex);}}
 private void supprimerEquipement(){try{
  int identifiant=Integer.parseInt(id.getText().trim());Equipement e=trouverId(identifiant);
  if(e==null)throw new IllegalArgumentException("Selectionnez un equipement.");
  if(e.getStatut()==StatutEquipement.AFFECTE)throw new IllegalArgumentException("Impossible de supprimer un equipement affecte.");
  if(JOptionPane.showConfirmDialog(this,"Supprimer "+e.getReference()+" ?","Confirmation",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
  int index=equipements.indexOf(e);equipements.remove(index);
  try{sauvegarderFichier();}catch(IOException ex){equipements.add(index,e);throw ex;}
  afficherTous();viderFormulaire();info("Equipement supprime.");
 }catch(Exception ex){erreurLisible(ex);}}
 private Equipement trouverId(int identifiant){for(Equipement e:equipements)if(e.getId()==identifiant)return e;return null;}
 private void rechercherEquipement(){String q=recherche.getText().trim().toLowerCase();
  List<Equipement> resultats=new ArrayList<>();for(Equipement e:equipements)
   if(e.getReference().toLowerCase().contains(q)||e.getDesignation().toLowerCase().contains(q))resultats.add(e);
  remplirTable(resultats);
 }
 private void afficherTous(){remplirTable(equipements);}
 private void remplirTable(List<Equipement> liste){modele.setRowCount(0);for(Equipement e:liste)modele.addRow(new Object[]{
  e.getId(),e.getReference(),e.getDesignation(),e.getCategorie(),e.getPrixAchat(),e.getDateAchat(),e.getStatut()});}
 private void viderFormulaire(){id.setText("");reference.setText("");designation.setText("");categorie.setText("");prix.setText("");
  date.setText(LocalDate.now().toString());statut.setSelectedItem(StatutEquipement.DISPONIBLE);table.clearSelection();}
 private void afficherStatistiques(){long dispo=0,affectes=0,maintenance=0,hors=0;double valeur=0;
  for(Equipement e:equipements){valeur+=e.getPrixAchat();switch(e.getStatut()){
   case DISPONIBLE:dispo++;break;case AFFECTE:affectes++;break;case EN_MAINTENANCE:maintenance++;break;case HORS_SERVICE:hors++;break;
  }}
  JOptionPane.showMessageDialog(this,"Total : "+equipements.size()+"\nDisponibles : "+dispo+"\nAffectes : "+affectes+
   "\nMaintenance : "+maintenance+"\nHors service : "+hors+"\nValeur : "+String.format("%.2f",valeur)+" DH","Statistiques",JOptionPane.INFORMATION_MESSAGE);
 }
 // -------- STOCKAGE CSV DANS JFRAME (a extraire en repository) --------
 private void chargerFichier() throws IOException {
  equipements.clear();Files.createDirectories(fichier.getParent());if(!Files.exists(fichier))Files.createFile(fichier);
  List<String> lignes=Files.readAllLines(fichier,StandardCharsets.UTF_8);
  for(int i=0;i<lignes.size();i++){
   String ligne=lignes.get(i).trim();if(ligne.isEmpty()||ligne.startsWith("id;"))continue;
   try{String[] t=ligne.split(";",-1);if(t.length!=7)throw new IllegalArgumentException("7 colonnes attendues");
    equipements.add(new Equipement(Integer.parseInt(t[0]),t[1],t[2],t[3],Double.parseDouble(t[4]),LocalDate.parse(t[5]),StatutEquipement.valueOf(t[6])));
   }catch(RuntimeException ex){throw new IOException("Ligne "+(i+1)+" invalide : "+ex.getMessage(),ex);}
  }
 }
 private void sauvegarderFichier() throws IOException {
  Files.createDirectories(fichier.getParent());List<String> lignes=new ArrayList<>();
  lignes.add("id;reference;designation;categorie;prix;date;statut");
  for(Equipement e:equipements)lignes.add(e.getId()+";"+e.getReference()+";"+e.getDesignation()+";"+e.getCategorie()+";"+
   e.getPrixAchat()+";"+e.getDateAchat()+";"+e.getStatut());
  Path temp=Files.createTempFile(fichier.getParent(),"equip-",".tmp");
  try{Files.write(temp,lignes,StandardCharsets.UTF_8);
   try{Files.move(temp,fichier,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
   catch(AtomicMoveNotSupportedException ex){Files.move(temp,fichier,StandardCopyOption.REPLACE_EXISTING);}
  }finally{Files.deleteIfExists(temp);}
 }
 private void erreurLisible(Exception ex){if(ex instanceof NumberFormatException)erreur("Prix ou identifiant numerique invalide.");
  else if(ex instanceof DateTimeParseException)erreur("Date invalide : format AAAA-MM-JJ.");else erreur(ex.getMessage());}
 private void erreur(String s){JOptionPane.showMessageDialog(this,s,"Erreur",JOptionPane.ERROR_MESSAGE);}
 private void info(String s){JOptionPane.showMessageDialog(this,s,"Information",JOptionPane.INFORMATION_MESSAGE);}
}
