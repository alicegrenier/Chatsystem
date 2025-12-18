package chatsystem.network;
import org.junit.Test ;
import static org.junit.Assert.*;
import java.io.IOException ;

public class TCPTests {

    public final int TCP_PORT = 7483 ;

    @Test
    public void openSessionTest() throws IOException, InterruptedException {

        final String[] receivedMessage = new String[1] ;

        MessageListener serverListener = new MessageListener() {
            @Override
            public void onMessageReceived(String message) {
                receivedMessage[0] = message ;
                System.out.println("Serveur a reçu : " + message) ;
            }

            @Override
            public void onConnectionClosed() {
                System.out.println("Connexion fermée côté serveur");
            }
        } ;

        TCPServer server = new TCPServer(TCP_PORT, serverListener) ;
        server.start() ;

        TCPClient client = new TCPClient() ;

        MessagingSession clientSession = client.connect("127.0.0.1", TCP_PORT, serverListener) ;

        String testMessage = "Hello Server!" ;
        clientSession.sendMessage(testMessage) ;

        Thread.sleep(2000) ;

        assertNotNull("La session client ne devrait pas être nulle", clientSession) ;
        assertEquals("Le serveur aurait dû recevoir le message envoyé par le client", testMessage, receivedMessage[0]) ;

        clientSession.closeSession();
        server.stopServer();

    }

}
