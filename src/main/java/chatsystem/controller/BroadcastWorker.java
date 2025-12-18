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
    //private final String ipAddressToSend ;
    //private ViewManager viewManager ;
    public UDPClient client ;
    public UDPServer server ;
    public ContactList contactList ;
    public int toDo ;

    public BroadcastWorker(String nickname) {

        this.nicknameToSend = nickname ;
        this.contactList = ContactList.getInstance() ;
        this.toDo = 0 ;

        try {
            this.server = new UDPServer(1652); //PORT
            this.client = new UDPClient() ;
            server.start();
        } catch (Exception e) {
            System.out.println("[CONTROLLER] " + e.getMessage()) ;
        }

    }

    @Override
    protected ResultValidation doInBackground() throws Exception {
        ResultValidation result = new ResultValidation() ;
        try{
            // envoi du broadcast
            UDPClient.broadcastAll(nicknameToSend,  1652) ;
            // boucle d'écoute
            //Observer on the server
            this.server.addObserver(new UDPServer.Observer() {
                @Override
                public void handleUDPMessage(UDPMessage received) {
                    try {
                        UDPServerController.handleContactDiscoveryMessage(received, contactList);
                    } catch (Exception e) {
                        System.out.println("[CONTROLLER] " + e.getMessage());
                    }
                }
            }) ;

            // détermination du résultat final
            if (contactList.hasNickname(nicknameToSend)) {
                result = new ResultValidation(1);
            } else {
                result = new ResultValidation(2) ;
            }

            // fermeture du server :
            server.setRunning(false);
        } catch (Exception e){
            System.out.println("[CONTROLLER] " + e.getMessage()) ;
        }
        return result ;
    }

    @Override
    protected void done() {
        try {
            ResultValidation result = get();

            // changement d'interface graphique en fonction du résultat
            if (result.isTaken()) {
                // refresh window
                this.toDo = 1 ;
            } else {
                // access main window
                this.toDo = 2 ;
            }
        } catch (Exception e) {
            System.out.println("[CONTROLLER] " + e.getMessage()) ;
        }
    }
}
