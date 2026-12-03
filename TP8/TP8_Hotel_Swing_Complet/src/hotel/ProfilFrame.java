package hotel;
import javax.swing.*; import java.awt.*;
/** Formulaire de modification du profil (partie 6). */
public class ProfilFrame extends JFrame {
    private final HotelService service; private final Client client; private final Runnable apresSucces;
    private final JTextField nom=new JTextField(), email=new JTextField();
    private final JPasswordField actuel=new JPasswordField(), nouveau=new JPasswordField(), confirmation=new JPasswordField();
    public ProfilFrame(HotelService service,Client client,Runnable apresSucces){super("Hotel - Mon profil");
        this.service=service;this.client=client;this.apresSucces=apresSucces;
        setSize(480,440);setLocationRelativeTo(null);setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        nom.setText(client.getNom());email.setText(client.getEmail());
        JPanel p=new JPanel(new GridLayout(6,2,8,8));p.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        p.add(new JLabel("Nom"));p.add(nom);p.add(new JLabel("Email"));p.add(email);
        p.add(new JLabel("Mot de passe actuel"));p.add(actuel);
        p.add(new JLabel("Nouveau mot de passe (facultatif)"));p.add(nouveau);
        p.add(new JLabel("Confirmer le nouveau"));p.add(confirmation);
        JButton enregistrer=new JButton("Enregistrer");p.add(new JLabel());p.add(enregistrer);add(p);
        enregistrer.addActionListener(e->enregistrer());
        Theme.appliquer(this,"Mon profil");
    }
    private void enregistrer(){
        try {Client maj=service.modifierProfil(client.getId(),nom.getText().trim(),email.getText().trim(),
                new String(actuel.getPassword()),new String(nouveau.getPassword()),new String(confirmation.getPassword()));
            client.setNom(maj.getNom());client.setEmail(maj.getEmail());client.setMotDePasse(maj.getMotDePasse());
            apresSucces.run();JOptionPane.showMessageDialog(this,"Profil mis a jour.");dispose();
        } catch(MetierException ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Validation",JOptionPane.WARNING_MESSAGE);
        } catch(StockageException ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Fichier",JOptionPane.ERROR_MESSAGE);}
    }
}
