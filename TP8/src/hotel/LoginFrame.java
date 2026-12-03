package hotel;
import javax.swing.*; import java.awt.*;
public class LoginFrame extends JFrame {
    private final HotelService service;
    private final JTextField email=new JTextField(22);
    private final JPasswordField mdp=new JPasswordField(22);
    public LoginFrame(HotelService service){super("Hotel - Connexion");this.service=service;
        setDefaultCloseOperation(EXIT_ON_CLOSE);setSize(440,360);setLocationRelativeTo(null);
        JPanel form=new JPanel(new GridLayout(3,2,8,8));form.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));
        form.add(new JLabel("Email"));form.add(email);form.add(new JLabel("Mot de passe"));form.add(mdp);
        JButton connexion=new JButton("Se connecter"), inscription=new JButton("S'inscrire");
        form.add(connexion);form.add(inscription);add(form);
        connexion.addActionListener(e->seConnecter());
        inscription.addActionListener(e->new InscriptionFrame(service).setVisible(true));
        Theme.appliquer(this,"Hotel - Connexion");
    }
    private void seConnecter(){
        try {Client c=service.connecter(email.getText().trim(),new String(mdp.getPassword()));
            JOptionPane.showMessageDialog(this,"Bienvenue "+c.getNom()+" !","Connexion reussie",JOptionPane.INFORMATION_MESSAGE);
            new DashboardFrame(service,c).setVisible(true);dispose();
        } catch(MetierException ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Erreur metier",JOptionPane.WARNING_MESSAGE);
        } catch(StockageException ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Erreur fichier",JOptionPane.ERROR_MESSAGE);
        } catch(UnsupportedOperationException ex){JOptionPane.showMessageDialog(this,"Methode a implementer : connecter()", "TP",JOptionPane.INFORMATION_MESSAGE);}
    }
}
