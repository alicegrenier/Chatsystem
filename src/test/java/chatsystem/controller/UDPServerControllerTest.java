package chatsystem.controller;

import chatsystem.contacts.Contact;
import chatsystem.contacts.ContactList;
import chatsystem.network.UDPMessage;
import chatsystem.util.database.DatabaseManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import java.io.File;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Unit tests for the {@link UDPServerController} class.
 * <p>
 * This class isolates and verifies the business logic responsible for processing
 * incoming UDP network packets. It tests the system's reaction to standard protocols:
 * <ul>
 * <li><b>LOGIN (Type 3):</b> Adding a new user.</li>
 * <li><b>CHANGE (Type 2):</b> Updating an existing user's nickname.</li>
 * <li><b>QUIT (Type 1):</b> Removing or setting a user offline.</li>
 * </ul>
 * <p>
 * <b>Test Strategy:</b> Since the controller interacts with global Singletons
 * ({@link ContactList} and {@link DatabaseManager}), this test class uses Java Reflection
 * to reset these instances to {@code null} before each test, ensuring total isolation.
 */
public class UDPServerControllerTest {

    private UDPServerController controller;
    private ContactList contactList;
    private final String dbPath = "data/chatsystem.db";

    /**
     * Sets up the test environment.
     * <p>
     * Runs before each test to start fresh.
     * It forces a database cleanup, resets Singletons, and initializes the controller.
     * </p>
     *
     * @throws Exception If reflection or file manipulation fails.
     */
    @Before
    public void setUp() throws Exception {
        // Clean up database
        forceCleanDatabase();

        // Reset ContactList singleton
        Field clInstance = ContactList.class.getDeclaredField("instance");
        clInstance.setAccessible(true);
        clInstance.set(null, null);

        // Initialize new objects for the test
        contactList = ContactList.getInstance();
        controller = new UDPServerController("MyNickname", contactList);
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

    private void forceCleanDatabase() throws Exception {
        // Close sql connexion
        try {
            DatabaseManager.getInstance().closeConnection();
        } catch (Exception e) {
            // Ignore if connection is already closed or instance is null
        }

        // Reset DatabaseManager singleton
        Field dbInstance = DatabaseManager.class.getDeclaredField("instance");
        dbInstance.setAccessible(true);
        dbInstance.set(null, null);

        // Delete database file with retry loop
        File dbFile = new File(dbPath);
        if (dbFile.exists()) {
            System.gc();
            boolean deleted = dbFile.delete();
            int retries = 0;
            while (!deleted && retries < 20) {
                Thread.sleep(100);
                System.gc();
                deleted = dbFile.delete();
                retries++;
            }
            if (!deleted) {
                throw new java.io.IOException("FATAL: Impossible to delete database file.");
            }
        }
    }

    /**
     * Verifies correct handling of a Type 3 message (LOGIN/DISCOVERY).
     * <p>
     * Scenario: A new user broadcasts their presence.
     * Expected: The user is added to the ContactList.
     * </p>
     */
    @Test
    public void handleLoginMessageTest() {
        System.out.println("--- Starting handleLoginMessageTest ---");

        String senderIp = "10.0.0.50";
        String senderName = "NewUser";

        // Simulate receiving a LOGIN message
        UDPMessage message = new UDPMessage(senderName, senderIp);
        message.analyzeMessageContent(); // Detects Type 3

        controller.handleUDPMessage(message);

        assertTrue("New user should be added to ContactList", contactList.hasIPAddress(senderIp));
        assertEquals("Nickname should be correct", senderName, contactList.getContactByIp(senderIp).getNickname());
    }

    /**
     * Verifies correct handling of a Type 2 message (CHANGE NICKNAME).
     * <p>
     * Scenario: An existing user changes their nickname.
     * Expected: The ContactList updates the nickname for that IP.
     * </p>
     */
    @Test
    public void handleChangeNicknameMessageTest() throws Exception {
        System.out.println("--- Starting handleChangeNicknameMessageTest ---");

        String senderIp = "10.0.0.51";

        // Setup: User exists initially
        contactList.addContact(new Contact("OldName", senderIp));

        // Simulate receiving CHANGE message
        String content = "#CHANGE#NewName";
        UDPMessage message = new UDPMessage(content, senderIp);
        message.analyzeMessageContent(); // Detects Type 2

        controller.handleUDPMessage(message);

        assertEquals("Nickname should be updated in ContactList", "NewName", contactList.getContactByIp(senderIp).getNickname());
    }

    /**
     * Verifies correct handling of a Type 1 message (QUIT).
     * <p>
     * Scenario: A user leaves the application.
     * Expected: The user is removed from the active ContactList (is marked offline).
     * </p>
     */
    @Test
    public void handleQuitMessageTest() throws Exception {
        System.out.println("--- Starting handleQuitMessageTest ---");

        String senderIp = "10.0.0.52";
        Contact user = new Contact("User", senderIp);
        contactList.addContact(user);

        assertTrue("User should be online initially", user.isOnline());

        // Simulate receiving QUIT message from user
        String content = "#QUIT#";
        UDPMessage message = new UDPMessage(content, senderIp);
        message.analyzeMessageContent(); // Detects Type 1

        controller.handleUDPMessage(message);

        // In ContactList, removeContact sets the user as offline but does not remove it from the contact list
        Contact retrieved = contactList.getContactByIp(senderIp);

        assertNotNull("User object should still exist in the contact list", retrieved);
        assertFalse("User should be marked offline", retrieved.isOnline());
    }
}