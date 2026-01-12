package chatsystem.controller;
import chatsystem.contacts.ContactList;
import chatsystem.network.UDPClient;
import chatsystem.network.UDPMessage;
import chatsystem.network.UDPServer;
import chatsystem.ui.ViewManager;
import chatsystem.util.dto.ResultValidation ;

import javax.swing.SwingWorker ;
import java.io.IOException;
import java.net.InetAddress;

public class BroadcastWorker extends SwingWorker<ResultValidation, Void> {

    private final String nicknameToSend ;
    public UDPClient client ;
    public UDPServer server ;
    public ContactList contactList ;

    public BroadcastWorker(String nickname) {

        this.nicknameToSend = nickname ;
        this.contactList = ContactList.getInstance() ;
        this.contactList.clear() ;

        try {
            this.server = new UDPServer(1652); //PORT
            //this.client = new UDPClient() ;
            //server.start();

            //Observer on the server
            System.out.println("[BROADCAST WORKER] Adding observer on the server ");
            this.server.addObserver(new UDPServer.Observer() {
                @Override
                public void handleUDPMessage(UDPMessage received) {
                    try {
                        System.out.println("[BROADCAST WORKER] In handleUDPMessage");
                        // Ignore one's own messages
                        if (isOwnIp(received.getSenderAddress())) {
                            System.out.println("[BROADCAST WORKER] Message from own IP address ignored");
                            return ;
                        }

                        UDPServerController.handleContactDiscoveryMessage(received, contactList, nicknameToSend);
                        System.out.println("[BROADCAST WORKER] handleContactDiscoveryMessage launched ");

                    } catch (Exception e) {
                        System.out.println("[BROADCAST WORKER] " + e.getMessage());
                    }
                }
            }) ;
            this.server.start() ;
            System.out.println("[BROADCAST WORKER] UDP server launched ");

        } catch (Exception e) {
            System.out.println("[CONTROLLER] " + e.getMessage()) ;
        }

    }

    @Override
    protected ResultValidation doInBackground() throws Exception {

        System.out.println("[BROADCAST WORKER] Entering doInBackground");
        ResultValidation result = new ResultValidation() ;

        // envoi du broadcast
        UDPClient.broadcastAll(nicknameToSend,  1652) ;
        Thread.sleep(2000) ;

        // détermination du résultat final
        if (contactList.hasNickname(nicknameToSend)) {
            //server.setRunning(false) ;
            result = new ResultValidation(1) ;
            System.out.println("[BROADCAST WORKER] Setting result to 1, pseudo unavailable, shutting down UDP server") ;
        } else {
            result = new ResultValidation(2) ;
            System.out.println("[BROADCAST WORKER] Setting result to 2, pseudo available");
        }

        if(server != null) {
            server.setRunning(false) ;
            System.out.println("[BROADCAST WORKER] Closing UDP server") ;
        }
        return result ;
    }

    @Override
    protected void done() {
        try {
            ResultValidation result = get();
            System.out.println("[BROADCAST WORKER] retrieving result");

            // changement d'interface graphique en fonction du résultat
            if (result.isTaken()) {
                // refresh window
                System.out.println("[BROADCAST WORKER] pseudo already taken, refreshing window ");
                ViewManager.refreshViewConnection() ;
            } else {
                // access main window
                System.out.println("[BROADCAST WORKER] pseudo available, accessing main window and closing connection window");
                ViewManager.closeViewConnection() ;
                ViewManager.launchMainWindow(nicknameToSend) ;
            }
        } catch (Exception e) {
            System.out.println("[BROADCAST WORKER] " + e.getMessage()) ;
        }
    }

    private boolean isOwnIp (String senderAddress) {
        try {
            String cleanIp = senderAddress.startsWith("/") ? senderAddress.substring(1) : senderAddress ;
            InetAddress addr = InetAddress.getByName(cleanIp) ;

            if (addr.isLoopbackAddress()) {
                return true ;
            }

            return java.net.NetworkInterface.getByInetAddress(addr) != null ;
        } catch (Exception e) {
            System.out.println("[BROADCAST WORKER] " + e.getMessage());
            return false ;
        }
    }
}
