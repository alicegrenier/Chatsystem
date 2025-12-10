package chatsystem.controller;
import chatsystem.network.UDPClient;
import chatsystem.network.UDPServer;
import chatsystem.util.dto.ResultValidation ;

import javax.swing.SwingWorker ;
import java.net.InetAddress;

public class BroadcastWorker extends SwingWorker<ResultValidation, Void> {

    private final String nicknameToSend ;
    private final String ipAddressToSend ;
    private final UDPClient client ;
    private final UDPServer server ;

    public BroadcastWorker(String nickname, String ipAddressToSend, UDPClient initClient, UDPServer initServer) {
        this.nicknameToSend = nickname ;
        this.ipAddressToSend = ipAddressToSend ;
        this.client = initClient ;
        this.server = initServer ;

    }

    @Override
    protected ResultValidation doInBackground() throws Exception {
        try{
            // envoi du broadcast
            UDPClient.broadcastAll(nicknameToSend,  1652) ;
            // attente
            // boucle d'écoute
            // détermination du résultat final
            // return resultat final
        }
    }

    @Override
    protected void done() {
        try {
            ResultValidation result = get();

            // changement d'interface graphique en fonction du résultat
        }
    }
}
