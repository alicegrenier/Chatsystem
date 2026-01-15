package chatsystem.util.database;

import chatsystem.contacts.Contact;
import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages the SQLite database for persistent storage of known contacts and chat history.
 * <p>
 * This class implements the Singleton pattern to ensure a single database connection
 * is shared across the application. It handles table creation, data insertion,
 * and history retrieval.
 * </p>
 */
public class DatabaseManager {

    // Unique instance (singleton)
    private static DatabaseManager instance;

    // SQL Connexion
    private Connection connection;

    // Path to the database
    // "data" directory will be created at the root of project
    private final String dbPath = "data/chatsystem.db";
    private final String url = "jdbc:sqlite:" + dbPath;

    /**
     * Private constructor : Initializes connexion and structure
     */
    private DatabaseManager() {
        try {
            // Assure that "data" directory exists
            File dbFile = new File(dbPath);
            if (dbFile.getParentFile() != null && !dbFile.getParentFile().exists()) {
                boolean created = dbFile.getParentFile().mkdirs();
                if (created) System.out.println("[DB] Directory 'data' created.");
            }

            System.out.println("[DB] Connecting to database at: " + url);

            // Establishing connexion
            connection = DriverManager.getConnection(url);

            // Create tables if they don't exist i.e. on first launch of the app
            createTablesIfNotExist();

        } catch (SQLException e) {
            System.err.println("[DB] Connection failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Point d'accès unique à l'instance (Thread-safe simple)
     */
    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    /**
     * Creates the structure of the database if it is empty
     */
    private void createTablesIfNotExist() throws SQLException {
        // Table Contact : Stocke les utilisateurs connus
        String createContact = "CREATE TABLE IF NOT EXISTS Contact (\n"
                + " id TEXT PRIMARY KEY,\n"     // L'IP sert d'identifiant unique
                + " nickname TEXT NOT NULL,\n"
                + " connected INTEGER\n"        // 1 = true, 0 = false (bien que peu utilisé ici)
                + ");";

        // Table Message : Stocke l'historique
        String createMessage = "CREATE TABLE IF NOT EXISTS Message (\n"
                + " id INTEGER PRIMARY KEY AUTOINCREMENT,\n"
                + " sender_ip TEXT,\n"
                + " receiver_ip TEXT,\n"
                + " content TEXT NOT NULL,\n"
                + " timestamp DATETIME DEFAULT CURRENT_TIMESTAMP,\n"
                + " FOREIGN KEY (sender_ip) REFERENCES Contact(id),\n"
                + " FOREIGN KEY (receiver_ip) REFERENCES Contact(id)\n"
                + ");";

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createContact);
            stmt.execute(createMessage);
            System.out.println("[DB] Tables checked/created successfully.");
        }
    }

    // ==========================================
    //              GESTION DES MESSAGES
    // ==========================================

    /**
     * Sauvegarde un message envoyé ou reçu.
     */
    public void insertMessage(String senderIp, String receiverIp, String content) {
        String sql = "INSERT INTO Message(sender_ip, receiver_ip, content) VALUES(?,?,?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, senderIp);
            pstmt.setString(2, receiverIp);
            pstmt.setString(3, content);
            pstmt.executeUpdate();
            //System.out.println("[DB] Message saved."); // Décommentez pour debug
        } catch (SQLException e) {
            System.err.println("[DB] Error saving message: " + e.getMessage());
        }
    }

    /**
     * Récupère tout l'historique de conversation entre MOI et une AUTRE personne.
     * Trie les messages par ordre chronologique.
     * @param myIp Mon adresse IP
     * @param otherIp L'adresse IP de l'interlocuteur
     * @return Liste de messages formatés
     */
    public List<String[]> getHistory(String myIp, String otherIp) {
        List<String[]> history = new ArrayList<>();

        // Requête : On veut les messages où (Je suis l'expéditeur ET il est destinataire) OU l'inverse.
        String sql = "SELECT sender_ip, content, timestamp FROM Message " +
                "WHERE (sender_ip = ? AND receiver_ip = ?) " +
                "OR (sender_ip = ? AND receiver_ip = ?) " +
                "ORDER BY timestamp ASC";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, myIp);
            pstmt.setString(2, otherIp);
            pstmt.setString(3, otherIp);
            pstmt.setString(4, myIp);

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String senderIp = rs.getString("sender_ip");
                String msg = rs.getString("content");
                String time = rs.getString("timestamp");

                // Déterminer le nom à afficher
                String senderName = senderIp.equals(myIp) ? "Me" : getNicknameByIp(senderIp);
                if (senderName == null) senderName = senderIp; // Fallback sur IP

                // On ajoute un tableau de String au lieu d'une simple String formatée
                history.add(new String[]{senderIp, msg, time});
            }
        } catch (SQLException e) {
            System.err.println("[DB] Error retrieving history: " + e.getMessage());
        }
        return history;
    }

    // ==========================================
    //              GESTION DES CONTACTS
    // ==========================================

    /**
     * Met à jour un contact s'il existe, ou l'insère s'il est nouveau (UPSERT).
     * Utile quand on reçoit un broadcast UDP.
     */
    public void upsertContact(Contact contact) {
        // Syntaxe SQLite pour "Insert or Update"
        String sql = "INSERT INTO Contact(id, nickname, connected) VALUES(?,?,1) " +
                "ON CONFLICT(id) DO UPDATE SET nickname=excluded.nickname, connected=1";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, contact.getIpAddress());
            pstmt.setString(2, contact.getNickname());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[DB] Error updating contact: " + e.getMessage());
        }
    }

    /**
     * Récupère tous les contacts déjà rencontrés (pour le Menu au démarrage).
     */
    public List<Contact> getAllKnownContacts() {
        List<Contact> contacts = new ArrayList<>();
        String sql = "SELECT id, nickname FROM Contact";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String ip = rs.getString("id");
                String nick = rs.getString("nickname");
                contacts.add(new Contact(nick, ip));
            }
        } catch (SQLException e) {
            System.err.println("[DB] Error fetching contacts: " + e.getMessage());
        }
        return contacts;
    }

    /**
     * Méthode utilitaire interne pour retrouver un pseudo via IP
     */
    private String getNicknameByIp(String ip) {
        String sql = "SELECT nickname FROM Contact WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, ip);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("nickname");
            }
        } catch (SQLException e) {
            // Ignorer
        }
        return null;
    }

    /**
     * Marque un contact comme déconnecté dans la base de données.
     * @param ipAddress L'adresse IP du contact qui vient de se déconnecter.
     */
    public void setContactOffline(String ipAddress) {
        String sql = "UPDATE Contact SET connected = 0 WHERE id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, ipAddress);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                // System.out.println("[DB] Contact " + ipAddress + " set to OFFLINE.");
            } else {
                // System.out.println("[DB] Contact " + ipAddress + " not found in DB.");
            }

        } catch (SQLException e) {
            System.err.println("[DB] Error setting contact offline: " + e.getMessage());
        }
    }
}