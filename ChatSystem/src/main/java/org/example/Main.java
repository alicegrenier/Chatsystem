package org.example;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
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

            // Start client
            client = new BroadcastingClient();

            // Prompt the user to enter their nickname
            String nickname = BroadcastingClient.retrieveNickname() ;

            // Allow client to add as many users as desired, and change its nickname
            // Stop when message "end" is received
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