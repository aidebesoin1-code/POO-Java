package parc.repository;

import parc.model.Equipement;
import java.util.List;

/** Contrat de persistance : le service ne connait pas le format de stockage. */
public interface EquipementRepository {
    List<Equipement> charger() throws StockageException;
    void sauvegarder(List<Equipement> equipements) throws StockageException;
}
