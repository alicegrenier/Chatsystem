package chatsystem.network;

import org.junit.Test;
import java.io.IOException;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Integration tests for the UDP network stack (Client & Server).
 * <p>
 * These tests verify the correct transmission of datagrams over the local network,
 * ensuring that:
 * <ul>
 * <li>Broadcast messages are correctly sent and received.</li>
 * <li>Unicast messages reach their specific destination.</li>
 * <li>Data integrity (content and sender IP) is preserved during transmission.</li>
 * </ul>
 */
public class UDPNetworkTest {

    // Distinct ports are used for each test to avoid conflicts
    // if tests run in parallel or if sockets aren't closed fast enough.
    private static final int TEST_PORT_BROADCAST = 1856;
    private static final int TEST_PORT_UNICAST = 1857;
    private static final int TEST_PORT_DATA = 1858;

    /**
     * Verifies the broadcast feature.
     * <p>
     * 1. Start a UDPServer listening on a specific port.
     * 2. Use UDPClient to broadcast messages to all network interfaces.
     * 3. Ensure the server receives all unique messages sent.
     *
     * @throws IOException          If a socket error occurs.
     * @throws InterruptedException If the thread sleep is interrupted.
     */
    @Test
    public void broadcastTest() throws IOException, InterruptedException {
        System.out.println("\n--- Starting broadcastTest ---");

        // Thread-safe list to store messages received in the server thread
        List<String> receivedMessages = Collections.synchronizedList(new ArrayList<>());

        UDPServer server = new UDPServer(TEST_PORT_BROADCAST);

        server.addObserver(new UDPServer.Observer() {
            @Override
            public void handleUDPMessage(UDPMessage msg){
                System.out.println("Broadcast received: " + msg.getContent());
                // Avoid duplicates caused by multiple network interfaces sending the same broadcast
                if (!receivedMessages.contains(msg.getContent())) {
                    receivedMessages.add(msg.getContent());
                }
            }
        });
        server.start();

        // Action: Send broadcast messages
        // Method broadcastAll sends to all detected interfaces
        UDPClient.broadcastAll("Hello World", TEST_PORT_BROADCAST);
        UDPClient.broadcastAll("Test Broadcast", TEST_PORT_BROADCAST);

        // Waiting for messages to be received
        Thread.sleep(500);

        // Verify that we received 2 messages
        assertEquals("Server should have received 2 messages", 2, receivedMessages.size());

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
     * Verifies the unicast feature.
     * <p>
     * 1. Start a UDPServer on localhost.
     * 2. Send a direct message to 127.0.0.1.
     * 3. Assert that the message is received correctly.
     *
     * @throws IOException          If a socket error occurs.
     * @throws InterruptedException If the thread sleep is interrupted.
     */
    @Test
    public void unicastSendTest() throws IOException, InterruptedException {
        System.out.println("\n--- Starting unicastSendTest ---");

        List<String> receivedMessages = Collections.synchronizedList(new ArrayList<>());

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
     * Verifies Data Integrity and Metadata.
     * <p>
     * Checks that the received {@link UDPMessage} object contains:
     * <ul>
     * <li>The exact content string.</li>
     * <li>The correct sender IP address.</li>
     * </ul>
     *
     * @throws IOException          If a socket error occurs.
     * @throws InterruptedException If the thread sleep is interrupted.
     */
    @Test
    public void UDPMessageDataTest() throws IOException, InterruptedException {
        System.out.println("\n--- Starting UDPMessageDataTest ---");

        List<UDPMessage> receivedObjects = Collections.synchronizedList(new ArrayList<>());

        UDPServer server = new UDPServer(TEST_PORT_DATA);
        server.addObserver(new UDPServer.Observer() {
            @Override
            public void handleUDPMessage(UDPMessage msg){
                System.out.println("Received object from " + msg.getSenderAddress());
                receivedObjects.add(msg);
            }
        });
        server.start();

        // Send data
        String contentToSend = "Data Integrity Check";
        InetAddress localhost = InetAddress.getByName("127.0.0.1");
        UDPClient.send(localhost, contentToSend, TEST_PORT_DATA);

        Thread.sleep(500);
        server.setRunning(false);

        assertFalse("List of received messages should not be empty", receivedObjects.isEmpty());

        UDPMessage receivedMsg = receivedObjects.get(0);
        assertEquals("Content of message has been modified during transmission", contentToSend, receivedMsg.getContent());
        assertNotNull("Sender address should not be null", receivedMsg.getSenderAddress());

        // Check for both possible localhost representations
        boolean isLocalhost = receivedMsg.getSenderAddress().contains("127.0.0.1") ||
                receivedMsg.getSenderAddress().contains("localhost");

        assertTrue("Sender address should be localhost" + receivedMsg.getSenderAddress(), isLocalhost);
    }
}