package chatsystem.network;

import org.junit.After ;
import org.junit.Before ;
import org.junit.Test ;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class TCPTests {

    public static final int TCP_PORT = 7483 ;
    private TCPServer server;
    private ArrayList<MessagingSession> clientSessions = new ArrayList<>();

    private String lastReceivedMessage = "" ;
    private List<String> receivedMessagesList = Collections.synchronizedList(new ArrayList<>());


    @Before
    public void setUp() {
        lastReceivedMessage = "";
        receivedMessagesList.clear();
        TCPServer.openedSessions.clear() ;
        clientSessions.clear();
    }

    @After
    public void tearDown() throws IOException{
        for (MessagingSession session : clientSessions){
            session.closeSession();
        }
        if (server != null) {
            server.stopServer() ;
        }
    }





    //Test 1 : Un client crée une session et envoie un message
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
        clientSessions.add(clientSession) ;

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
                       receivedMessagesList.add(message);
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
            clientSessions.add(s) ;
            Thread.sleep(1000) ;

            s.sendMessage("Client-" + i);
        }

        Thread.sleep(1000) ;

        assertEquals("Server should have received 3 distinct messages", 3, receivedMessagesList.size()) ;
        assertTrue(receivedMessagesList.contains("Client-0"));
        assertTrue(receivedMessagesList.contains("Client-1"));
        assertTrue(receivedMessagesList.contains("Client-2"));
    }

}
