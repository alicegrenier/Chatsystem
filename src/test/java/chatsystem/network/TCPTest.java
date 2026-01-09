package chatsystem.network;

import org.junit.After ;
import org.junit.Before ;
import org.junit.Test ;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class TCPTest {

    //Port on which the server is listening for incoming connexions
    public static final int TCP_PORT = 7483 ;
    private TCPServer server;
    private ArrayList<MessagingSession> messagingSessions = new ArrayList<>();

    private String lastReceivedMessage = "" ;
    private List<String> receivedMessages = Collections.synchronizedList(new ArrayList<>());

    @Before
    public void setUp() {
        lastReceivedMessage = "";
        receivedMessages.clear();
        TCPServer.openedSessions.clear() ;
        messagingSessions.clear();
    }

    @After
    public void tearDown() throws IOException{
        //Closing all opened sessions
        for (MessagingSession session : messagingSessions){
            session.closeSession();
        }
        //Closing TCP server
        if (server != null) {
            server.stopServer() ;
        }
    }

    /**
     * First test : One client opens a session and sends a message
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
        Thread.sleep(100);

        TCPClient client = new TCPClient() ;
        MessagingSession clientSession = client.connect("127.0.0.1", TCP_PORT, null) ;
        messagingSessions.add(clientSession) ;

        String testMessage = "Hello!" ;
        clientSession.sendMessage(testMessage) ;
        Thread.sleep(1000) ;

        assertEquals(testMessage, lastReceivedMessage) ;
    }

    /**
     * Second test: multiple clients open sessions and send messages
     */
    @Test
    public void MultipleClientSessionsTest() throws IOException, InterruptedException {
        System.out.println("\n--- Starting MultipleClientSessionsTest ---");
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
               }) ;
                session.start();
            }
        } ;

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

        assertEquals("Server should have received 3 distinct messages", 3, receivedMessages.size()) ;
        assertTrue(receivedMessages.contains("Client-0"));
        assertTrue(receivedMessages.contains("Client-1"));
        assertTrue(receivedMessages.contains("Client-2"));
    }
    /**
     * Third test: a client exits chatsystem and triggers a notification of the server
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
     * Fourth test: Open two sessions, close one, verify the other remains active
     */
    @Test
    public void closeOneSessionKeepOtherOpenTest() throws IOException, InterruptedException {
        System.out.println("\n--- Starting closeOneSessionKeepOtherOpenTest ---");

        //Counts the number of connections closed (to check)
        final int[] closedConnectionsCount = {0};

        // Liste locale pour ce test spécifique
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

        //Opening session A
        TCPClient clientA = new TCPClient();
        MessagingSession sessionA = clientA.connect("127.0.0.1", TCP_PORT, null);
        messagingSessions.add(sessionA);

        //Opening session B
        TCPClient clientB = new TCPClient();
        MessagingSession sessionB = clientB.connect("127.0.0.1", TCP_PORT, null);
        messagingSessions.add(sessionB);

        Thread.sleep(500);

        //Closing only session A
        System.out.println("Closing Session A...");
        sessionA.closeSession();

        Thread.sleep(1000);

        assertEquals("Server should have detected exactly 1 closed connection", 1, closedConnectionsCount[0]);

        //Testing that session B is still opened (send a message)
        String msgB = "Message from B";
        sessionB.sendMessage(msgB);

        Thread.sleep(1000);

        assertTrue("Server should receive message from the remaining open session", serverReceivedMessages.contains(msgB));
        assertEquals("Server should still see only 1 closed connection", 1, closedConnectionsCount[0]);
    }

    /**
     * Fifth test: Bidirectional communication.
     * Client sends "Ping", Server receives and replies "Pong", Client receives "Pong".
     */
    @Test
    public void BidirectionalMessageTest() throws IOException, InterruptedException {
        System.out.println("\n--- Starting BidirectionalMessageTest ---");

        // Stocker la réponse reçue par le client
        final String[] clientReceivedMessage = {""};

        // 1. Configurer le serveur pour répondre "Pong" quand il reçoit "Ping"
        ServerListener serverListener = new ServerListener() {
            @Override
            public void onNewConnection(MessagingSession session) {
                session.setListener(new MessageListener() {
                    @Override
                    public void onMessageReceived(String message) {
                        System.out.println("Server received: " + message);
                        if (message.equals("Ping")) {
                            session.sendMessage("Pong"); // Le serveur répond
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

        // 2. Configurer le Client avec un Listener pour écouter la réponse
        TCPClient client = new TCPClient();

        // Listener CÔTÉ CLIENT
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

        // Notez qu'on passe 'clientListener' ici au lieu de null
        MessagingSession clientSession = client.connect("127.0.0.1", TCP_PORT, clientListener);
        messagingSessions.add(clientSession);

        // IMPORTANT : Si votre MessagingSession côté client n'est pas démarrée automatiquement
        // dans connect(), il faut peut-être faire clientSession.start() ici.
        // Si TCPClient.connect lance déjà le thread, c'est bon.
        if (!clientSession.isAlive()) {
            clientSession.start();
        }

        // 3. Action : Le client envoie Ping
        clientSession.sendMessage("Ping");

        Thread.sleep(1000);

        // 4. Vérification : Le client a reçu Pong
        assertEquals("Client should have received 'Pong' from server", "Pong", clientReceivedMessage[0]);
    }

}
