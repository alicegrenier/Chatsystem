package chatsystem;

import chatsystem.contacts.ContactList;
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

import static chatsystem.ui.ViewManager.launchViewConnection;


public class Main {

    public static final int PORT = 1652 ;

    public static void main(String[] args) {
        try {
            launchViewConnection() ;

        } catch (Exception e) {
            System.out.println("[MAIN] " + e.getMessage()) ;
        }
    }
}