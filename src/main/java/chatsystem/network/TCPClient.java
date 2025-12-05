package chatsystem.network;
import java.net.* ;
import java.io.* ;

public class TCPClient {

    private Socket clientSocket ;
    private PrintWriter out ;
    private BufferedReader in ;

    public void startMessagingSession(String ip, int port) throws IOException {
        clientSocket = new Socket(ip, port) ;

        //Initialiser les flux d'entrée/sortie
        out = new PrintWriter(clientSocket.getOutputStream(), true) ;
        in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream())) ;
    }

    public String sendMessage(String message) throws IOException {
        out.println(message); // Envoi du message au serveur

        // Comme votre serveur fait un "echo" (il répond),
        // le client doit lire cette réponse pour ne pas bloquer.
        String resp = in.readLine();
        return resp;
    }

    public void stopConnection() throws IOException {
        in.close() ;
        out.close() ;
        clientSocket.close() ;

    }

}
