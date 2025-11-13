//package src/main/java/org/example ;
import org.example.BroadcastingClient;
import org.example.BroadcastingServer;
import org.example.ContactList;
import org.junit.Assert;
import org.junit.Before ;
import org.junit.FixMethodOrder;
import org.junit.Test ;
import org.junit.runners.MethodSorters;

import java.lang.* ;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class ContactListTest {
    BroadcastingClient client ;
    BroadcastingServer server ;
    ContactList testList ;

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

    @Test
    public void TestA_AddingFirstContact() {
        testList = BroadcastingServer.receiveContact("Alice", "192.168.56.1");
        System.out.println(testList.toString());
        Assert.assertEquals("Testing first nickname", "Alice", testList.getContactList().get(0).getNickname());
        Assert.assertEquals("Testing first IP address", "192.168.56.1", testList.getContactList().get(0).getIpAddress());
    }
    @Test
    public void TestB_AddingSecondContact() {
        testList = BroadcastingServer.receiveContact("Claire", "192.168.56.2");
        System.out.println(testList.toString());
        Assert.assertEquals("Testing second nickname", "Claire", testList.getContactList().get(1).getNickname());
        Assert.assertEquals("Testing second IP address", "192.168.56.2", testList.getContactList().get(1).getIpAddress());
    }

    @Test
    public void TestC_NicknameUnicity() {
        testList = BroadcastingServer.receiveContact("Kevin", "192.168.56.1");
        System.out.println(testList.toString());
        Assert.assertEquals("Testing changed nickname", "Kevin", testList.getContactList().get(0).getNickname());
    }

    @Test
    public void TestD_AddingMultipleContactsSimultaneously() {
        testList = BroadcastingServer.receiveContact("Carole", "192.168.56.3");
        testList = BroadcastingServer.receiveContact("Sacha", "192.168.56.4");
        System.out.println(testList.toString());
        Assert.assertEquals("Testing for Carole", "Carole", testList.getContactList().get(2).getNickname());
        Assert.assertEquals("Testing for Sacha", "Sacha", testList.getContactList().get(3).getNickname());
    }
}
