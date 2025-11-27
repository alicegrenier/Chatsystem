package chatsystem;

import chatsystem.network.UDPClient;
import chatsystem.network.UDPServer;
import chatsystem.network.UDPMessage ;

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

        UDPServer UDPserver = null ;
        UDPClient client = null ;

        System.out.println("[CHATSYSTEM] Welcome to your ChatSystem !");

        try {

            // Start server
            UDPserver = new UDPServer(PORT); //PORT
            UDPserver.start();

            UDPserver.addObserver(new UDPServer.Observer() {
                @Override
                public void handleUDPMessage(UDPMessage received) {
                    System.out.println("[CHATSYSTEM] Received UDP Message : " + received.content);
                }
            });

            System.out.println("[CHATSYSTEM] Closing ChatSystem");


        } catch (Exception e) {

            System.out.println("[CHATSYSTEM] Exception raised in Main : " + e.getMessage());

        }
    }
}