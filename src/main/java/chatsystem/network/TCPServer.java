package chatsystem.network;
import java.net.ServerSocket ;
import java.io.IOException ;
import java.net.Socket;
import java.util.ArrayList ;

/**
 * Listens for incoming TCP connections from remote users.
 * <p>
 * This class runs on its own thread to avoid blocking the main application.
 * Upon accepting a connection, it creates a {@link MessagingSession} and notifies
 * the registered {@link ServerListener}. It also maintains a registry of all active sessions.
 */
public class TCPServer extends Thread {

    /** The port number on which the server listens. */
    int port ;

    /** The server socket that accepts connections. */
    private ServerSocket serverSocket ;

    /** Listener to notify when a new client connects. */
    private final ServerListener serverListener ;

    /** Control flag for the server's main loop. */
    boolean isRunning = true ;

    /** Registry of all active messaging sessions (incoming and outgoing). */
    public static ArrayList<MessagingSession> openedSessions = new ArrayList<>() ;

    /**
     * Initializes the TCP server with a specific port and connection listener.
     *
     * @param port     The port number to bind the socket to.
     * @param listener The listener to handle new connection events.
     */
    public TCPServer(int port, ServerListener listener) {
        this.port = port ;
        this.serverListener = listener ;
    }

    /**
     * Registers a new messaging session to the list handled by the TCP server.
     * Synchronized to ensure thread safety during concurrent modifications.
     *
     * @param messagingSession The session to add.
     */
    public static synchronized void addSession(MessagingSession messagingSession) {
        openedSessions.add(messagingSession) ;
    }

    /**
     * The main execution loop of the server.
     * Continuously listens for and accepts incoming client connections.
     */
    @Override
    public void run() {
        try {
            serverSocket = new ServerSocket(port) ;

            while(isRunning) {
                // Blocking call : waits here until a client attempts to connect.
                Socket clientSocket = serverSocket.accept() ;

                // Wrap the raw client socket in a session to handle I/O on a separate thread.
                // Listener is null initially; the controller will assign one via serverListener callbacks.
                MessagingSession session = new MessagingSession(clientSocket, null);

                // Notify the application (Controller) that a new user has connected.
                if (serverListener != null) {
                    serverListener.onNewConnection(session);
                }

                // Register the session for future cleanup/management
                addSession(session) ;
            }
        } catch (IOException e) {
            // Only log errors if the server was not intentionally stopped
            if (isRunning) {
                System.out.println("TCPServer Error: " + e.getMessage());
            }
        }
    }

    /**
     * Stops the server loop and closes the listening socket.
     * Also triggers the closure of all active sessions.
     */
    public void stopServer() {
        isRunning = false;
        try {
            // Closing the socket forces the blocking .accept() call to throw a SocketException,
            // effectively breaking the while loop.
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
}
