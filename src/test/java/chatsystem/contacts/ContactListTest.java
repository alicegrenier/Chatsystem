package chatsystem.contacts ;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for the {@link ContactList} class.
 * <p>
 * Checks the Singleton behavior, list management, exception handling,
 * and the Observer pattern implementation.
 */
public class ContactListTest {

    /** ContactList instance for all tests. */
    private ContactList contactList;

    /**
     * Sets up the test environment.
     * Retrieves the Singleton instance and clears it to ensure a fresh state for each test.
     */
    @Before
    public void setUp() {
        contactList = ContactList.getInstance() ;
        contactList.clear() ;
    }

    /**
     * Cleans up after tests.
     */
    @After
    public void cleanUp() {
        contactList.clear() ;
    }

    /**
     * Verifies the Singleton pattern contract.
     * Multiple calls to {@code getInstance()} must return the exact same object reference.
     */
    @Test
    public void singletonInstanceTest() {
        System.out.println("--- Starting singletonInstanceTest ---");
        ContactList instance1 = ContactList.getInstance() ;
        ContactList instance2 = ContactList.getInstance() ;

        assertSame("Both instances should be the same object", instance1,instance2) ;
    }

    /**
     * Verifies adding a valid contact and retrieving it by IP.
     */
    @Test
    public void addAndRetrieveContactTest() throws NicknameAlreadyExists {
        System.out.println("--- Starting addAndRetrieveTest ---");
        String ip = "192.168.1.48";
        String nickname = "Alice";
        Contact newContact = new Contact(nickname, ip);

        contactList.addContact(newContact);

        // Verifications
        assertTrue("Nickname should be present", contactList.hasNickname(nickname));
        assertEquals("We should be able to retrieve the contact by its ip address", newContact, contactList.getContactByIp(ip));
        assertNull("Unknown ip address should return null", contactList.getContactByIp("0.0.0.0"));
    }

    /**
     * Verifies that adding a contact with a nickname that is already used
     * by another online user throws an exception.
     */
    @Test(expected = NicknameAlreadyExists.class)
    public void addDuplicateNicknameTest() throws NicknameAlreadyExists {
        System.out.println("--- Starting addDuplicateNicknameTest ---");
        Contact c1 = new Contact("Bob", "10.0.0.1");
        Contact c2 = new Contact("Bob", "10.0.0.2"); // Same nickname, different IP address

        contactList.addContact(c1);

        // Should raise a NicknameAlreadyExists exception because "Bob" is online
        contactList.addContact(c2);
    }

    /**
     * Verifies the logical deletion of a contact.
     * <p>
     * In ContactList, removeContact sets the user to offline
     * and does not remove the contact from the list.
     * The test checks the online status instead of checking for null.
     */
    @Test
    public void removeContactTest() throws NicknameAlreadyExists {
        System.out.println("--- Starting removeContactTest ---");
        String ip = "10.0.0.3" ;
        Contact c1 = new Contact("Alice", ip);
        contactList.addContact(c1);

        assertTrue(contactList.hasNickname("Alice"));
        assertTrue("Contact should be initially online", c1.isOnline());

        // Action: remove contact.
        contactList.removeContact(c1);

        assertFalse("Nickname should be available again (hasNickname checks online users)",
                contactList.hasNickname("Alice"));
        Contact retrieved = contactList.getContactByIp(ip);
        assertNotNull("Contact object should still exist in the contact list", retrieved);
        assertFalse("Contact should be marked as offline", retrieved.isOnline());
    }

    /**
     * Verifies the mechanism of changing a nickname for an existing user.
     */
    @Test
    public void changeNicknameTest() throws NicknameAlreadyExists {
        System.out.println("--- Starting changeNicknameTest ---");
        String ip = "10.0.0.4";
        Contact c1 = new Contact("Donald", ip);
        contactList.addContact(c1);

        // Action: change nickname with ip address.
        contactList.changeNickname("David", ip);

        assertFalse("Old nickname should not exist anymore", contactList.hasNickname("Donald"));
        assertTrue("New nickname should appear in contact list", contactList.hasNickname("David"));
        assertEquals("Nickname in contact object should be updated", "David", contactList.getContactByIp(ip).getNickname());
    }

    /**
     * Verifies that registered Observers are correctly notified of events.
     */
    @Test
    public void observerNotificationTest() throws NicknameAlreadyExists {
        System.out.println("--- Starting observerNotificationTest ---");

        // Use single-element arrays to allow modification inside inner class.
        final boolean[] addedCalled = {false};
        final boolean[] removedCalled = {false};
        final boolean[] changedCalled = {false};

        // Create and register a mock observer.
        ContactList.Observer testObserver = new ContactList.Observer() {
            @Override
            public void handleNewContact(Contact contact) {
                addedCalled[0] = true;
            }

            @Override
            public void handleContactRemoved(Contact contact) {
                removedCalled[0] = true;
            }

            @Override
            public void handleNicknameChanged(Contact contact, String previousNickname) {
                changedCalled[0] = true;
            }
        };

        contactList.addObserver(testObserver);

        // Trigger Add Event.
        Contact c = new Contact("Alice", "10.0.0.79");
        contactList.addContact(c);
        assertTrue("Observer should have been notified of the added contact", addedCalled[0]);

        // Trigger Change Event.
        contactList.changeNickname("Bob", "10.0.0.79");
        assertTrue("Observer should have been modified of the modified pseudonym", changedCalled[0]);

        // Trigger Remove Event.
        contactList.removeContact(c);
        assertTrue("Observer should have been notified of the deleted contact", removedCalled[0]);
    }

    /**
     * Verifies that a nickname becomes available again
     * once the user owning it disconnects from the app.
     */
    @Test
    public void nicknameReuseAfterDisconnectTest() throws NicknameAlreadyExists {
        System.out.println("--- Starting nicknameReuseAfterDisconnectTest ---");

        Contact userA = new Contact("Alice", "1.1.1.1");
        contactList.addContact(userA);

        // User A disconnects.
        contactList.removeContact(userA);
        assertFalse(userA.isOnline());

        // User B tries to take the name "Alice".
        Contact userB = new Contact("Alice", "2.2.2.2");

        try {
            contactList.addContact(userB);
        } catch (NicknameAlreadyExists e) {
            fail("Should be able to reuse nickname if previous owner is offline");
        }

        assertTrue("User B should be added successfully", contactList.hasIPAddress("2.2.2.2"));
        assertEquals("Alice", contactList.getContactByIp("2.2.2.2").getNickname());
    }

    /**
     * Verifies that if an existing user (identified by IP) reconnects,
     * their information is updated (set to online, nickname updated)
     * instead of throwing an error or creating a duplicate.
     */
    @Test
    public void reconnectionUpdatesExistingContactTest() throws NicknameAlreadyExists {
        System.out.println("--- Starting testReconnectionUpdatesExistingContact ---");

        String ip = "5.5.5.5";
        Contact original = new Contact("OriginalName", ip);
        contactList.addContact(original);

        // Simulate disconnection
        contactList.removeContact(original);
        assertFalse(contactList.getContactByIp(ip).isOnline());

        // Simulate Reconnection with a new nickname
        Contact reconnecting = new Contact("NewName", ip);
        contactList.addContact(reconnecting);

        Contact result = contactList.getContactByIp(ip);

        assertTrue("User should be back online", result.isOnline());
        assertEquals("Nickname should have been updated", "NewName", result.getNickname());
        assertEquals("There should still be only 1 contact object for this IP in the contactList", 1, contactList.size());
    }
}