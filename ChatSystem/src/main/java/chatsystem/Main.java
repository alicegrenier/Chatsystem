package chatsystem;

import chatsystem.network.BroadcastingClient;
import chatsystem.network.BroadcastingServer;

/**
 * Entry point of the ChatSystem application
 *
 * This class starts both the broadcasting server and the client, allows
 * the user to repeatedly send their nickname over the local network,
 * and stops everything cleanly when the user enters "end".
 */
public class Main {

    public static void main(String[] args) {

        BroadcastingServer server = null ;
        BroadcastingClient client = null ;
        Thread serverThread = null ;

        try {

            System.out.println("[CHATSYSTEM] Welcome to your ChatSystem !");

            // Start server
            server = new BroadcastingServer();
            server.start();

            serverThread = new Thread(server) ;
            serverThread.start() ;

            // Initialize client
            client = new BroadcastingClient();

            // Prompt the user to enter their nickname
            String nickname = BroadcastingClient.retrieveNickname() ;

            /**
             * Main loop :
             * - Broadcasts the nickname to all network broadcast addresses
             * - Sleep briefly to avoid spamming the network
             * - Ask the user for a new nickname
             *
             * Loop ends when the user inputs "end"
             */
            while (!nickname.equals("end")) {
                BroadcastingClient.broadcastAll(nickname);
                Thread.sleep(1000);
                nickname = BroadcastingClient.retrieveNickname() ;
            }

            System.out.println("[CHATSYSTEM] Closing ChatSystem");

            // Closing server
            if (server != null) {
                server.setRunning(false);
                serverThread.interrupt();
                serverThread.join(1000);
            }

            // Closing client
            if (client != null) {
                client.close() ;
            }

        } catch (Exception e) {

            System.out.println("[CHATSYSTEM] Exception raised in Main : " + e.getMessage());

        }
    }
}