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
        // Defines how the server reacts to new connections
        ServerListener serverListener = new ServerListener() {
            @Override
            public void onNewConnection(MessagingSession session) {
                // When a user connects, set up a new session
                setupSession(session);
            }
        };
    }

    /**
     * Connecting to another user (Client)
     */
    public void connectToPeer(String ip, int port) {
        try {
            MessagingSession session = clientFactory.connect(ip, port, null);
            setupSession(session);
        } catch (IOException e) {
            System.err.println("[Controller] Impossible to connect to " + ip + " : " + e.getMessage());
        }
    }

    /**
     * General method to configure a new session,
     * Whether it is from the Client or the Server
     */
    private void setupSession(MessagingSession session) {
        //Configure the listener to relay events to the ui
        session.setListener(new MessageListener() {
            @Override
            public void onMessageReceived(String message) {
                //Controller relays the information to the interface
                ui.onMessageReceived(session, message);
            }

            @Override
            public void onConnectionClosed() {
                activeSessions.remove(session);
                ui.onConnectionClosed(session);
            }
        });
        //Adding the session to the active sessions list
        activeSessions.add(session);

        //Notify the ui that a new session exists (to open a new window)
        ui.onNewConnectionCreated(session);

        //Starts new thread
        session.start();
    }

    /**
     * Closes everything properly
     */
    public void shutdown() {
        if (server != null) {
            server.stopServer();
        }
        // Copie pour éviter ConcurrentModificationException pendant la boucle
        List<MessagingSession> sessionsToClose = new ArrayList<>(activeSessions);
        for (MessagingSession session : sessionsToClose) {
            session.closeSession();
        }
        activeSessions.clear();
    }
}

