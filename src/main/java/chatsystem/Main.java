package chatsystem;

import static chatsystem.ui.ViewManager.launchViewConnection;


public class Main {

    public static final int PORT = 1652 ;

    public static void main(String[] args) {
        try {
            //com.formdev.flatlaf.FlatLightLaf.setup() ;
            launchViewConnection() ;

        } catch (Exception e) {
            System.out.println("[MAIN] " + e.getMessage()) ;
        }
    }
}