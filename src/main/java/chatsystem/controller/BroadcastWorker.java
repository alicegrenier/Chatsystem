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
        System.out.println("[BROADCAST WORKER] Components initialized, toDo = " + this.toDo);

        try {
            this.server = new UDPServer(1652); //PORT
            this.client = new UDPClient() ;
            server.start();
            System.out.println("[BROADCAST WORKER] UDP server launched ");
        } catch (Exception e) {
            System.out.println("[CONTROLLER] " + e.getMessage()) ;
        }

    }

    @Override
    protected ResultValidation doInBackground() throws Exception {
        System.out.println("[BROADCAST WORKER] Entering doInBackground");
        ResultValidation result = new ResultValidation() ;
        try{
            // envoi du broadcast
            UDPClient.broadcastAll(nicknameToSend,  1652) ;
            // boucle d'écoute
            long startTime = System.currentTimeMillis() ;
            long timeout = 10000 ;
            int i = 0 ;
            System.out.println("[BROADCAST WORKER] Entering waiting loop");
            while(System.currentTimeMillis() - startTime < timeout) {
                i++;
            }
            System.out.println("[BROADCAST WORKER] waiting loop over");
            //Observer on the server
            this.server.addObserver(new UDPServer.Observer() {
                @Override
                public void handleUDPMessage(UDPMessage received) {
                    try {
                        UDPServerController.handleContactDiscoveryMessage(received, contactList);
                        System.out.println("[BROADCAST WORKER] In handleUDPMessage");
                    } catch (Exception e) {
                        System.out.println("[CONTROLLER] " + e.getMessage());
                    }
                }
            }) ;

            // détermination du résultat final
            if (contactList.hasNickname(nicknameToSend)) {
                result = new ResultValidation(1);
                System.out.println("[BROADCAST WORKER] Setting result to 1");
            } else {
                result = new ResultValidation(2) ;
                System.out.println("[BROADCAST WORKER] Setting result to 2");
            }

            // fermeture du server :
            server.setRunning(false);
            System.out.println("[BROADCAST WORKER] shutting down UDP server");
        } catch (Exception e){
            System.out.println("[BROADCAST WORKER] " + e.getMessage()) ;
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
                this.toDo = 1 ;
                System.out.println("[BROADCAST WORKER] toDo value was affected to 1, and is actually " + toDo);
            } else {
                // access main window
                this.toDo = 2 ;
                System.out.println("[BROADCAST WORKER] toDo value was affected to 2, and is actually " + toDo);
            }
        } catch (Exception e) {
            System.out.println("[CONTROLLER] " + e.getMessage()) ;
        }
    }
}
