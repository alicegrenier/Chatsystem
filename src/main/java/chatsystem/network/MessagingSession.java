package chatsystem.network;
import java.io.BufferedReader;
import java.io.IOException;
import java.net.Socket ;
import java.io.PrintWriter ;
import java.io.InputStreamReader ;

/**
 * Manages an active messaging session between two users on a dedicated thread.
 * <p>
 * This class handles the low-level TCP socket communication, including reading incoming
 * messages and sending outgoing messages. It uses a {@link MessageListener} to decouple
 * network events from the UI logic.
 */
public class MessagingSession extends Thread{

    /** The active TCP socket for this connection. */
    private Socket socket ;

    /** Listener to notify when messages arrive or the connection closes. */
    private MessageListener listener ;

    /** Output stream to send data to the peer. */
    private PrintWriter out ;

    /** Input stream to read data from the peer. */
    private BufferedReader in;

    /** Flag to control the execution loop of the thread. */
    private volatile boolean isRunning = true ;

    /**
     * Initializes a new messaging session with an existing socket connection.
     * Sets up the input and output streams immediately.
     *
     * @param socket   The connected TCP socket.
     * @param listener The listener to handle events (can be null initially).
     * @throws IOException If the input/output streams cannot be created.
     */
    public MessagingSession(Socket socket, MessageListener listener) throws IOException {
        this.socket = socket ;
        this.listener = listener ;
        // Initialize streams with auto-flush enabled for the writer for messages to be sent immediately
        this.out = new PrintWriter(socket.getOutputStream(), true);
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    }

    /**
     * Updates the event listener for this session.
     * This defines the actions to take upon message receipt or disconnection.
     *
     * @param listener The new MessageListener implementation.
     */
    public void setListener(MessageListener listener) {
        this.listener = listener;
    }

    /**
     * The main execution loop of the session thread.
     * Continuously listens for incoming messages until the connection is closed.
     */
    @Override
    public void run() {
        try {
            String message ;

            // Blocking read: waits here until a line of text is received or stream ends.
            while(isRunning && (message = in.readLine()) != null) {
                if (listener != null) {
                    // Delegate handling of the message to the listener (e.g., UI update).
                    listener.onMessageReceived(message);
                }
            }
        } catch (IOException e) {
            // Only log errors if the session was not intentionally closed.
            if(isRunning) {
                System.out.println("Error during session : " + e.getMessage());
            }
        } finally {
            // Ensure resources are always released when the loop exits.
            closeSession() ;
        }
    }

    /**
     * Retrieves the socket used by this session.
     *
     * @return The TCP Socket object.
     */
    public Socket getSocket() {
        return this.socket;
    }

    /**
     * Sends a text message to the remote peer.
     *
     * @param message The string message to send.
     */
    public void sendMessage(String message) {
            out.println(message) ;
    }

    /**
     * Terminates the session, closes the socket and streams, and notifies the listener.
     */
    public void closeSession() {
        isRunning = false ;
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }

            // Close streams explicitly to ensure buffers are flushed/released
            if(out != null) out.close();
            if(in != null) in.close();

            // Notify the application that the connection is closed
            if (listener != null) {
                listener.onConnectionClosed();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
