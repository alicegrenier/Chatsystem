package chatsystem.network;
import java.net.ServerSocket ;
import java.io.IOException ;
import java.net.Socket;
import java.util.ArrayList ;

public class TCPServer extends Thread {

    private ServerSocket serverSocket ;
    int port ;
    MessageListener listener ;
    boolean isRunning = true ;
    public static ArrayList<MessagingSession> openedSessions = new ArrayList<>() ;

    public TCPServer(int port, MessageListener messageListener) {
        this.port = port ;
        this.listener = messageListener ;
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

                //New session to handle the chat
                MessagingSession session = new MessagingSession(clientSocket, listener) ;
                session.start() ; //Starts the listening thread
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
            // CORRECTION : Fermer le socket force le .accept() à lancer une exception et sortir de la boucle
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
}
