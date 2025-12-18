package chatsystem.ui;
import chatsystem.controller.ControllerView;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ViewManager {

    public ViewConnection viewConnection ;

    public ViewMenu viewMenu ;

    public void launchViewConnection() {
        viewConnection = new ViewConnection() ;
        ControllerView actionListener = new ControllerView(viewConnection) ;
        viewConnection.addConnectionListener(actionListener) ;
        if(actionListener.toDo == 1) {
            refreshViewConnection() ;
        } else {
            launchMainWindow() ;
        }
    }

    public void refreshViewConnection() {
        viewConnection.refreshWindow() ;
    }

    public void launchMainWindow() {
        viewMenu = new ViewMenu() ;
        viewMenu.openMainWindow("Alice") ;
    }
}
