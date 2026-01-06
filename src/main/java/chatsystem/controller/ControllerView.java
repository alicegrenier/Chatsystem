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
        System.out.println("[CONTROLLER VIEW] entering actionPerformed");
        String actionCommand = e.getActionCommand() ;

        if("LOG_IN".equals(actionCommand)){
            System.out.println("[CONTROLLER VIEW] log in button pressed");
            String nickname = viewConnection.getUsernameEntered() ;
            System.out.println("[CONTROLLER VIEW] nickname entered : " + nickname);
            BroadcastWorker worker = new BroadcastWorker(nickname) ;
            System.out.println("[CONTROLLER VIEW] broadcast worker launched");
            worker.execute() ;
            System.out.println("[CONTROLLER VIEW] broadcast worker execution");
            this.toDo = worker.toDo ;
            System.out.println("[CONTROLLER VIEW] worker toDo = " + this.toDo);

        }

    }
}
