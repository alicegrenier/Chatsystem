package chatsystem.network;

import java.io.IOException ;
import java.net.Socket;

/**
 * Handles the initiation of outgoing TCP connections to other users.
 * <p>
 * This class is responsible for establishing the connection and
 * creating and starting a {@link MessagingSession} to handle the communication.
 * </p>
 */
public class TCPClient {

    /**
     * Attempts to establish a TCP connection with a remote user.
     * <p>
     * If successful, this method initializes a {@link MessagingSession}, registers it
     * with the local {@link TCPServer} for management, and starts the session thread.
     * </p>
     * @param ipAddress The IP address of the remote user.
     * @param port      The port number the remote user is listening on (must match the port on which the TCPServer is listening).
     * @param listener  The listener to handle events (message received, connection closed) for this session.
     * @return The active {@link MessagingSession} created from the connection.
     * @throws IOException If the connection fails (e.g., host unreachable, connection refused).
     */
    public MessagingSession connect(String ipAddress, int port, MessageListener listener) throws IOException {

        // Establish the socket connection (triggers the TCP 3-way handshake).
        Socket socket = new Socket(ipAddress, port);

        // Create a new MessagingSession from the raw socket (a new thread to handle receiving and sending messages).
        MessagingSession session = new MessagingSession(socket , listener) ;

        // Register the session with the TCP server
        // This ensures the session can be tracked and properly closed during application shutdown.
        TCPServer.addSession(session) ;

        // Start the session thread to begin listening for incoming messages immediately.
        session.start() ;

        return session ;
    }

}
