package hotel;

import java.time.LocalDate;
import java.util.*;
import java.util.regex.Pattern;

/** Toute la logique metier : aucune regle dans les JFrame. */
public class HotelService {
    private final DepotTexte clients = new DepotTexte("clients.txt");
    private final DepotTexte chambres = new DepotTexte("chambres.txt");
    private final DepotTexte reservations = new DepotTexte("reservations.txt");

    // FORMAT clients.txt : id;nom;email;motDePasse
    // FORMAT chambres.txt : numero;type;capacite;prix
    // FORMAT reservations.txt : id;clientId;numeroChambre;personnes;arrivee;depart;statut

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s;]+@[^@\\s;]+\\.[^@\\s;]+$");

    /** Cycle de vie autorise d'une reservation. */
    private static final Map<Statut, EnumSet<Statut>> TRANSITIONS = new EnumMap<>(Statut.class);
    static {
        TRANSITIONS.put(Statut.EN_ATTENTE, EnumSet.of(Statut.CONFIRMEE, Statut.ANNULEE));
        TRANSITIONS.put(Statut.CONFIRMEE, EnumSet.of(Statut.EN_COURS, Statut.ANNULEE));
        TRANSITIONS.put(Statut.EN_COURS, EnumSet.of(Statut.TERMINEE));
        TRANSITIONS.put(Statut.TERMINEE, EnumSet.noneOf(Statut.class));
        TRANSITIONS.put(Statut.ANNULEE, EnumSet.noneOf(Statut.class));
    }

    private interface Parseur<T> { T parser(String[] champs); }

    private int derniereIgnorees = 0;
    private int lignesIgnoreesReservations = 0;

    /** Nombre de lignes corrompues ignorees lors de la derniere lecture de reservations.txt. */
    public int getLignesIgnoreesReservations() { return lignesIgnoreesReservations; }

    // =====================================================================
    // PARTIE 1 : connexion / inscription
    // =====================================================================

    public Client connecter(String email, String motDePasse) throws MetierException, StockageException {
        System.out.println("Dossier courant : " + new java.io.File(".").getAbsolutePath() + " | clients lus : " + lireClients().size());
        if (email == null || email.isBlank() || motDePasse == null || motDePasse.isEmpty())
            throw new MetierException("Email et mot de passe obligatoires.");
        for (Client c : lireClients()) {
            if (c.getEmail().equalsIgnoreCase(email.trim()) && c.getMotDePasse().equals(motDePasse)) return c;
        }
        throw new MetierException("Identifiants incorrects.");
    }

    public Client inscrire(String nom, String email, String motDePasse) throws MetierException, StockageException {
        exigerChamp(nom, "Nom");
        validerEmail(email);
        validerMotDePasse(motDePasse);
        List<Client> tous = lireClients();
        for (Client c : tous) {
            if (c.getEmail().equalsIgnoreCase(email.trim())) throw new MetierException("Cet email est deja utilise.");
        }
        List<String> ids = new ArrayList<>();
        for (Client c : tous) ids.add(c.getId());
        Client nouveau = new Client(nouvelId("C", ids), nom.trim(), email.trim(), motDePasse);
        tous.add(nouveau);
        ecrireClients(tous);
        return nouveau;
    }

    /** Variante avec confirmation du mot de passe (partie 6). */
    public Client inscrire(String nom, String email, String motDePasse, String confirmation)
            throws MetierException, StockageException {
        if (motDePasse == null || !motDePasse.equals(confirmation))
            throw new MetierException("La confirmation ne correspond pas au mot de passe.");
        return inscrire(nom, email, motDePasse);
    }

    /** Modification du profil (partie 6). Nouveau mot de passe optionnel (vide = inchange). */
    public Client modifierProfil(String clientId, String nom, String email, String mdpActuel,
                                 String nouveauMdp, String confirmation) throws MetierException, StockageException {
        List<Client> tous = lireClients();
        Client cible = null;
        for (Client c : tous) if (c.getId().equals(clientId)) cible = c;
        if (cible == null) throw new MetierException("Client introuvable.");
        if (mdpActuel == null || !cible.getMotDePasse().equals(mdpActuel))
            throw new MetierException("Mot de passe actuel incorrect.");
        exigerChamp(nom, "Nom");
        validerEmail(email);
        for (Client c : tous) {
            if (!c.getId().equals(clientId) && c.getEmail().equalsIgnoreCase(email.trim()))
                throw new MetierException("Cet email est deja utilise.");
        }
        String mdp = cible.getMotDePasse();
        if (nouveauMdp != null && !nouveauMdp.isEmpty()) {
            validerMotDePasse(nouveauMdp);
            if (!nouveauMdp.equals(confirmation))
                throw new MetierException("La confirmation ne correspond pas au nouveau mot de passe.");
            mdp = nouveauMdp;
        }
        cible.setNom(nom.trim());
        cible.setEmail(email.trim());
        cible.setMotDePasse(mdp);
        ecrireClients(tous);
        return cible;
    }

    // =====================================================================
    // PARTIE 2 : lecture
    // =====================================================================

    public List<Chambre> listerChambres() throws StockageException {
        return lireChambres();
    }

    public List<Reservation> listerReservations(String clientId) throws StockageException {
        List<Reservation> res = new ArrayList<>();
        for (Reservation r : lireReservations()) {
            if (r.getClientId().equals(clientId)) res.add(r);
        }
        return res;
    }

    // =====================================================================
    // PARTIE 3 : ajout / recherche
    // =====================================================================

    public Reservation ajouter(String clientId, int numeroChambre, int personnes, LocalDate arrivee, LocalDate depart)
            throws MetierException, StockageException {
        List<Reservation> toutes = lireReservations();
        verifierRegles(numeroChambre, personnes, arrivee, depart, null, toutes);
        List<String> ids = new ArrayList<>();
        for (Reservation r : toutes) ids.add(r.getId());
        Reservation nouvelle = new Reservation(nouvelId("R", ids), clientId, numeroChambre, personnes,
                arrivee, depart, Statut.EN_ATTENTE);
        toutes.add(nouvelle);
        ecrireReservations(toutes);
        return nouvelle;
    }

    /** Recherche par identifiant, uniquement parmi les reservations du client. */
    public Reservation rechercher(String clientId, String id) throws MetierException, StockageException {
        if (id == null || id.isBlank()) throw new MetierException("Saisissez un identifiant de reservation.");
        return trouver(lireReservations(), clientId, id);
    }

    /**
     * Recherche par periode et/ou statut (partie 6). Parametres facultatifs (null = ignore).
     * Une reservation correspond si son sejour recoupe la periode [du, au[.
     */
    public List<Reservation> rechercher(String clientId, LocalDate du, LocalDate au, Statut statut)
            throws MetierException, StockageException {
        if (du != null && au != null && au.isBefore(du))
            throw new MetierException("La date de fin du filtre doit etre posterieure a la date de debut.");
        List<Reservation> res = new ArrayList<>();
        for (Reservation r : listerReservations(clientId)) {
            if (statut != null && r.getStatut() != statut) continue;
            if (au != null && !r.getArrivee().isBefore(au)) continue;
            if (du != null && !du.isBefore(r.getDepart())) continue;
            res.add(r);
        }
        return res;
    }

    // =====================================================================
    // PARTIE 4 : modification / suppression
    // =====================================================================

    public void modifier(String clientId, String id, int chambre, int personnes, LocalDate arrivee, LocalDate depart)
            throws MetierException, StockageException {
        List<Reservation> toutes = lireReservations();
        Reservation r = trouver(toutes, clientId, id);
        if (r.getStatut() != Statut.EN_ATTENTE)
            throw new MetierException("Une reservation " + r.getStatut() + " ne peut plus etre modifiee.");
        verifierRegles(chambre, personnes, arrivee, depart, r.getId(), toutes);
        r.setChambreNumero(chambre);
        r.setPersonnes(personnes);
        r.setArrivee(arrivee);
        r.setDepart(depart);
        ecrireReservations(toutes);
    }

    public void supprimer(String clientId, String id) throws MetierException, StockageException {
        List<Reservation> toutes = lireReservations();
        Reservation r = trouver(toutes, clientId, id);
        if (r.getStatut() == Statut.ANNULEE)
            throw new MetierException("Une reservation annulee ne peut pas etre supprimee : l'historique est conserve.");
        if (r.getStatut() != Statut.EN_ATTENTE)
            throw new MetierException("Seule une reservation EN_ATTENTE peut etre supprimee. Utilisez l'annulation.");
        toutes.remove(r);
        ecrireReservations(toutes);
    }

    // =====================================================================
    // PARTIE 5 : statuts
    // =====================================================================

    public void changerStatut(String clientId, String id, Statut cible) throws MetierException, StockageException {
        if (cible == null) throw new MetierException("Statut cible manquant.");
        List<Reservation> toutes = lireReservations();
        Reservation r = trouver(toutes, clientId, id);
        Statut actuel = r.getStatut();
        if (!TRANSITIONS.get(actuel).contains(cible))
            throw new TransitionInterditeException("Transition interdite : " + actuel + " -> " + cible + ".");
        r.setStatut(cible);
        ecrireReservations(toutes);
    }

    /** Annulation : passe en ANNULEE sans rien supprimer (partie 6). */
    public void annuler(String clientId, String id) throws MetierException, StockageException {
        changerStatut(clientId, id, Statut.ANNULEE);
    }

    // =====================================================================
    // Regles metier communes
    // =====================================================================

    private void verifierRegles(int numeroChambre, int personnes, LocalDate arrivee, LocalDate depart,
                                String idIgnore, List<Reservation> toutes) throws MetierException, StockageException {
        if (arrivee == null || depart == null) throw new MetierException("Les dates sont obligatoires.");
        if (personnes <= 0) throw new MetierException("Le nombre de personnes doit etre positif.");
        if (!depart.isAfter(arrivee))
            throw new MetierException("La date de depart doit etre posterieure a la date d'arrivee.");
        Chambre chambre = null;
        for (Chambre c : lireChambres()) if (c.getNumero() == numeroChambre) chambre = c;
        if (chambre == null) throw new MetierException("La chambre " + numeroChambre + " n'existe pas.");
        if (personnes > chambre.getCapacite())
            throw new MetierException("Capacite depassee : la chambre " + numeroChambre + " accueille "
                    + chambre.getCapacite() + " personne(s) maximum.");
        for (Reservation r : toutes) {
            if (r.getId().equals(idIgnore)) continue;
            if (r.getChambreNumero() == numeroChambre && r.estActive() && r.chevauche(arrivee, depart))
                throw new ChambreIndisponibleException("La chambre " + numeroChambre
                        + " n'est pas disponible sur cette periode.");
        }
    }

    /** Retrouve une reservation DU CLIENT ; celle d'un autre client est traitee comme inexistante. */
    private Reservation trouver(List<Reservation> toutes, String clientId, String id) throws MetierException {
        if (id != null) {
            for (Reservation r : toutes) {
                if (r.getId().equalsIgnoreCase(id.trim()) && r.getClientId().equals(clientId)) return r;
            }
        }
        throw new MetierException("Reservation introuvable.");
    }

    private static void exigerChamp(String valeur, String libelle) throws MetierException {
        if (valeur == null || valeur.isBlank()) throw new MetierException(libelle + " obligatoire.");
        if (contientInterdit(valeur))
            throw new MetierException(libelle + " : les caracteres ';' et retours a la ligne sont interdits.");
    }

    private static void validerEmail(String email) throws MetierException {
        exigerChamp(email, "Email");
        if (!EMAIL.matcher(email.trim()).matches()) throw new MetierException("Format d'email invalide.");
    }

    private static void validerMotDePasse(String mdp) throws MetierException {
        if (mdp == null || mdp.isEmpty()) throw new MetierException("Mot de passe obligatoire.");
        if (contientInterdit(mdp))
            throw new MetierException("Mot de passe : les caracteres ';' et retours a la ligne sont interdits.");
    }

    private static boolean contientInterdit(String s) {
        return s.indexOf(';') >= 0 || s.indexOf('\n') >= 0 || s.indexOf('\r') >= 0;
    }

    private static String nouvelId(String prefixe, List<String> existants) {
        int max = 0;
        for (String id : existants) {
            try { max = Math.max(max, Integer.parseInt(id.substring(prefixe.length()))); }
            catch (RuntimeException e) { /* id non numerique : ignore */ }
        }
        return String.format("%s%03d", prefixe, max + 1);
    }

    // =====================================================================
    // Lecture / ecriture des fichiers (tolerante aux lignes corrompues)
    // =====================================================================

    private List<Client> lireClients() throws StockageException {
        return lireFichier(clients, "clients.txt", 4, p -> {
            if (p[0].isBlank() || p[1].isBlank() || p[2].isBlank() || p[3].isEmpty())
                throw new IllegalArgumentException("champ vide");
            return new Client(p[0].trim(), p[1].trim(), p[2].trim(), p[3]);
        });
    }

    private List<Chambre> lireChambres() throws StockageException {
        return lireFichier(chambres, "chambres.txt", 4, p -> {
            int capacite = Integer.parseInt(p[2].trim());
            if (capacite <= 0) throw new IllegalArgumentException("capacite invalide");
            return new Chambre(Integer.parseInt(p[0].trim()), p[1].trim(), capacite, Double.parseDouble(p[3].trim()));
        });
    }

    private List<Reservation> lireReservations() throws StockageException {
        List<Reservation> res = lireFichier(reservations, "reservations.txt", 7, p -> {
            if (p[0].isBlank() || p[1].isBlank()) throw new IllegalArgumentException("identifiant vide");
            LocalDate arrivee = LocalDate.parse(p[4].trim());
            LocalDate depart = LocalDate.parse(p[5].trim());
            int personnes = Integer.parseInt(p[3].trim());
            if (personnes <= 0 || !depart.isAfter(arrivee)) throw new IllegalArgumentException("valeurs incoherentes");
            return new Reservation(p[0].trim(), p[1].trim(), Integer.parseInt(p[2].trim()), personnes,
                    arrivee, depart, Statut.valueOf(p[6].trim()));
        });
        lignesIgnoreesReservations = derniereIgnorees;
        return res;
    }

    /**
     * Lit un fichier : une ligne mal formee (nombre de champs, nombre ou date invalide, statut inconnu...)
     * ne plante jamais l'application. Elle est ignoree et copiee dans <nom>.corrompu.txt.
     */
    private <T> List<T> lireFichier(DepotTexte depot, String nom, int nbChamps, Parseur<T> parseur)
            throws StockageException {
        List<T> resultat = new ArrayList<>();
        List<String> mauvaises = new ArrayList<>();
        for (String ligne : depot.lire()) {
            if (ligne.isBlank()) continue;
            try {
                String[] champs = ligne.split(";", -1);
                if (champs.length != nbChamps) throw new IllegalArgumentException("nombre de champs incorrect");
                resultat.add(parseur.parser(champs));
            } catch (RuntimeException e) {  // NumberFormatException, DateTimeParseException, IllegalArgumentException...
                mauvaises.add(ligne);
            }
        }
        derniereIgnorees = mauvaises.size();
        if (!mauvaises.isEmpty()) mettreEnQuarantaine(nom, mauvaises);
        return resultat;
    }

    /** Sauvegarde les lignes corrompues pour ne pas les perdre lors de la reecriture du fichier. */
    private void mettreEnQuarantaine(String nom, List<String> lignes) {
        try {
            DepotTexte q = new DepotTexte(nom.replace(".txt", "") + ".corrompu.txt");
            List<String> existantes = new ArrayList<>(q.lire());
            boolean change = false;
            for (String l : lignes) {
                if (!existantes.contains(l)) { existantes.add(l); change = true; }
            }
            if (change) q.ecrire(existantes);
        } catch (StockageException e) {
            // meilleur effort : on ne bloque pas l'application pour ca
        }
    }

    private void ecrireClients(List<Client> liste) throws StockageException {
        List<String> lignes = new ArrayList<>();
        for (Client c : liste)
            lignes.add(String.join(";", c.getId(), c.getNom(), c.getEmail(), c.getMotDePasse()));
        clients.ecrire(lignes);
    }

    private void ecrireReservations(List<Reservation> liste) throws StockageException {
        List<String> lignes = new ArrayList<>();
        for (Reservation r : liste)
            lignes.add(String.join(";", r.getId(), r.getClientId(), String.valueOf(r.getChambreNumero()),
                    String.valueOf(r.getPersonnes()), r.getArrivee().toString(), r.getDepart().toString(),
                    r.getStatut().name()));
        reservations.ecrire(lignes);
    }
}
