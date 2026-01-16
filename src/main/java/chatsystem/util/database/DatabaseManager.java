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

    /** Unique instance of the DatabaseManager (Singleton). */
    private static DatabaseManager instance;

    /** The active connection to the SQLite database. */
    private Connection connection;

    /** File path to the database file. */
    private final String dbPath = "data/chatsystem.db";

    /** JDBC Connection URL. */
    private final String url = "jdbc:sqlite:" + dbPath;

    /**
     * Private constructor to prevent external instantiation.
     * Initializes the connection and creates the directory structure if missing.
     */
    private DatabaseManager() {
        try {
            // Assure that "data" directory exists before creating the DB file.
            File dbFile = new File(dbPath);
            if (dbFile.getParentFile() != null && !dbFile.getParentFile().exists()) {
                final boolean created = dbFile.getParentFile().mkdirs();
            }

            // Establish the JDBC connection (automatically creates the file if missing).
            connection = DriverManager.getConnection(url);

            // Create tables if they don't exist i.e. on first launch of the app.
            createTablesIfNotExist();

        } catch (SQLException e) {
            System.err.println("[DB] Connection failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Retrieves the singleton instance of the DatabaseManager.
     * Thread-safe initialization.
     *
     * @return The singleton instance.
     */
    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    /**
     * Initializes the database tables.
     * Creates 'Contact' and 'Message' tables if they do not already exist.
     *
     * @throws SQLException If a database access error occurs.
     */
    private void createTablesIfNotExist() throws SQLException {
        // Table Contact: Stores known users. IP address is the primary key (ID).
        String createContact = "CREATE TABLE IF NOT EXISTS Contact (\n"
                + " id TEXT PRIMARY KEY,\n"     // IP address acts as unique ID.
                + " nickname TEXT NOT NULL,\n"
                + " connected INTEGER\n"        // 1 = true, 0 = false.
                + ");";

        // Table Message: Stores chat history between users.
        String createMessage = "CREATE TABLE IF NOT EXISTS Message (\n"
                + " id INTEGER PRIMARY KEY AUTOINCREMENT,\n"
                + " sender_ip TEXT,\n"
                + " receiver_ip TEXT,\n"
                + " content TEXT NOT NULL,\n"
                + " timestamp DATETIME DEFAULT CURRENT_TIMESTAMP,\n"
                + " FOREIGN KEY (sender_ip) REFERENCES Contact(id),\n"
                + " FOREIGN KEY (receiver_ip) REFERENCES Contact(id)\n"
                + ");";

        try (Statement statement = connection.createStatement()) {
            statement.execute(createContact);
            statement.execute(createMessage);
        }
    }

    /**
     * Stores a timestamped message to the database whether it's been sent or received.
     *
     * @param senderIp   The IP address of the sender.
     * @param receiverIp The IP address of the recipient.
     * @param content    The text content of the message.
     */
    public void insertMessage(String senderIp, String receiverIp, String content) {
        String sql = "INSERT INTO Message(sender_ip, receiver_ip, content) VALUES(?,?,?)";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, senderIp);
            preparedStatement.setString(2, receiverIp);
            preparedStatement.setString(3, content);
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[DB] Error saving message in database: " + e.getMessage());
        }
    }

    /**
     * Retrieves the complete chat history between the local user and a specific peer.
     * Messages are ordered chronologically.
     *
     * @param myIp    The local user's IP address.
     * @param otherIp The peer's IP address.
     * @return A list of string arrays, where each array contains {senderIp, message, timestamp} to facilitate display.
     */
    public List<String[]> getHistory(String myIp, String otherIp) {
        List<String[]> history = new ArrayList<>();

        // Query: Select messages where (Sender=Me AND Receiver=You) OR (Sender=You AND Receiver=Me)
        String sql = "SELECT sender_ip, content, timestamp FROM Message " +
                "WHERE (sender_ip = ? AND receiver_ip = ?) " +
                "OR (sender_ip = ? AND receiver_ip = ?) " +
                "ORDER BY timestamp ASC";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, myIp);
            preparedStatement.setString(2, otherIp);
            preparedStatement.setString(3, otherIp);
            preparedStatement.setString(4, myIp);

            ResultSet queryResult = preparedStatement.executeQuery();

            while (queryResult.next()) {
                String senderIp = queryResult.getString("sender_ip");
                String msg = queryResult.getString("content");
                String time = queryResult.getString("timestamp");

                history.add(new String[]{senderIp, msg, time});
            }
        } catch (SQLException e) {
            System.err.println("[DB] Error retrieving history: " + e.getMessage());
        }
        return history;
    }

    /**
     * Inserts a new contact or updates an existing one.
     * <p>
     * If the contact's ID (IP) already exists, the nickname is updated.
     * This is typically called when a UDP broadcast is received.
     *
     * @param contact The Contact object to store in database.
     */
    public void upsertContact(Contact contact) {
        // SQLite syntax for "Upsert" (Update on Conflict)
        String sql = "INSERT INTO Contact(id, nickname, connected) VALUES(?,?,1) " +
                "ON CONFLICT(id) DO UPDATE SET nickname=excluded.nickname, connected=1";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, contact.getIpAddress());
            preparedStatement.setString(2, contact.getNickname());
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[DB] Error updating contact: " + e.getMessage());
        }
    }

    /**
     * Retrieves all contacts stored in the database.
     * Used to populate the contact list at application startup.
     *
     * @return A list of all known Contact objects.
     */
    public List<Contact> getAllKnownContacts() {
        List<Contact> contacts = new ArrayList<>();
        String sql = "SELECT id, nickname FROM Contact";

        try (Statement statement = connection.createStatement();
             ResultSet queryResult = statement.executeQuery(sql)) {

            while (queryResult.next()) {
                String ip = queryResult.getString("id");
                String nickname = queryResult.getString("nickname");
                contacts.add(new Contact(nickname, ip));
            }
        } catch (SQLException e) {
            System.err.println("[DB] Error fetching contacts: " + e.getMessage());
        }
        return contacts;
    }

    /**
     * Marks a specific contact as offline in the database.
     *
     * @param ipAddress The IP address of the disconnected user.
     */
    public void setContactOffline(String ipAddress) {
        String sql = "UPDATE Contact SET connected = 0 WHERE id = ?";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, ipAddress);
            int rowsAffected = preparedStatement.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[DB] Error setting contact offline: " + e.getMessage());
        }
    }

    /**
     * Closes the connection to the database.
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}