package chatsystem.controller;

import chatsystem.network.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TCPController {

    private TCPServer server ;
    private TCPClient clientFactory ;
    private ChatInterface ui ;

    private List<MessagingSession> activeSessions ;

    public TCPController(ChatInterface ui) {
        this.ui = ui;
        this.clientFactory = new TCPClient();
        this.activeSessions = Collections.synchronizedList(new ArrayList<>());
    }

    public void startServer(int port) {
        // On définit comment le serveur doit réagir aux nouvelles connexions
        ServerListener serverListener = new ServerListener() {
            @Override
            public void onNewConnection(MessagingSession session) {
                // Quand quelqu'un se connecte à nous, on configure la session
                setupSession(session);
            }
        };
    }
}
