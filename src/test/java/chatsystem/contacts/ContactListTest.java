package chatsystem.contacts ;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for the contact list including :
 * - Singleton behaviour
 * - Adding, deleting contacts
 * - Error handling
 * - Modification of pseudonym
 */
public class ContactListTest {

    private ContactList contactList;

    @Before
    public void setUp() {
        contactList = ContactList.getInstance() ;

        //Clearing contact list before each test
        contactList.clear() ;
    }

    @After
    public void tearDown() {
        contactList.clear() ;
    }

    /**
     * Testing the singleton pattern.
     * Two calls to getInstance must return the same reference.
     */
    @Test
    public void singletonInstanceTest() {
        System.out.println("--- Starting singleton test ---");
        ContactList instance1 = ContactList.getInstance() ;
        ContactList instance2 = ContactList.getInstance() ;

        assertSame("Both instances should be the same object", instance1,instance2) ;
    }

    /**
     * Testing adding a contact and retrieving it.
     */
    @Test
    public void addAndRetrieveContactTest() throws NicknameAlreadyExists {
        System.out.println("--- Starting add and retrieve test ---");
        String ip = "192.168.1.48";
        String nickname = "Alice";
        Contact newContact = new Contact(nickname, ip);

        contactList.addContact(newContact);

        // Verifications
        assertTrue("Pseudonym should be present", contactList.hasNickname(nickname));
        assertEquals("We should be able to retrieve the contact by its ip address", newContact, contactList.getContactByIp(ip));
        assertNull("Unknown ip address should return null", contactList.getContactByIp("0.0.0.0"));
    }

    /**
     * Tests that the exception is raised when a nickname is already used in the contact list
     */
    @Test(expected = NicknameAlreadyExists.class)
    public void addDuplicateNicknameTest() throws NicknameAlreadyExists {
        System.out.println("--- Starting addDuplicateNickname test ---");
        Contact c1 = new Contact("Bob", "10.0.0.1");
        Contact c2 = new Contact("Bob", "10.0.0.2"); // Same pseudonym, different ip address

        contactList.addContact(c1);

        // Should raise a NicknameAlreadyExists exception
        contactList.addContact(c2);
    }

    /**
     * Testing deleting a contact from the contact list.
     */
    @Test
    public void removeContactTest() throws NicknameAlreadyExists {
        System.out.println("--- Starting removeContact test ---");
        Contact c1 = new Contact("Claire", "10.0.0.3");
        contactList.addContact(c1);

        assertTrue(contactList.hasNickname("Claire"));

        contactList.removeContact(c1);

        assertFalse("Pseudonym should not be present anymore", contactList.hasNickname("Claire"));
        assertNull("Contact should not be retrieved by ip address anymore", contactList.getContactByIp("10.0.0.3"));
    }

    /**
     * Testing changing the nickname of an existing user.
     */
    @Test
    public void changeNicknameTest() throws NicknameAlreadyExists {
        System.out.println("--- Starting changeNickname test ---");
        String ip = "10.0.0.4";
        Contact c1 = new Contact("Donald", ip);
        contactList.addContact(c1);

        // Changing pseudonym with ip address
        contactList.changeNickname("David", ip);

        assertFalse("Old pseudonym should not exist anymore", contactList.hasNickname("Donald"));
        assertTrue("New pseudonym should appear in contact list", contactList.hasNickname("David"));

        assertEquals("Pseudonym in contact object should be updated", "David", contactList.getContactByIp(ip).getNickname());
    }

    /**
     * Complete test of the observer.
     * Verifying that the observer interface methods are called when events happen
     * (adding a contact, changing a nickname, deleting a contact).
     */
    @Test
    public void observerNotificationTest() throws NicknameAlreadyExists {
        System.out.println("--- Starting observerNotification test ---");
        // To be able to be able to modify them inside anonymous classes
        final boolean[] addedCalled = {false};
        final boolean[] removedCalled = {false};
        final boolean[] changedCalled = {false};

        // Creating observer
        ContactList.Observer testObserver = new ContactList.Observer() {
            @Override
            public void handleNewContact(Contact contact) {
                addedCalled[0] = true;
            }

            /*@Override
            public void handleContactRemoved(Contact contact) {
                removedCalled[0] = true;
            }*/

            @Override
            public void handleNicknameChanged(Contact contact, String previousNickname) {
                changedCalled[0] = true;
            }
        };

        contactList.addObserver(testObserver);

        Contact c = new Contact("Alice", "10.0.0.79");
        contactList.addContact(c);
        assertTrue("Observer should have been notified of the added contact", addedCalled[0]);

        contactList.changeNickname("Bob", "10.0.0.79");
        assertTrue("Observer should have been modified of the modified pseudonym", changedCalled[0]);

        /*contactList.removeContact(c);
        assertTrue("Observer should have been notified of the deleted contact", removedCalled[0]);
         */
    }
}

