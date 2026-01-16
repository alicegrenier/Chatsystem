package chatsystem.controller;
import chatsystem.ui.ViewConnection;

import java.awt.event.* ;

/**
 * Controller for the initial connection window (Login View).
 * <p>
 * This class implements {@link ActionListener} to handle user interactions on the login screen,
 * specifically the "Log In" button click. It orchestrates the transition from the UI
 * to the background network verification task.
 * </p>
 */
public class ControllerConnection implements ActionListener{

    /** Reference to the connection window UI to retrieve user input. */
    private ViewConnection viewConnection ;

    /**
     * Constructs a new ControllerConnection.
     *
     * @param initViewConnection The instance of the connection window to control.
     */
    public ControllerConnection(ViewConnection initViewConnection) {
        this.viewConnection = initViewConnection ;
    }

    /**
     * Invoked when an action occurs in the view.
     * <p>
     * Captures the "LOG_IN" event, retrieves the entered nickname, and launches
     * a background worker to validate the nickname availability over the network.
     * </p>
     *
     * @param e The event to be processed.
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        // Retrieve the command string associated with the action event
        String actionCommand = e.getActionCommand() ;

        // Check if the event was triggered by the Login button or Enter key
        if("LOG_IN".equals(actionCommand)){
            // Retrieve the nickname currently typed in the text field
            String nickname = viewConnection.getUsernameEntered() ;

            // Initialize the SwingWorker to handle UDP broadcast in a background thread
            // This prevents the UI from freezing while waiting for network responses
            BroadcastWorker worker = new BroadcastWorker(nickname) ;
            // Execute the worker asynchronously
            worker.execute() ;
        }
    }
}
