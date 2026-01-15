package chatsystem.network;

/**
 * Interface for listening to events occurring within a messaging session.
 * <p>
 * This interface decouples the networking logic from the application GUI.
 * It allows the session to notify the upper layers when messages arrive or
 * when the connection closes, without the session needing to know about the UI implementation.
 */
public interface MessageListener {

    /**
     * Called when a message is successfully received from the remote peer in the session.
     *
     * @param message The content of the received message string.
     */
    void onMessageReceived(String message);

    /**
     * Called when the messaging session is terminated or the connection is unexpectedly lost.
     * <p>
     * Implementation should handle cleanup or UI updates (e.g., notifying the user the chat has ended).
     */
    void onConnectionClosed() ;
}
