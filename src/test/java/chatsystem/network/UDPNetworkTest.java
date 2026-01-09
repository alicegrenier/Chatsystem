package chatsystem.network;

import org.junit.Test;
import java.io.IOException;
import java.net.InetAddress;
import java.util.ArrayList;

import static org.junit.Assert.*;

public class UDPNetworkTest {

    // Different ports for each test to avoid conflicts
    private static final int TEST_PORT_BROADCAST = 1856;
    private static final int TEST_PORT_UNICAST = 1857;
    private static final int TEST_PORT_DATA = 1858;

    /**
     * Test for broadcasting a message
     */
    @Test
    public void BroadcastTest() throws IOException, InterruptedException {
        System.out.println("\n--- Starting Broadcast Test ---");
        ArrayList<String> receivedMessages = new ArrayList<>();

        UDPServer server = new UDPServer(TEST_PORT_BROADCAST);

        server.addObserver(new UDPServer.Observer() {
            @Override
            public void handleUDPMessage(UDPMessage msg){
                System.out.println("Broadcast received: " + msg.getContent());
                if (!receivedMessages.contains(msg.getContent())) {
                    receivedMessages.add(msg.getContent());
                }

            }
        });
        server.start();

        // Sending messages
        UDPClient.broadcastAll("Hello World", TEST_PORT_BROADCAST);
        UDPClient.broadcastAll("Test Broadcast", TEST_PORT_BROADCAST);

        //Waiting for messages to arrive
        Thread.sleep(500);

        //Verify that we received 2 messages
        assertEquals("Should have received 2 messages", 2, receivedMessages.size());

        //Verify content of messages
        assertTrue("The list must contain 'Hello World'",  receivedMessages.contains("Hello World"));
        assertTrue("The list must contain 'Test Broadcast'",  receivedMessages.contains("Test Broadcast"));

        server.setRunning(false);

        if (receivedMessages.isEmpty()) {
            System.err.println("FAILURE: No broadcast messages received.");
        } else {
            System.out.println("SUCCESS: Received " + receivedMessages.size() + " broadcast messages.");
        }
    }

    /**
     * Test for sending an unicast message
     */
    @Test
    public void UnicastSendTest() throws IOException, InterruptedException {
        System.out.println("\n--- Starting Unicast Test ---");
        ArrayList<String> receivedMessages = new ArrayList<>();

        UDPServer server = new UDPServer(TEST_PORT_UNICAST);

        server.addObserver(new UDPServer.Observer() {
            @Override
            public void handleUDPMessage(UDPMessage msg){
                System.out.println("Unicast received: " + msg.getContent());
                receivedMessages.add(msg.getContent());
            }
        });
        server.start();

        // Sending message to loopback address
        String messageToSend = "Unicast Message" ;
        InetAddress localhost = InetAddress.getByName("127.0.0.1");
        UDPClient.send(localhost, messageToSend, TEST_PORT_UNICAST);

        Thread.sleep(500);

        if (receivedMessages.contains(messageToSend)) {
            System.out.println("SUCCESS: Unicast message received correctly.");
        } else {
            System.err.println("FAILURE: Unicast message lost.");
        }

        assertFalse("Server should have received a message", receivedMessages.isEmpty());
        assertEquals("Server should have received only one message", 1, receivedMessages.size());
        assertEquals("Content of message is incorrect", messageToSend, receivedMessages.get(0));

        server.setRunning(false);
    }

    /**
     * Testing if the object UDPMessage contains the right information (Integrity test)
     */
    @Test
    public void UDPMessageDataTest() throws IOException, InterruptedException {
        System.out.println("\n--- Starting Data Integrity Test ---");

        ArrayList<UDPMessage> receivedObjects = new ArrayList<>();

        UDPServer server = new UDPServer(TEST_PORT_DATA);
        server.addObserver(new UDPServer.Observer() {
            @Override
            public void handleUDPMessage(UDPMessage msg){
                System.out.println("Test Data: received object from " + msg.getSenderAddress());
                receivedObjects.add(msg);
            }
        });
        server.start();

        String contentToSend = "Data Integrity Check";
        InetAddress localhost = InetAddress.getByName("127.0.0.1");
        UDPClient.send(localhost, contentToSend, TEST_PORT_DATA);

        Thread.sleep(500);
        server.setRunning(false);

        assertFalse("List of received messages should not be empty", receivedObjects.isEmpty());

        UDPMessage receivedMsg = receivedObjects.get(0);
        assertEquals("Content of message has been modified", contentToSend, receivedMsg.getContent());
        assertNotNull("Sender address should not be null", receivedMsg.getSenderAddress());

        boolean isLocalhost = receivedMsg.getSenderAddress().contains("127.0.0.1") ||
                receivedMsg.getSenderAddress().contains("localhost");

        assertTrue("Sender address should be localhost" + receivedMsg.getSenderAddress(), isLocalhost);
    }
}