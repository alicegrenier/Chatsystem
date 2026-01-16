package chatsystem.controller;
import chatsystem.contacts.ContactList;
import chatsystem.network.UDPClient;
import chatsystem.network.UDPMessage;
import chatsystem.network.UDPServer;
import chatsystem.ui.ViewManager;
import chatsystem.util.dto.ResultValidation ;

import javax.swing.SwingWorker ;
import java.net.InetAddress;

/**
 * Background task responsible for validating the uniqueness of a nickname.
 * <p>
 * This class extends {@link SwingWorker} to perform network operations (UDP Broadcast)
 * without freezing the Event Dispatch Thread (EDT). It broadcasts the requested nickname,
 * listens for responses, and determines if the nickname is available.
 * </p>
 */
public class BroadcastWorker extends SwingWorker<ResultValidation, Void> {

    /** The nickname that the user wants to use. */
    private final String nicknameToSend ;
    /** Temporary UDP server to listen for responses during the validation phase. */
    public UDPServer server ;
    /** Reference to the contact list to check for collisions. */
    public ContactList contactList ;

    /**
     * Constructs the worker and initializes the temporary network listener.
     *
     * @param nickname The nickname to validate.
     */
    public BroadcastWorker(String nickname) {

        this.nicknameToSend = nickname ;
        this.contactList = ContactList.getInstance() ;
        // Clear list to ensure we only check against currently active responders
        this.contactList.clear() ;

        try {
            // Initialize a temporary UDP server on port 1652 to listen for "I am here" replies
            this.server = new UDPServer(1652);

            //Observer on the server
            this.server.addObserver(new UDPServer.Observer() {
                @Override
                public void handleUDPMessage(UDPMessage received) {
                    try {
                        // Filter out multicast loopback to avoid conflict with self
                        if (isOwnIp(received.getSenderAddress())) {
                            return ;
                        }

                        // Delegate the parsing of the message (Login, Nickname, etc.) to the controller logic
                        UDPServerController.handleContactDiscoveryMessage(received, contactList, nicknameToSend);

                    } catch (Exception e) {
                        System.out.println("[BROADCAST WORKER] " + e.getMessage());
                    }
                }
            }) ;

            // Start listening before sending the broadcast
            this.server.start() ;

        } catch (Exception e) {
            System.out.println("[CONTROLLER] " + e.getMessage()) ;
        }
    }

    /**
     * Executes the validation logic in a background thread.
     * <p>
     * Sends the broadcast, waits for a response window (2 seconds), and checks
     * if the nickname was added to the contact list by the observer.
     * </p>
     *
     * @return A ResultValidation object containing the status (Available/Taken).
     * @throws Exception If an error occurs during execution.
     */
    @Override
    protected ResultValidation doInBackground() throws Exception {

        ResultValidation result = new ResultValidation() ;

        // Send the nickname to everyone on the network (Port 1652)
        UDPClient.broadcastAll(nicknameToSend,  1652) ;

        // Wait 2 seconds to gather responses from other peers
        Thread.sleep(2000) ;

        // Check if the contact list now contains the requested nickname
        if (contactList.hasNickname(nicknameToSend)) {
            // Nickname is already in use
            result = new ResultValidation(1) ;
        } else {
            // Nickname is valid
            result = new ResultValidation(2) ;
        }

        // Stop the temporary server to free the port for the main application
        if (server != null) {
            server.setRunning(false) ;
        }
        return result ;
    }

    /**
     * Executed on the Event Dispatch Thread (EDT) when doInBackground is finished.
     * <p>
     * Updates the UI based on the validation result: either refreshes the login screen
     * (error) or launches the main window (success).
     * </p>
     */
    @Override
    protected void done() {
        try {
            // Retrieve the result computed in doInBackground
            ResultValidation result = get();

            // Update UI based on validation status
            if (result.isTaken()) {
                // Nickname taken: Reset login view with error message
                ViewManager.refreshViewConnection() ;
            } else {
                // Nickname available: Close login and open main dashboard
                ViewManager.closeViewConnection() ;
                ViewManager.launchMainWindow(nicknameToSend) ;
            }
        } catch (Exception e) {
            System.out.println("[BROADCAST WORKER] " + e.getMessage()) ;
        }
    }

    /**
     * Helper method to determine if an IP address belongs to the local machine.
     *
     * @param senderAddress The IP address string to check.
     * @return True if the IP is local, False otherwise.
     */
    private boolean isOwnIp (String senderAddress) {
        try {
            String cleanIp = senderAddress.startsWith("/") ? senderAddress.substring(1) : senderAddress ;
            InetAddress addr = InetAddress.getByName(cleanIp) ;

            if (addr.isLoopbackAddress()) {
                return true ;
            }

            // Check if the address is assigned to any local network interface
            return java.net.NetworkInterface.getByInetAddress(addr) != null ;
        } catch (Exception e) {
            System.out.println("[BROADCAST WORKER] " + e.getMessage());
            return false ;
        }
    }
}
