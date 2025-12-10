package chatsystem.network;

import java.io.IOException ;
import java.net.Socket;

/**
 * TCPClient class is responsible for initiating out connexions with other users.
 * It creates a session if the connexion has succeded and gives the lead to the session.
 */

public class TCPClient {

    /**
     * Tries to establish a TCP connexion with a distant user.
     *
     * @param ipAddress Distant user IP address
     * @param port      The port on which the distant user is listening
     *                  (must match the port on which the TCPServer is listening)
     * @param listener  The interface that will be notified when receiving messages on this connexion
     * @return The active MessagingSession created from the TCP connexion
     * @throws IOException If connexion fails (unfound host, connexion refused...)
     */
    public MessagingSession connect(String ipAddress, int port, MessageListener listener) throws IOException {
        System.out.println("Trying to connect to " + ipAddress + ":" + port + "...");

        // Socket creation, provokes a 3-way TCP handshake
        Socket socket = new Socket(ipAddress, port);
        System.out.println("Connexion succeded !");

        //Create a new MessagingSession from the socket (a new thread to handling receiving and sending messages)
        MessagingSession session = new MessagingSession(socket , listener) ;

        //Adding the new session to the list handled by the sever
        //To be able to find the session again and close it properly later
        TCPServer.addSession(session) ;

        //Starts the session's thread
        //The application listens continuously the messages coming from this peer
        session.start() ;

        return session ;
    }

}
