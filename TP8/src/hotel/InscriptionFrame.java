package hotel;
import javax.swing.*; import java.awt.*;
public class InscriptionFrame extends JFrame {
    private final HotelService service;
    private final JTextField nom=new JTextField(), email=new JTextField();
    private final JPasswordField mdp=new JPasswordField(), confirmation=new JPasswordField();
    public InscriptionFrame(HotelService service){super("Hotel - Inscription");this.service=service;
        setSize(450,420);setLocationRelativeTo(null);setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel p=new JPanel(new GridLayout(5,2,8,8));p.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        p.add(new JLabel("Nom"));p.add(nom);p.add(new JLabel("Email"));p.add(email);
        p.add(new JLabel("Mot de passe"));p.add(mdp);
        p.add(new JLabel("Confirmer le mot de passe"));p.add(confirmation);
        JButton creer=new JButton("Creer le compte");
        p.add(new JLabel());p.add(creer);add(p);creer.addActionListener(e->inscrire());
        Theme.appliquer(this,"Creer un compte");
    }
    private void inscrire(){
        try {service.inscrire(nom.getText().trim(),email.getText().trim(),new String(mdp.getPassword()),new String(confirmation.getPassword()));
            JOptionPane.showMessageDialog(this,"Inscription reussie. Connectez-vous.");dispose();
        } catch(MetierException ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Validation",JOptionPane.WARNING_MESSAGE);
        } catch(StockageException ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Fichier",JOptionPane.ERROR_MESSAGE);}
    }
}
