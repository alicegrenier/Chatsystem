package chatsystem.controller;

import chatsystem.network.MessagingSession ;

public interface ChatInterface {

    //Called when a new connection is initiated
    void onNewConnectionCreated(MessagingSession session) ;

    //Called when a message is received from any user
    void onMessageReceived(MessagingSession session, String message);

    //Called when a connection is closed
    void onConnectionClosed(MessagingSession session) ;
}
