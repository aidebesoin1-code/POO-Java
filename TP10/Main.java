// TP10/Main.java
public class Main {

    public static void main(String[] args) {
        System.out.println("===== Test des joueurs =====");
        Joueur j1 = new Joueur("J001", "Pape", "pape@mail.com", 1);
        Joueur j2 = new Joueur("J002", "Moussa", "moussa@mail.com", 2);
        Joueur j3 = new Joueur("J003", "Awa", "awa@mail.com", 3);
        Joueur j4 = new Joueur("J004", "Fatou", "fatou@mail.com", 4);
        Joueur j5 = new Joueur("J005", "Omar", "omar@mail.com", 5);

        Joueur[] tous = {j1, j2, j3, j4, j5};
        for (Joueur joueur : tous) {
            joueur.afficherInformations();
        }

        System.out.println("\n===== Test du classement negatif =====");
        try {
            j1.setClassement(-3);
        } catch (IllegalArgumentException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        System.out.println("\n===== Test des inscriptions =====");
        Tournoi tournoi = new Tournoi("T001", "Tournoi FIFA", "FIFA", 4);
        for (Joueur joueur : tous) {
            try {
                tournoi.inscrireJoueur(joueur);
            } catch (CapaciteDepasseeException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }

        System.out.println();
        tournoi.afficherParticipants();

        System.out.println("\n===== Test de la desinscription =====");
        tournoi.desinscrireJoueur("J002");
        tournoi.desinscrireJoueur("J999");
        System.out.println("Nombre de participants : " + tournoi.nombreParticipants());

        System.out.println("\n===== Partie 2 : GestionJoueurs (HashMap) =====");
        GestionJoueurs gestion = new GestionJoueurs();
        for (Joueur joueur : tous) {
            gestion.ajouterJoueur(joueur);
        }
        gestion.afficherJoueurs();

        System.out.println("\n----- Recherche de J003 -----");
        Joueur trouve = gestion.rechercherJoueur("J003");
        if (trouve != null) {
            trouve.afficherInformations();
        } else {
            System.out.println("Joueur introuvable.");
        }

        System.out.println("\n----- Modification de J003 -----");
        gestion.modifierJoueur("J003", "AwaPro", "awapro@mail.com", 1);
        gestion.rechercherJoueur("J003").afficherInformations();

        System.out.println("\n----- Suppression de J005 -----");
        gestion.supprimerJoueur("J005");
        gestion.afficherJoueurs();

        System.out.println("\n----- Probleme : put() avec un id existant -----");
        java.util.HashMap<String, Joueur> sansValidation = new java.util.HashMap<>();
        sansValidation.put("J001", j1);
        sansValidation.put("J001", j2);
        System.out.println("J001 correspond maintenant a : " + sansValidation.get("J001").getPseudo());

        System.out.println("\n----- Solution : validation avant l'insertion -----");
        try {
            gestion.ajouterJoueur(new Joueur("J001", "Intrus", "intrus@mail.com", 9));
        } catch (IllegalArgumentException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
        gestion.rechercherJoueur("J001").afficherInformations();

        System.out.println("\n===== Partie 3 : HashSet, equals et hashCode =====");
        // Avant : une classe qui ne redefinit ni equals ni hashCode
        class JoueurSansEquals {
            String id;
            JoueurSansEquals(String id) {
                this.id = id;
            }
        }
        java.util.HashSet<JoueurSansEquals> avant = new java.util.HashSet<>();
        avant.add(new JoueurSansEquals("J001"));
        avant.add(new JoueurSansEquals("J001"));
        System.out.println("Sans equals/hashCode : " + avant.size() + " elements");

        // Apres : Joueur redefinit equals et hashCode sur l'id
        java.util.HashSet<Joueur> participants = new java.util.HashSet<>();
        Joueur a = new Joueur("J001", "Pape", "pape@mail.com", 1);
        Joueur b = new Joueur("J001", "Pape bis", "papebis@mail.com", 2);
        participants.add(a);
        participants.add(b);
        System.out.println("Avec equals/hashCode : " + participants.size() + " element");

        System.out.println("\n----- Double inscription dans un tournoi -----");
        Tournoi valorant = new Tournoi("T002", "Tournoi Valorant", "Valorant", 4);
        try {
            valorant.inscrireJoueur(a);
            valorant.inscrireJoueur(b);
        } catch (CapaciteDepasseeException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
        System.out.println("Nombre de participants : " + valorant.nombreParticipants());

        System.out.println("\n===== Partie 4 : Gestionnaire generique =====");
        Gestionnaire<Joueur> joueurs = new Gestionnaire<>();
        Gestionnaire<Tournoi> tournois = new Gestionnaire<>();

        joueurs.ajouter(j1);
        joueurs.ajouter(j2);
        tournois.ajouter(tournoi);
        tournois.ajouter(valorant);

        System.out.println("Liste des joueurs :");
        for (Joueur joueur : joueurs.lister()) {
            joueur.afficherInformations();
        }
        System.out.println("Liste des tournois :");
        for (Tournoi t : tournois.lister()) {
            System.out.println(t.getId() + " - " + t.getNom());
        }

        System.out.println("Recherche de T002 : " + tournois.rechercher("T002").getNom());
        tournois.supprimer("T002");
        System.out.println("Apres suppression, recherche de T002 : " + tournois.rechercher("T002"));

        try {
            joueurs.ajouter(b);
        } catch (IllegalArgumentException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }
}
