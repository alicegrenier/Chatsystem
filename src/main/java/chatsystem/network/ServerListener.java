package chatsystem.network;

public interface ServerListener {
    //The server will call this method when a client connects
    void onNewConnection(MessagingSession session) ;
}
