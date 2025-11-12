//package src/main/java/org/example ;
import org.example.BroadcastingClient;
import org.example.BroadcastingServer;
import org.example.ContactList;
import org.junit.Assert;
import org.junit.Before ;
import org.junit.FixMethodOrder;
import org.junit.Test ;
import org.junit.Assert.*;
import org.junit.runners.MethodSorters;

import java.lang.* ;
import java.io.IOException;
import java.net.*;
import java.util.* ;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class BroadcastingTest {
    BroadcastingClient client ;
    BroadcastingServer server ;
    ContactList testList ;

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
    public void TestA_AddingFirstContact() {
        testList = BroadcastingServer.receiveContact("Alice", "192.168.56.1");
        System.out.println(testList.toString());
        Assert.assertEquals("Testing first nickname", "Alice", testList.getContactList().get(0).getNickname());
        Assert.assertEquals("Testing first IP address", "192.168.56.1", testList.getContactList().get(0).getIpAddress());
    }
    @Test
    public void TestB_AddingSecondContact() {
        testList = BroadcastingServer.receiveContact("Claire", "192.168.56.1");
        System.out.println(testList.toString());
        Assert.assertEquals("Testing second nickname", "Claire", testList.getContactList().get(1).getNickname());
        Assert.assertEquals("Testing second IP address", "192.168.56.1", testList.getContactList().get(1).getIpAddress());
    }

    /*@Test
    public void TestC_Unicity() {
        testList = BroadcastingServer.receiveContact("Claire", "192.168.56.1");
        System.out.println(testList.toString());
        Assert.assertThrows()
        Assert.assertEquals("Testing second nickname", IndexOutOfBoundsException, testList.getContactList().get(2).getNickname());
        //Assert.assertEquals("Testing second IP address", "192.168.56.1", testList.getContactList().get(1).getIpAddress());
    }*/

    /*@Test
    public void TestD_AddingMultipleContactsSimultaneously() {
        testList = BroadcastingServer.receiveContact("Carole", "192.168.56.1");
        //testList = BroadcastingServer.receiveContact("Sacha", "192.168.56.1");
        System.out.println(testList.toString());
        Assert.assertEquals("Testing for Carole", "Carole", testList.getContactList().get(2).getNickname());
        //Assert.assertEquals("Testing for Sacha", "Sacha", testList.getContactList().get(1).getNickname());
    }*/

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
