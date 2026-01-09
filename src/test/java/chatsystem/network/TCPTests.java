package chatsystem.network;

import org.junit.After ;
import org.junit.Before ;
import org.junit.Test ;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class TCPTests {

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

    //First test : One client opens a session and sends a message
    @Test
    public void openOneSessionTest() throws IOException, InterruptedException {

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

    @Test
    public void MultipleClientSessionsTest() throws IOException, InterruptedException {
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

    @Test
    public void testDeconnexionClient_NotifieServeur() throws Exception {
        // Variable pour traquer si la fermeture est détectée
        final boolean[] connexionFermeeDetectee = {false};

        ServerListener serverListener = new ServerListener() {
            @Override
            public void onNewConnection(MessagingSession session) {
                session.setListener(new MessageListener() {
                    @Override
                    public void onMessageReceived(String message) {}

                    @Override
                    public void onConnectionClosed() {
                        connexionFermeeDetectee[0] = true; // Victoire !
                        System.out.println("Le serveur a détecté le départ du client.");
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

        // ACTION : Le client décide de partir
        session.closeSession();

        // On attend un peu que le serveur réalise que le socket est coupé
        Thread.sleep(500);

        assertTrue("Le serveur aurait dû détecter la fermeture de la connexion", connexionFermeeDetectee[0]);
    }

}
