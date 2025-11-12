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
            BroadcastingClient.broadcastAll() ;
            //BroadcastingClient.broadcastAll() ;

        } catch (Exception e) {

            System.out.println("Could not simulate app");
        }

    }
}