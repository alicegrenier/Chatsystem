package chatsystem.network;


//Allows a session to notify the rest of the app that an event occurred without knowing the gui details
public interface MessageListener {

    //Called when a message is received from peer
    void onMessageReceived(String message);

    //Called when session is closed
    void onConnectionClosed() ;
}
