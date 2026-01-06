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
        if(actionListener.toDo == 1) {
            System.out.println("[VIEW MANAGER] value of toDo should be 1, is " + actionListener.toDo);
            refreshViewConnection() ;
        } else if (actionListener.toDo == 2) {
            System.out.println("[VIEW MANAGER] value of toDo should be 2, is " + actionListener.toDo);
            launchMainWindow(viewConnection.getUsernameEntered()) ;
        } /*else { // if errors, refresh window
            refreshViewConnection();
        }*/
    }

    public static void refreshViewConnection() {
        viewConnection.refreshWindow() ;
    }

    public static void launchMainWindow(String nickname) {
        viewMenu = new ViewMenu() ;
        viewMenu.openMainWindow(nickname) ;
    }

    public static void main(String[] args) {
        launchViewConnection() ;
        // launchMainWindow("alice");
    }
}
