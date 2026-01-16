package chatsystem.network;

import org.junit.After ;
import org.junit.Before ;
import org.junit.Test ;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.*;

/**
 * Integration tests for the TCP network stack.
 * <p>
 * These tests simulate a real network environment using localhost.
 * They verify the interaction between {@link TCPClient}, {@link TCPServer},
 * and {@link MessagingSession}.
 * <p>
 * Key aspects tested:
 * <ul>
 * <li>Basic Connection & Message Delivery</li>
 * <li>Concurrency (Multiple clients)</li>
 * <li>Session Isolation (Closing one doesn't affect others)</li>
 * <li>Bidirectional Communication (Full-Duplex)</li>
 * <li>Disconnection handling</li>
 * </ul>
 */
public class TCPTest {

    /** Port used by the TCP server to listen for connections. */
    public static final int TCP_PORT = 7483 ;

    private TCPServer server;

    /** List of active sessions to ensure proper cleanup after tests. */
    private ArrayList<MessagingSession> messagingSessions = new ArrayList<>();

    private String lastReceivedMessage = "" ;

    /** Thread-safe list to collect messages received asynchronously. */
    private List<String> receivedMessages = Collections.synchronizedList(new ArrayList<>());

    /**
     * Prepares the test environment.
     * Clears previous data (messaging sessions and received messages).
     */
    @Before
    public void setUp() {
        lastReceivedMessage = "";
        receivedMessages.clear();
        TCPServer.openedSessions.clear() ;
        messagingSessions.clear();
    }

    /**
     * Cleans up the test environment.
     * Closes all active sessions and stops the server to release the port.
     */
    @After
    public void tearDown() {
        // Closing all opened sessions
        for (MessagingSession session : messagingSessions){
            session.closeSession();
        }
        // Closing TCP server
        if (server != null) {
            server.stopServer() ;
        }
    }

    /**
     * Verifies that a single client can successfully connect to the server
     * and send a text message via a newly-established session.
     *
     * @throws IOException          If connection fails.
     * @throws InterruptedException If thread sleep is interrupted.
     */
    @Test
    public void openOneSessionTest() throws IOException, InterruptedException {
        System.out.println("\n--- Starting openOneSessionTest ---");

        ServerListener serverListener = new ServerListener() {
            @Override
            public void onNewConnection(MessagingSession session) {
                session.setListener(new MessageListener() {
                    @Override
                    public void onMessageReceived(String message) {
                        System.out.println("Session received: " + message);
                        lastReceivedMessage = message;
                    }

                    @Override
                    public void onConnectionClosed() {
                        System.out.println("Session closed");
                    }
                });
                session.start();
            }

        } ;

        server = new TCPServer(TCP_PORT, serverListener) ;
        server.start() ;

        // Allow server time to bind port
        Thread.sleep(100);

        TCPClient client = new TCPClient() ;
        MessagingSession clientSession = client.connect("127.0.0.1", TCP_PORT, null) ;
        messagingSessions.add(clientSession) ;

        String testMessage = "Hello!" ;
        clientSession.sendMessage(testMessage) ;

        // Allow time for transmission
        Thread.sleep(1000) ;

        assertEquals("Server should have received the message sent by client", testMessage, lastReceivedMessage);
    }

    /**
     * Verifies that the server can handle multiple concurrent client connections.
     * Each client sends a unique message which must be received by the server.
     *
     * @throws IOException          If connection fails.
     * @throws InterruptedException If thread sleep is interrupted.
     */
    @Test
    public void multipleClientSessionsTest() throws IOException, InterruptedException {
        System.out.println("\n--- Starting multipleClientSessionsTest ---");
        int nbClients = 3 ;

        ServerListener serverListener = new ServerListener() {
            @Override
            public void onNewConnection(MessagingSession session) {
               session.setListener(new MessageListener() {
                   @Override
                    public void onMessageReceived(String message) {
                       receivedMessages.add(message);
                   }
                   @Override
                   public void onConnectionClosed() {
                       System.out.println("Session closed");
                   }
               });
               session.start();
            }
        };

        server = new TCPServer(TCP_PORT, serverListener) ;
        server.start() ;
        Thread.sleep(1000) ;

        for (int i = 0; i < nbClients; i++) {
            TCPClient client = new TCPClient() ;
            MessagingSession s = client.connect("127.0.0.1", TCP_PORT, null) ;
            messagingSessions.add(s) ;
            Thread.sleep(1000) ;

            s.sendMessage("Client-" + i);
        }

        Thread.sleep(1000) ;

        assertEquals("Server should have 3 sessions opened", nbClients, messagingSessions.size());
        assertEquals("Server should have received 3 distinct messages", 3, receivedMessages.size()) ;
        assertTrue(receivedMessages.contains("Client-0"));
        assertTrue(receivedMessages.contains("Client-1"));
        assertTrue(receivedMessages.contains("Client-2"));
    }

    /**
     * Verifies that the server correctly detects when a client disconnects intentionally.
     * The {@link MessageListener#onConnectionClosed()} method must be called automatically.
     *
     * @throws Exception If an error occurs.
     */
    @Test
    public void exitTest() throws Exception {
        System.out.println("\n--- Starting exitTest ---");

        // Variable to check if exit has been detected
        final boolean[] connectionClosedDetected = {false};

        ServerListener serverListener = new ServerListener() {
            @Override
            public void onNewConnection(MessagingSession session) {
                session.setListener(new MessageListener() {
                    @Override
                    public void onMessageReceived(String message) {}

                    @Override
                    public void onConnectionClosed() {
                        connectionClosedDetected[0] = true;
                        System.out.println("Server detected the client exiting chatsystem.");
                    }
                });
                session.start();
            }
        };

        server = new TCPServer(TCP_PORT, serverListener);
        server.start();
        Thread.sleep(100);

        TCPClient client = new TCPClient();
        MessagingSession session = client.connect("127.0.0.1", TCP_PORT, null);
        messagingSessions.add(session);

        // Client closes the session
        session.closeSession();
        Thread.sleep(500);

        assertTrue("Server should have detected that the connection was closed", connectionClosedDetected[0]);
    }

    /**
     * Verifies session isolation.
     * Closing one active session must not affect other active sessions on the same server.
     *
     * @throws IOException          If connection fails.
     * @throws InterruptedException If thread sleep is interrupted.
     */
    @Test
    public void closeOneSessionKeepOtherOpenTest() throws IOException, InterruptedException {
        System.out.println("\n--- Starting closeOneSessionKeepOtherOpenTest ---");

        // Counts the number of connections closed
        final int[] closedConnectionsCount = {0};
        final List<String> serverReceivedMessages = Collections.synchronizedList(new ArrayList<>());

        ServerListener serverListener = new ServerListener() {
            @Override
            public void onNewConnection(MessagingSession session) {
                session.setListener(new MessageListener() {
                    @Override
                    public void onMessageReceived(String message) {
                        serverReceivedMessages.add(message);
                    }

                    @Override
                    public void onConnectionClosed() {
                        // Adding one to counter
                        synchronized(closedConnectionsCount) {
                            closedConnectionsCount[0]++;
                        }
                        System.out.println("Server detected a session closure.");
                    }
                });
                session.start();
            }
        };

        server = new TCPServer(TCP_PORT, serverListener);
        server.start();
        Thread.sleep(100);

        // Opening session A
        TCPClient clientA = new TCPClient();
        MessagingSession sessionA = clientA.connect("127.0.0.1", TCP_PORT, null);
        messagingSessions.add(sessionA);

        // Opening session B
        TCPClient clientB = new TCPClient();
        MessagingSession sessionB = clientB.connect("127.0.0.1", TCP_PORT, null);
        messagingSessions.add(sessionB);

        Thread.sleep(500);

        // Closing only session A
        sessionA.closeSession();
        Thread.sleep(1000);
        assertEquals("Server should have detected exactly 1 closed connection", 1, closedConnectionsCount[0]);

        //Testing that session B is still opened (send a message)
        String msgB = "Message from B";
        sessionB.sendMessage(msgB);
        Thread.sleep(1000);

        assertTrue("Server should have received message from the remaining open session", serverReceivedMessages.contains(msgB));
        assertEquals("Server should still see only 1 closed connection", 1, closedConnectionsCount[0]);
    }

    /**
     * Verifies bidirectional communication (Ping-Pong).
     * <ol>
     * <li>Client sends "Ping".</li>
     * <li>Server receives "Ping" and auto-replies "Pong".</li>
     * <li>Client receives "Pong".</li>
     * </ol>
     *
     * @throws IOException          If connection fails.
     * @throws InterruptedException If thread sleep is interrupted.
     */
    @Test
    public void bidirectionalMessageTest() throws IOException, InterruptedException {
        System.out.println("\n--- Starting bidirectionalMessageTest ---");

        // Store answer received by client
        final String[] clientReceivedMessage = {""};

        // Server setup: Auto-reply "Pong" when receiving "Ping"
        ServerListener serverListener = new ServerListener() {
            @Override
            public void onNewConnection(MessagingSession session) {
                session.setListener(new MessageListener() {
                    @Override
                    public void onMessageReceived(String message) {
                        System.out.println("Server received: " + message);
                        if (message.equals("Ping")) {
                            session.sendMessage("Pong");
                        }
                    }
                    @Override
                    public void onConnectionClosed() {}
                });
                session.start();
            }
        };

        server = new TCPServer(TCP_PORT, serverListener);
        server.start();
        Thread.sleep(100);

        TCPClient client = new TCPClient();

        // Listener for client to receive messages
        MessageListener clientListener = new MessageListener() {
            @Override
            public void onMessageReceived(String message) {
                System.out.println("Client received: " + message);
                clientReceivedMessage[0] = message;
            }

            @Override
            public void onConnectionClosed() {
                System.out.println("Client connection closed");
            }
        };

        MessagingSession clientSession = client.connect("127.0.0.1", TCP_PORT, clientListener);
        messagingSessions.add(clientSession);

        if (!clientSession.isAlive()) {
            clientSession.start();
        }

        clientSession.sendMessage("Ping");

        Thread.sleep(1000);

        assertEquals("Client should have received 'Pong' from server", "Pong", clientReceivedMessage[0]);
    }
}
