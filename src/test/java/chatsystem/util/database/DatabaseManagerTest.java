package chatsystem.util.database;

import chatsystem.contacts.Contact;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Integration tests for the {@link DatabaseManager}.
 * <p>
 * These tests verify that:
 * <ul>
 * <li>Tables are created correctly.</li>
 * <li>Messages are inserted and retrieved in chronological order.</li>
 * <li>Contacts are correctly created and updated (UPSERT logic).</li>
 * </ul>
 * <p>
 * <b>Warning:</b> This test manipulates the file "data/chatsystem.db".
 * It deletes it before and after tests to ensure a clean state.
 * Therefore, it should not be run on a machine that has important data stored in the database.
 */
public class DatabaseManagerTest {

    private DatabaseManager dbManager;
    private final String dbPath = "data/chatsystem.db";

    /**
     * Sets up the test environment.
     * <p>
     * 1. Resets the Singleton instance.
     * 2. Deletes the old database file to start fresh.
     * 3. Initializes the DatabaseManager.
     */
    @Before
    public void setUp() throws Exception {
        // Clean up before each test
        forceCleanDatabase();

        // Clean initialization
        dbManager = DatabaseManager.getInstance();
    }

    /**
     * Cleans up after tests.
     * <p>
     * Runs after each test to remove the database file and release resources.
     * </p>
     *
     * @throws Exception If reflection or file manipulation fails.
     */
    @After
    public void tearDown() throws Exception {
        forceCleanDatabase();
    }

    /**
     * Method to close the connection and delete the database file.
     * <p>
     * Since the database file might be locked,
     * this method implements a <b>Retry Loop</b> mechanism.
     * It tries to delete the database multiple times.
     * </p>
     *
     * @throws Exception If the file cannot be deleted after multiple attempts.
     */
    private void forceCleanDatabase() throws Exception {
        // Close SQL connexion
        try {
            // Get the current instance without triggering a new creation if null
            DatabaseManager instance = DatabaseManager.getInstance();
            instance.closeConnection();
        } catch (Exception e) {
            // Ignore if connection is already closed or instance is null
        }

        // Singleton reset
        Field instance = DatabaseManager.class.getDeclaredField("instance");
        instance.setAccessible(true);
        instance.set(null, null);

        // Delete file with retry loop
        File dbFile = new File(dbPath);
        if (dbFile.exists()) {
            System.gc();

            boolean deleted = dbFile.delete();
            int retries = 0;

            // Retry while the file is locked (max 20 times = 2 seconds)
            while (!deleted && retries < 20) {
                Thread.sleep(100);
                System.gc();
                deleted = dbFile.delete();
                retries++;
            }

            if (!deleted) {
                throw new java.io.IOException("FATAL: Impossible to delete " + dbPath + " after " + retries + " tries. File is locked.");
            }
        }
    }

    /**
     * Verifies the proper initialization of the DatabaseManager.
     * <p>
     * This test ensures that:
     * <ol>
     * <li>The Singleton instance is correctly instantiated (not null).</li>
     * <li>The database file is physically created on the disk.</li>
     * </ol>
     */
    @Test
    public void databaseInitializationAndFileCreationTest() {
        System.out.println("--- Starting databaseInitializationAndFileCreationTest ---");

        assertNotNull("The DatabaseManager instance should have been initialized in setUp()", dbManager);

        File databaseFile = new File(dbPath);
        boolean isFileCreated = databaseFile.exists();
        assertTrue("The database file (" + dbPath + ") should exist on the disk after initialization", isFileCreated);
    }

    /**
     * Verifies the full message lifecycle: Insertion and History Retrieval.
     * Checks that messages are filtered by user and ordered by timestamp.
     */
    @Test
    public void messageHistoryTest() throws InterruptedException {
        System.out.println("--- Starting messageHistoryTest ---");

        String myIp = "192.168.1.10";
        String otherIp = "192.168.1.20";
        String thirdIp = "192.168.1.30";

        // Insert messages between Me and Other
        dbManager.insertMessage(myIp, otherIp, "Hello other!");
        Thread.sleep(1050); // Ensure timestamp difference
        dbManager.insertMessage(otherIp, myIp, "Hi Me!");

        // Insert unrelated messages (Me and Third)
        dbManager.insertMessage(myIp, thirdIp, "Hello third");

        // Retrieve history with Other
        List<String[]> history = dbManager.getHistory(myIp, otherIp);
        assertEquals("History should contain exactly 2 messages", 2, history.size());

        // Check first message
        assertEquals("sender_ip should be my ip", myIp, history.get(0)[0]);
        assertEquals("The message retrieved should be 'Hello other'", "Hello other!", history.get(0)[1]);

        // Check second message
        assertEquals("sender_ip should be otherIp", otherIp, history.get(1)[0]);
        assertEquals("The message retrieved should be 'Hi, Me!'", "Hi Me!", history.get(1)[1]);
    }

    /**
     * Verifies the upsert logic for contacts.
     * <p>
     * Scenario:
     * 1. Insert a new contact.
     * 2. Verify it exists.
     * 3. Update the same contact (same IP) with a new nickname.
     * 4. Verify the nickname is updated and no duplicate is created.
     */
    @Test
    public void contactUpsertTest() {
        System.out.println("--- Starting contactUpsertTest ---");

        String ip = "10.0.0.5";
        Contact c1 = new Contact("OldName", ip);

        dbManager.upsertContact(c1);

        List<Contact> contacts = dbManager.getAllKnownContacts();
        assertEquals("Should have 1 contact", 1, contacts.size());
        assertEquals("OldName", contacts.get(0).getNickname());

        // Update contact (Same IP, New Nickname)
        Contact c2 = new Contact("NewName", ip);
        dbManager.upsertContact(c2);

        contacts = dbManager.getAllKnownContacts();
        assertEquals("Should still have only 1 contact", 1, contacts.size());
        assertEquals("Nickname should be updated", "NewName", contacts.get(0).getNickname());
    }

    /**
     * Verifies setting a contact offline.
     */
    @Test
    public void setOfflineTest() {
        System.out.println("--- Starting setOfflineTest ---");
        String ip = "10.0.0.8";
        Contact c = new Contact("User", ip);

        dbManager.upsertContact(c);

        try {
            dbManager.setContactOffline(ip);
        } catch (Exception e) {
            fail("setContactOffline threw an exception: " + e.getMessage());
        }
    }
}