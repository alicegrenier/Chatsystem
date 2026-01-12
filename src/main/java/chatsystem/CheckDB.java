package chatsystem;

import chatsystem.util.database.DatabaseManager;

public class CheckDB {
    public static void main(String[] args) {
        System.out.println("--- VÉRIFICATION DE LA BASE DE DONNÉES ---");

        // 1. Vérifier les Contacts
        var contacts = DatabaseManager.getInstance().getAllKnownContacts();
        System.out.println("Contacts trouvés : " + contacts.size());
        for (var c : contacts) {
            System.out.println(" - Contact: " + c.getNickname() + " (" + c.getIpAddress() + ")");

            // 2. Vérifier l'historique pour ce contact (en supposant que 'myIp' soit localhost ou vide pour le test)
            // Note: Pour ce test rapide, on peut essayer de lire tout l'historique si vous avez une méthode pour ça,
            // sinon on teste juste la connexion aux contacts.
        }

        if (contacts.isEmpty()) {
            System.out.println("⚠️ La base semble vide ou le fichier n'est pas trouvé.");
            System.out.println("Vérifiez le dossier 'data' à la racine du projet.");
        } else {
            System.out.println("✅ SUCCÈS : La base contient bien des données !");
        }
    }
}
