//package src/main/java/org/example ;
import chatsystem.network.BroadcastingClient;
import chatsystem.network.BroadcastingServer;
import chatsystem.contacts.Contact;
import chatsystem.contacts.ContactList;
import org.junit.Assert;
import org.junit.Before ;
import org.junit.FixMethodOrder;
import org.junit.Test ;
import org.junit.runners.MethodSorters;

import java.lang.* ;
import java.util.ArrayList;

/**
 * Unit tests for the ContactList class
 *
 * Tests are executed in alphabetical order to ensure predictable state
 * progression, since the ContactList class is a singleton and retains data
 * between tests.
 */

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class ContactListTest {
    BroadcastingClient client ;
    BroadcastingServer server ;
    ContactList testList ;

    /**
     * Initializes a broadcasting server and client before each test.
     */
    @Before
    public void setup(){
        try {
            server = new BroadcastingServer() ;
            server.start();
            client = new BroadcastingClient();
        } catch (Exception e) {
            System.out.println("Exception raised during tests setup");
        }
    }

    /**
     * Tests that the first contact is correctly added to the list.
     */
    @Test
    public void TestA_AddingFirstContact() {
        testList = BroadcastingServer.receiveContact("Alice", "192.168.56.1");
        System.out.println(testList.toString());
        Assert.assertEquals("Testing first nickname", "Alice", testList.getContactList().get(0).getNickname());
        Assert.assertEquals("Testing first IP address", "192.168.56.1", testList.getContactList().get(0).getIpAddress());
    }

    /**
     * Tests adding a second contact to the list.
     */
    @Test
    public void TestB_AddingSecondContact() {
        testList = BroadcastingServer.receiveContact("Claire", "192.168.56.2");
        System.out.println(testList.toString());
        Assert.assertEquals("Testing second nickname", "Claire", testList.getContactList().get(1).getNickname());
        Assert.assertEquals("Testing second IP address", "192.168.56.2", testList.getContactList().get(1).getIpAddress());
    }

    /**
     * Tests that contacts with identical addresses get their nickname updated.
     */
    @Test
    public void TestC_NicknameUnicity() {
        testList = BroadcastingServer.receiveContact("Kevin", "192.168.56.1");
        System.out.println(testList.toString());
        Assert.assertEquals("Testing changed nickname", "Kevin", testList.getContactList().get(0).getNickname());
    }

    /**
     * Tests adding multiple contacts in succession
     */
    @Test
    public void TestD_AddingMultipleContactsSimultaneously() {
        testList = BroadcastingServer.receiveContact("Carole", "192.168.56.3");
        testList = BroadcastingServer.receiveContact("Sacha", "192.168.56.4");
        System.out.println(testList.toString());
        Assert.assertEquals("Testing for Carole", "Carole", testList.getContactList().get(2).getNickname());
        Assert.assertEquals("Testing for Sacha", "Sacha", testList.getContactList().get(3).getNickname());
    }

    /**
     * Tests adding the same pseudo with a different IP (checks that the contact is not added)
     */
    @Test
    public void TestE_DifferentIpSamePseudo() {
        ArrayList<Contact> expectedList = new ArrayList<Contact>() ;
        testList = BroadcastingServer.receiveContact("Sacha", "192.168.56.5");
        Contact Kevin = new Contact("Kevin", "192.168.56.1") ;
        Contact Claire = new Contact("Claire", "192.168.56.2") ;
        Contact Carole = new Contact("Carole", "192.168.56.3") ;
        Contact Sacha = new Contact("Sacha", "192.168.56.4") ;
        expectedList.add(0, Kevin) ;
        expectedList.add(1, Claire) ;
        expectedList.add(2, Carole) ;
        expectedList.add(3, Sacha) ;
        int i ;
        for (i = 0 ; i < 4 ; i++) {
            Assert.assertEquals("Testing contacts", expectedList.get(i).getNickname(), testList.getContactList().get(i).getNickname());
            Assert.assertEquals("Testing contacts", expectedList.get(i).getIpAddress(), testList.getContactList().get(i).getIpAddress());
        }
    }

    /**
     * Tests adding the same pseudo with the same IP (checks that the contact is not added)
     */
    @Test
    public void TestF_SamePseudoSameIP() {
        testList = BroadcastingServer.receiveContact("Sacha", "192.168.56.4");
        Assert.assertEquals("Testing that the length remains four", 4, testList.getContactList().size());
    }
}
