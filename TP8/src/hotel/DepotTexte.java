package hotel;
import java.io.*; import java.nio.charset.StandardCharsets; import java.nio.file.*;
import java.util.*;
/** Couche technique fournie : une ligne par enregistrement, champs separes par ;.
 * Interdire les ; et retours ligne dans les champs saisis. Pas de concurrence multi-utilisateur. */
public class DepotTexte {
    private final Path chemin;
    public DepotTexte(String nom){chemin=Paths.get("data",nom);}
    public List<String> lire() throws StockageException {
        try {Files.createDirectories(chemin.getParent()); if(!Files.exists(chemin)) Files.createFile(chemin);
            return Files.readAllLines(chemin,StandardCharsets.UTF_8);
        } catch(IOException e){throw new StockageException("Lecture impossible : "+chemin,e);}
    }
    public void ecrire(List<String> lignes) throws StockageException {
        try {Files.createDirectories(chemin.getParent());
            Path tmp=Files.createTempFile(chemin.getParent(),"hotel-",".tmp");
            try {Files.write(tmp,lignes,StandardCharsets.UTF_8);
                try {Files.move(tmp,chemin,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
                catch(AtomicMoveNotSupportedException e){Files.move(tmp,chemin,StandardCopyOption.REPLACE_EXISTING);}
            } finally {Files.deleteIfExists(tmp);}
        } catch(IOException e){throw new StockageException("Ecriture impossible : "+chemin,e);}
    }
}
