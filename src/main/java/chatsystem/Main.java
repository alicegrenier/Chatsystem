package chatsystem;

import chatsystem.controller.ClosingChatSystem;
import chatsystem.controller.UDPServerController;
import chatsystem.ui.Display;
import chatsystem.network.UDPClient;
import chatsystem.network.UDPServer;
import chatsystem.network.UDPMessage ;
import chatsystem.ui.Request;

import java.io.IOException;
import java.net.InetAddress;
import java.net.SocketException;

/**
 * Entry point of the ChatSystem application
 * This class starts both the broadcasting server and the client, allows
 * the user to repeatedly send their nickname over the local network,
 * and stops everything cleanly when the user enters "q".
 */
public class Main {

    public static final int PORT = 1652 ;

    public static void main(String[] args) {

        //System.out.println("[CHATSYSTEM] Welcome to your ChatSystem !");
        Display.initialize();

        try {

            // Start server
            UDPServer server = new UDPServer(PORT); //PORT
            server.start();


            /*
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

            */

            //Observer on the server
            /*server.addObserver(new UDPServer.Observer() {
                @Override
                public void handleUDPMessage(UDPMessage received) {
                    try {
                        UDPServerController.handleContactDiscoveryMessage(received);
                    } catch (ClosingChatSystem e){
                        server.setRunning(false);
                    } catch (Exception e) {
                        System.out.println("[CHATSYSTEM] " + e.getMessage());
                    }
                }
            }) ;*/

            String nickname = Request.askForANickname() ;
            try {
                UDPClient.send(InetAddress.getByName("255.255.255.255"),nickname, PORT);
                while (true) {
                    Thread.sleep(1000) ;
                    String action = Request.askForNextAction() ;
                    if  (action.equals("Q") | action.equals("q")) {
                        UDPClient.send(InetAddress.getByName("255.255.255.255"),action, PORT);
                        break ;
                    } else {
                        if (action.equals("c") | action.equals("C")) {
                            break ;
                        }
                    }
                }
            } catch (IOException | InterruptedException e) {
                System.out.println("[CHATSYSTEM] " + e.getMessage());
            }

        } catch (SocketException e) {

            System.out.println("[CHATSYSTEM] Could not start UDP server : " + e.getMessage());
            System.exit(1);

        }



        /*try {
            UDPClient.send(InetAddress.getByName("127.0.0.1"), "alice", PORT);
            UDPClient.send(InetAddress.getByName("127.0.0.1"), "bob", PORT);
            UDPClient.send(InetAddress.getByName("127.0.0.1"), "alice", PORT);
            UDPClient.send(InetAddress.getLocalHost(), "q", PORT) ;
        } catch (IOException e) {
            throw new RuntimeException() ;
        }

         */
    }
}