//package src/main/java/org/example ;
import org.example.BroadcastingClient;
import org.example.BroadcastingServer;
import org.example.ContactList;
import org.junit.Assert;
import org.junit.Before ;
import org.junit.Test ;
import org.junit.Assert.*;
import java.lang.* ;
import java.io.IOException;
import java.net.*;
import java.util.* ;

public class BroadcastingTest {
    BroadcastingClient client;
    BroadcastingServer server ;

    @Before
    public void setup(){
        try {
            //System.out.println("Entering setup");
            server = new BroadcastingServer() ;
            server.start();
            client = new BroadcastingClient();
            //System.out.println("setup over");
        } catch (Exception e) {
            System.out.println("Exception raised during tests setup");
        }
    }

    /*@Test
    public void ReceivingTest() {
        System.out.println("Entering ReceivingTest");
        try {
            System.out.println("launching thread");
            new Thread(server).start() ;
            System.out.println("thread launched, now broadcasting");
            client.broadcastAll() ;
            System.out.println("broadcast done");
        } catch (Exception e) {
            System.out.println("Exception raised in test function receivingTest") ;
        }

    }*/

    @Test
    public void ContactListTest() {
        ContactList testList = BroadcastingServer.receiveContact("Alice");
        System.out.println(testList.toString());
        Assert.assertEquals("Testing first list", "Alice ; ", testList.toString());
        testList = BroadcastingServer.receiveContact("Claire");
        System.out.println(testList.toString());
        Assert.assertEquals("Testing second list", "Alice ; Claire ; ", testList.toString());
    }

    /*@After
    public void tearDown() {
        try {
        client.broadcast("end", InetAddress.getByName("255.255.255.255"));
        client.close();
        } catch (Exception e) {
            System.out.println("Exception raised during test tear down");
        }
    }*/
}
