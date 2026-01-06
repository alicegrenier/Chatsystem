package chatsystem.controller;
import chatsystem.network.UDPClient;
import chatsystem.network.UDPServer;
import chatsystem.ui.ViewConnection;
import chatsystem.ui.ViewManager;

import java.awt.event.* ;


public class ControllerView implements ActionListener{

    private ViewConnection viewConnection ;
    public int toDo ;

    public ControllerView(ViewConnection initViewConnection) {
        this.viewConnection = initViewConnection ;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String actionCommand = e.getActionCommand() ;

        if("LOG_IN".equals(actionCommand)){
            String nickname = viewConnection.getUsernameEntered() ;
            BroadcastWorker worker = new BroadcastWorker(nickname) ;
            worker.execute() ;
            this.toDo = worker.toDo ;

        }

    }
}
