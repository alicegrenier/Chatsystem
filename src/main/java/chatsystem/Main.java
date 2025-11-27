package chatsystem;

import chatsystem.network.UDPClient;
import chatsystem.network.UDPServer;
import chatsystem.network.UDPMessage ;

import java.io.IOException;
import java.net.InetAddress;
import java.net.SocketException;

/**
 * Entry point of the ChatSystem application
 *
 * This class starts both the broadcasting server and the client, allows
 * the user to repeatedly send their nickname over the local network,
 * and stops everything cleanly when the user enters "q".
 */
public class Main {

    public static final int PORT = 1652 ;

    public static void main(String[] args) {

        System.out.println("[CHATSYSTEM] Welcome to your ChatSystem !");

        try {

            // Start server
            UDPServer server = new UDPServer(PORT); //PORT
            server.start();

            //Observer on the server
            server.addObserver(new UDPServer.Observer() {
                @Override
                public void handleUDPMessage(UDPMessage received) {
                    if (received.content.equals("q") | received.content.equals("Q")) {
                        System.out.println("[CHATSYSTEM] Closing ChatSystem");
                        server.setRunning(false);
                    } else {
                        System.out.println("[CHATSYSTEM] " + received);
                    }
                }
            });


        } catch (SocketException e) {

            System.out.println("[CHATSYSTEM] Could not start UDP server : " + e.getMessage());
            System.exit(1);

        }

        try {
            UDPClient.broadcastAll("HELLO", PORT); ;
            UDPClient.broadcastAll("HELLO1", PORT); ;
            UDPClient.send(InetAddress.getLocalHost(), "q", PORT) ;
        } catch (IOException e) {
            throw new RuntimeException() ;
        }
    }
}