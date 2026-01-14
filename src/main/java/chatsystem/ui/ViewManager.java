package chatsystem.ui;
import chatsystem.contacts.Contact;
import chatsystem.contacts.ContactList;
import chatsystem.controller.ControllerChat;
import chatsystem.controller.ControllerMenu;
import chatsystem.controller.ControllerView;
import chatsystem.controller.UDPServerController;
import chatsystem.network.MessagingSession;
import chatsystem.network.ServerListener;
import chatsystem.network.TCPServer;
import chatsystem.network.UDPServer;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.Map;

public class ViewManager {

    public static ViewConnection viewConnection ;

    public static ViewMenu viewMenu ;

    public static UDPServer mainServer ;

    public static TCPServer tcpServer ;

    public static Map<String, ViewChat> openViews = new HashMap<>() ;

    public static UDPServerController udpController ;

    public static void launchViewConnection() {
        viewConnection = new ViewConnection() ;
        ControllerView actionListener = new ControllerView(viewConnection) ;
        System.out.println("[VIEW MANAGER] initializing view connection");
        viewConnection.addConnectionListener(actionListener) ;
        System.out.println("[VIEW MANAGER] adding action listener");
    }

    public static void refreshViewConnection() {
        viewConnection.refreshWindow() ;
    }

    public static void closeViewConnection() {
        viewConnection.dispose() ;
    }

    public static void launchMainWindow(String nickname) {
        try {
            // Retrieve model (singleton)
            ContactList contactList = ContactList.getInstance() ;

            // Start UDP server
            mainServer = new UDPServer(1652) ;
            udpController = new UDPServerController(nickname, contactList) ;
            mainServer.addObserver(udpController);
            mainServer.start() ;
            System.out.println("[VIEW MANAGER] Main UDP Server started");

            // Start TCP server
            tcpServer = new TCPServer(1652, new ServerListener() {
                @Override
                public void onNewConnection(MessagingSession session) {
                    try {
                        // Id caller via IP
                        String senderIp = session.getSocket().getInetAddress().getHostAddress();

                        // Find associated contact in contact list
                        Contact sender = contactList.getContactByIp(senderIp) ;

                        // If user unknown, create temporary contact
                        if (sender == null) {
                            sender = new Contact("[VIEW MANAGER] Unknown (" + senderIp + ")", senderIp) ;
                        }

                        // Open chat window on UI thread
                        Contact finalSender = sender;
                        SwingUtilities.invokeLater(() -> {
                            // "Me" for the view
                            Contact me = new Contact(nickname, "") ;
                            ViewChat view ;

                            // If a view already exists for this user (read-only mode)
                            if (openViews.containsKey(finalSender.getIpAddress())) {
                                view = openViews.get(finalSender.getIpAddress()) ;
                                view.enableInput() ;
                                view.displayMessage("System", "User reconnected", null) ;

                                // If there is no view, create a new one
                            } else {
                                view = new ViewChat(finalSender, me) ;
                                // Save the view in the map
                                openViews.put(finalSender.getIpAddress(), view) ;
                            }

                            // Link it with controller (server mode)
                            new ControllerChat(session, finalSender, view) ;
                        });
                    } catch (Exception e) {
                        System.out.println("[VIEW MANAGER] Error on new connection " + e.getMessage());
                    }
                }
            }) ;

            tcpServer.start() ;
            System.out.println("[VIEW MANAGER] TCP server started on port 1652") ;

            // Launch Menu
            viewMenu = new ViewMenu(nickname) ;
            // Create controller to link both
            ControllerMenu controllerMenu = new ControllerMenu(viewMenu, contactList, nickname);

        } catch (Exception e) {
            System.out.println("[VIEW MANAGER] " + e.getMessage());
        }

    }
}
