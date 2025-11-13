package org.example;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {

    public static void main(String[] args) {

        try {
            System.out.println("Welcome to your ChatSystem !");
            BroadcastingServer server = new BroadcastingServer();
            server.start();
            BroadcastingClient client = new BroadcastingClient();
            new Thread(server).start() ;
            String nickname = BroadcastingClient.retrieveNickname() ;
            while (!nickname.equals("end")) {
                BroadcastingClient.broadcastAll(nickname);
                Thread.sleep(1000);
                nickname = BroadcastingClient.retrieveNickname() ;
            }
            System.out.println("Closing ChatSystem");
            client.close() ;

        } catch (Exception e) {

            System.out.println("Could not simulate app");
        }
    }
}