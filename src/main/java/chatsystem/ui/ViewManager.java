package chatsystem.ui;
import chatsystem.controller.ControllerView;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ViewManager {

    public static ViewConnection viewConnection ;

    public static ViewMenu viewMenu ;

    public static void launchViewConnection() {
        viewConnection = new ViewConnection() ;
        ControllerView actionListener = new ControllerView(viewConnection) ;
        System.out.println("[VIEW MANAGER] initializing view connection");
        viewConnection.addConnectionListener(actionListener) ;
        System.out.println("[VIEW MANAGER] adding action listener");
    }

    public static void refreshViewConnection() {
        viewConnection.refreshWindow() ;
    }

    public static void closeViewConnection() {
        viewConnection.dispose() ;
    }

    public static void launchMainWindow(String nickname) {
        viewMenu = new ViewMenu() ;
        viewMenu.openMainWindow(nickname) ;
    }

    /*public static void main(String[] args) {
        launchViewConnection() ;
        // launchMainWindow("alice");
    }*/
}
