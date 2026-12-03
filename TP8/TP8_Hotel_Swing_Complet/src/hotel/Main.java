package hotel;
import javax.swing.*;
public class Main {
    public static void main(String[] args){SwingUtilities.invokeLater(()->{
        Theme.installer();HotelService service=new HotelService();new LoginFrame(service).setVisible(true);
    });}
} 
