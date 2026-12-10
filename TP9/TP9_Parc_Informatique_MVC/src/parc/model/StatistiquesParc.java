package parc.model;

import java.util.Collection;
import java.util.EnumMap;
import java.util.Map;

/** Resultat du calcul des statistiques du parc (objet immuable). */
public final class StatistiquesParc {
    private final int total;
    private final Map<StatutEquipement, Integer> parStatut;
    private final double valeurTotale;

    private StatistiquesParc(int total, Map<StatutEquipement, Integer> parStatut, double valeurTotale) {
        this.total = total;
        this.parStatut = parStatut;
        this.valeurTotale = valeurTotale;
    }

    public static StatistiquesParc calculer(Collection<Equipement> equipements) {
        Map<StatutEquipement, Integer> compteurs = new EnumMap<>(StatutEquipement.class);
        for (StatutEquipement s : StatutEquipement.values()) compteurs.put(s, 0);
        double valeur = 0;
        for (Equipement e : equipements) {
            valeur += e.getPrixAchat();
            compteurs.merge(e.getStatut(), 1, Integer::sum);
        }
        return new StatistiquesParc(equipements.size(), compteurs, valeur);
    }

    public int getTotal() { return total; }
    public int getNombre(StatutEquipement statut) { return parStatut.get(statut); }
    public double getValeurTotale() { return valeurTotale; }
}
