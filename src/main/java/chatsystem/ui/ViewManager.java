package chatsystem.ui;
import chatsystem.contacts.Contact;
import chatsystem.contacts.ContactList;
import chatsystem.controller.ControllerChat;
import chatsystem.controller.ControllerMenu;
import chatsystem.controller.ControllerConnection;
import chatsystem.controller.UDPServerController;
import chatsystem.network.MessagingSession;
import chatsystem.network.ServerListener;
import chatsystem.network.TCPServer;
import chatsystem.network.UDPServer;

import javax.swing.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Manages the transitions between different user interface views and initializes network servers.
 * <p>
 * This class acts as the central coordinator, handling the switch from the login screen
 * to the main menu and managing the lifecycle of chat windows and network listeners.
 * </p>
 */

public class ViewManager {

    /** The initial login window instance. */
    public static ViewConnection viewConnection ;
    /** The main menu window instance displaying contact lists. */
    public static ViewMenu viewMenu ;
    /** The UDP server instance used for contact discovery. */
    public static UDPServer mainServer ;
    /** The TCP server instance used for incoming chat connections. */
    public static TCPServer tcpServer ;
    /** A registry of currently open chat windows mapped by IP address to prevent duplicates. */
    public static Map<String, ViewChat> openViews = new HashMap<>() ;
    /** The controller handling incoming UDP packets. */
    public static UDPServerController udpController ;

    /**
     * Initializes and displays the login connection window.
     */
    public static void launchViewConnection() {
        viewConnection = new ViewConnection() ;
        ControllerConnection actionListener = new ControllerConnection(viewConnection) ;
        viewConnection.addConnectionListener(actionListener) ;
    }

    /**
     * Resets the connection window state (e.g., when a nickname is invalid).
     */
    public static void refreshViewConnection() {
        viewConnection.refreshWindow() ;
    }

    /**
     * Closes and disposes of the connection window.
     */
    public static void closeViewConnection() {
        viewConnection.dispose() ;
    }

    /**
     * Launches the main application environment after a successful login.
     * <p>
     * This method initializes the ContactList, starts the UDP and TCP servers,
     * and displays the main menu.
     * </p>
     *
     * @param nickname The unique nickname validated for the current session.
     */
    public static void launchMainWindow(String nickname) {
        try {
            // Retrieve the singleton instance of the contact list model
            ContactList contactList = ContactList.getInstance() ;

            // UDP server initialization
            // Start the UDP server on port 1652 to handle broadcasts and discovery
            mainServer = new UDPServer(1652) ;
            udpController = new UDPServerController(nickname, contactList) ;
            mainServer.addObserver(udpController);
            mainServer.start() ;

            // TCP server initialization
            // Start the TCP server to listen for incoming chat session requests
            tcpServer = new TCPServer(1652, new ServerListener() {
                @Override
                public void onNewConnection(MessagingSession session) {
                    try {
                        // Identify the remote caller using their IP address
                        String senderIp = session.getSocket().getInetAddress().getHostAddress();

                        // Attempt to find the associated contact in the known list
                        Contact sender = contactList.getContactByIp(senderIp) ;

                        // Fallback: create a temporary contact if the user is unknown
                        if (sender == null) {
                            sender = new Contact("[VIEW MANAGER] Unknown (" + senderIp + ")", senderIp) ;
                        }

                        // Open chat window on UI thread
                        Contact finalSender = sender;
                        SwingUtilities.invokeLater(() -> {
                            // "Me" for the view
                            Contact me = new Contact(nickname, "") ;
                            ViewChat view ;

                            // Check if a chat window is already open for this user (reconnection logic)
                            if (openViews.containsKey(finalSender.getIpAddress())) {
                                // Reuse the existing view and re-enable input
                                view = openViews.get(finalSender.getIpAddress()) ;
                                view.enableInput() ;
                                view.displayMessage("System", "User reconnected", null) ;

                            } else {
                                // Create a new chat window if none exists
                                view = new ViewChat(finalSender, me) ;
                                // Register the new view in the map to track open sessions
                                openViews.put(finalSender.getIpAddress(), view) ;
                            }

                            // Bind the network session to the chat view via the controller
                            new ControllerChat(session, finalSender, view) ;
                        });
                    } catch (Exception e) {
                        System.out.println("[VIEW MANAGER] Error on new connection " + e.getMessage());
                    }
                }
            }) ;

            tcpServer.start() ;

            // Launch the Main Menu UI
            viewMenu = new ViewMenu(nickname) ;
            // Initialize the menu controller to handle contact list interactions
            ControllerMenu controllerMenu = new ControllerMenu(viewMenu, contactList, nickname);

        } catch (Exception e) {
            System.out.println("[VIEW MANAGER] " + e.getMessage());
        }

    }
}
