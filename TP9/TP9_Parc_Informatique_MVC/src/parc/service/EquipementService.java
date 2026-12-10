package parc.service;

import parc.model.Equipement;
import parc.model.StatistiquesParc;
import parc.model.StatutEquipement;
import parc.repository.EquipementRepository;
import parc.repository.StockageException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.regex.Pattern;

/** Logique metier : validation, regles de gestion, CRUD, recherche, statistiques. */
public class EquipementService {
    private static final Pattern PRIX = Pattern.compile("\\d+([.,]\\d{1,2})?");

    private final EquipementRepository repository;
    private final Supplier<LocalDate> aujourdhui;
    private final List<Equipement> equipements = new ArrayList<>();

    public EquipementService(EquipementRepository repository) {
        this(repository, LocalDate::now);
    }

    /** Constructeur de test : permet de fixer la date du jour. */
    public EquipementService(EquipementRepository repository, Supplier<LocalDate> aujourdhui) {
        this.repository = repository;
        this.aujourdhui = aujourdhui;
    }

    public void charger() throws StockageException {
        List<Equipement> lus = repository.charger();
        equipements.clear();
        equipements.addAll(lus);
    }

    public List<Equipement> tous() {
        return Collections.unmodifiableList(new ArrayList<>(equipements));
    }

    public Optional<Equipement> trouver(int id) {
        for (Equipement e : equipements) if (e.getId() == id) return Optional.of(e);
        return Optional.empty();
    }

    public Equipement ajouter(SaisieEquipement saisie) throws StockageException {
        int prochainId = equipements.stream().mapToInt(Equipement::getId).max().orElse(0) + 1;
        Equipement e = construire(prochainId, saisie);
        verifierReferenceUnique(e.getReference(), -1);
        equipements.add(e);
        try {
            repository.sauvegarder(equipements);
        } catch (StockageException ex) {
            equipements.remove(e);
            throw ex;
        }
        return e;
    }

    public Equipement modifier(int id, SaisieEquipement saisie) throws StockageException {
        Equipement ancien = trouver(id).orElseThrow(() -> new ValidationException("Equipement introuvable."));
        Equipement nouveau = construire(id, saisie);
        verifierReferenceUnique(nouveau.getReference(), id);
        int index = equipements.indexOf(ancien);
        equipements.set(index, nouveau);
        try {
            repository.sauvegarder(equipements);
        } catch (StockageException ex) {
            equipements.set(index, ancien);
            throw ex;
        }
        return nouveau;
    }

    /** Leve ValidationException si l'equipement n'existe pas ou ne peut pas etre supprime. */
    public Equipement verifierSuppressionPossible(int id) {
        Equipement e = trouver(id).orElseThrow(() -> new ValidationException("Selectionnez un equipement."));
        if (e.getStatut() == StatutEquipement.AFFECTE)
            throw new ValidationException("Impossible de supprimer un equipement affecte.");
        return e;
    }

    public void supprimer(int id) throws StockageException {
        Equipement e = verifierSuppressionPossible(id);
        int index = equipements.indexOf(e);
        equipements.remove(index);
        try {
            repository.sauvegarder(equipements);
        } catch (StockageException ex) {
            equipements.add(index, e);
            throw ex;
        }
    }

    public List<Equipement> rechercher(String texte) {
        String q = texte == null ? "" : texte.trim().toLowerCase(Locale.ROOT);
        List<Equipement> resultats = new ArrayList<>();
        for (Equipement e : equipements) {
            if (e.getReference().toLowerCase(Locale.ROOT).contains(q)
                    || e.getDesignation().toLowerCase(Locale.ROOT).contains(q)) resultats.add(e);
        }
        return resultats;
    }

    public StatistiquesParc statistiques() {
        return StatistiquesParc.calculer(equipements);
    }

    // ---------------- validation ----------------

    private Equipement construire(int id, SaisieEquipement s) {
        String ref = texte(s.reference), nom = texte(s.designation), cat = texte(s.categorie);
        if (ref.isEmpty() || nom.isEmpty() || cat.isEmpty())
            throw new ValidationException("Reference, designation et categorie obligatoires.");
        if (interdit(ref) || interdit(nom) || interdit(cat))
            throw new ValidationException("Caractere interdit (point-virgule ou retour a la ligne) dans les champs texte.");

        String prixTexte = texte(s.prix);
        if (prixTexte.isEmpty()) throw new ValidationException("Le prix est obligatoire.");
        if (!PRIX.matcher(prixTexte).matches())
            throw new ValidationException("Prix invalide : nombre positif avec 2 decimales maximum (ex. 8500 ou 8500,50).");
        double prix = Double.parseDouble(prixTexte.replace(',', '.'));
        if (prix <= 0) throw new ValidationException("Prix strictement positif requis.");

        String dateTexte = texte(s.date);
        if (dateTexte.isEmpty()) throw new ValidationException("La date d'achat est obligatoire.");
        LocalDate date;
        try {
            date = LocalDate.parse(dateTexte);
        } catch (DateTimeParseException ex) {
            throw new ValidationException("Date invalide : format AAAA-MM-JJ.");
        }
        if (date.isAfter(aujourdhui.get())) throw new ValidationException("Date d'achat future interdite.");
        if (s.statut == null) throw new ValidationException("Le statut est obligatoire.");

        return new Equipement(id, ref, nom, cat, prix, date, s.statut);
    }

    private static String texte(String v) { return v == null ? "" : v.trim(); }

    private static boolean interdit(String v) {
        return v.indexOf(';') >= 0 || v.indexOf('\n') >= 0 || v.indexOf('\r') >= 0;
    }

    private void verifierReferenceUnique(String ref, int idExclu) {
        for (Equipement e : equipements) {
            if (e.getId() != idExclu && e.getReference().equalsIgnoreCase(ref))
                throw new ValidationException("Reference deja utilisee : " + ref);
        }
    }
}
