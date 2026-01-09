package chatsystem.ui;
import chatsystem.contacts.ContactList;
import chatsystem.controller.ControllerMenu;
import chatsystem.controller.ControllerView;
import chatsystem.controller.UDPServerController;
import chatsystem.network.UDPServer;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ViewManager {

    public static ViewConnection viewConnection ;

    public static ViewMenu viewMenu ;

    public static UDPServer mainServer ;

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

            mainServer = new UDPServer(1652) ;
            UDPServerController mainController = new UDPServerController(nickname, contactList) ;
            mainServer.addObserver(mainController);
            mainServer.start() ;
            System.out.println("[VIEW MANAGER] Main UDP Server started");

            // Create view
            viewMenu = new ViewMenu(nickname) ;
            // Create controller to link both
            new ControllerMenu(viewMenu, contactList, nickname);

        } catch (Exception e) {
            System.out.println("[VIEW MANAGER] " + e.getMessage());
        }

    }
}
