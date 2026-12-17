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
    }
}
