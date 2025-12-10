package chatsystem.controller;
import chatsystem.network.UDPClient;
import chatsystem.network.UDPServer;
import chatsystem.ui.ViewConnection;

import java.awt.event.* ;
import javax.swing.* ;


public class ViewController implements ActionListener{

    private final ViewConnection viewConnection ;
    private final UDPClient udpClient ;
    private final UDPServer udpServer ;

    public ViewController(ViewConnection initViewConnection, UDPClient client, UDPServer server) {
        this.viewConnection = initViewConnection ;
        this.udpClient = client ;
        this.udpServer = server ;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String actionCommand = e.getActionCommand() ;

        if("LOG_IN".equals(actionCommand)){
            String nickname = viewConnection.getUsernameEntered() ;
            BroadcastWorker worker = new BroadcastWorker(nickname, "10.10.10.0", this.udpClient, this.udpServer) ;
            worker.execute() ;
        }

    }
}
