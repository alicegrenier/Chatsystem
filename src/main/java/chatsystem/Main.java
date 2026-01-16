package chatsystem;

import static chatsystem.ui.ViewManager.launchViewConnection;

/**
 * The entry point for the ChatSystem application.
 * <p>
 * This class is responsible for bootstrapping the application by initializing
 * the user interface and handling global startup exceptions.
 * </p>
 */
public class Main {

    /**
     * The default network port used for communication.
     * <p>
     * This port (1652) is used for both UDP contact discovery broadcasts
     * and TCP chat session connections.
     * </p>
     */
    public static final int PORT = 1652 ;

    /**
     * The main method that launches the application.
     *
     * @param args Command line arguments (not used in this application).
     */
    public static void main(String[] args) {
        try {
            // Hand over control to the ViewManager to display the initial login window
            launchViewConnection() ;

        } catch (Exception e) {
            // Global exception handler to catch and log any startup failures
            System.out.println("[MAIN] " + e.getMessage()) ;
        }
    }
}