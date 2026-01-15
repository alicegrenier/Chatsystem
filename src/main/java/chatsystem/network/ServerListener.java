package chatsystem.network;

/**
 * Interface for handling incoming connection events on a TCP server.
 * <p>
 * This interface allows the TCP server component to pass newly established
 * connection sessions to a higher-level controller or manager for handling.
 */
public interface ServerListener {

    /**
     * Called when a remote client successfully connects to the server.
     *
     * @param session The initialized messaging session for the new connection.
     */
    void onNewConnection(MessagingSession session) ;
}
