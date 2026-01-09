package chatsystem.network;
import java.net.ServerSocket ;
import java.io.IOException ;
import java.net.Socket;
import java.util.ArrayList ;

/**
 * TCPServer class is responsible for listening for new connexions from distant users.
 * It creates a session from the connexion and gives the lead to the session.
 */
public class TCPServer extends Thread {

    int port ;
    private ServerSocket serverSocket ;
    private ServerListener serverListener ;
    boolean isRunning = true ;
    public static ArrayList<MessagingSession> openedSessions = new ArrayList<>() ;

    public TCPServer(int port, ServerListener listener) {
        this.port = port ;
        this.serverListener = listener ;
    }

    public static synchronized void addSession(MessagingSession messagingSession) {
        openedSessions.add(messagingSession) ;
    }

    @Override
    public void run() {
        try {

            serverSocket = new ServerSocket(port) ;
            System.out.println("Server listening on port " + port);

            while(isRunning) {
                //Blocking call until a new connexion is received
                Socket clientSocket = serverSocket.accept() ;
                System.out.println("New connexion accepted from " + clientSocket.getInetAddress());

                //New session to handle the chat without a listener for now (the controller adds the listener)
                MessagingSession session = new MessagingSession(clientSocket, null);

                //What to do when a new session is created
                if (serverListener != null) {
                    serverListener.onNewConnection(session);
                }

                //Add session to the list of handled sessions to close it properly later
                addSession(session) ;
            }
        } catch (IOException e) {
            if (isRunning) {
                System.out.println("TCPServer Error: " + e.getMessage());
            }
        }
    }

    public void stopServer() {
        isRunning = false;
        try {
            //Fermer le socket force le .accept() à lancer une exception et sortir de la boucle
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
}
