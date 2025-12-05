package chatsystem.ui;

import java.awt.* ;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.* ;

public class ViewConnection {

    private static final String connectionWindowTitle = "ChatSystem connection" ;

    private static final String mainWindowTitle = "ChatSystem" ;

    public static void main(String[] args) {
        // Schedule a job for the event-dispatching thread:
        // creating and showing this application's GUI.
        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                createAndShowGUI();
            }
        });
    }

    /**
     * Create the GUI and show it.  For thread safety,
     * this method should be invoked from the
     * event-dispatching thread.
     */
    private static void createAndShowGUI() {
        // Create and set up the window.
        JFrame frameConnection = new JFrame(connectionWindowTitle) ;
        frameConnection.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE) ;
        // Define initial window size
        frameConnection.setSize(300, 300) ;
        // Center window on screen
        frameConnection.setLocationRelativeTo(null) ;

        // Creating panel to organize components
        JPanel panel = new JPanel() ;
        frameConnection.add(panel) ;

        // Add components
        // Label to indicate action to perform
        JLabel label = new JLabel("Please enter your nickname") ;
        panel.add(label) ;
        // Text field
        JTextField textField = new JTextField(15) ;
        panel.add(textField) ;
        // Validation button
        JButton button = new JButton("Log In") ;
        panel.add(button) ;

        // Add button action
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Retrieve text
                String nickname = textField.getText() ;

                // Display given nickname
                if(nickname.trim().isEmpty()) {
                    JOptionPane.showMessageDialog(frameConnection, "Please enter your nickname", "Warning", JOptionPane.WARNING_MESSAGE) ;
                } else {
                    // JOptionPane.showMessageDialog(frame, "Hello, " + nickname + " !", "Welcome", JOptionPane.INFORMATION_MESSAGE) ;
                    frameConnection.dispose() ;
                    openMainWindow(nickname) ;
                }
            }
                                 });

        // Make window visible
        frameConnection.setVisible(true) ;

    }

    private static void openMainWindow(String nickname) {

        // Create and set up the window.
        JFrame frameMenu = new JFrame(mainWindowTitle) ;
        frameMenu.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE) ;
        frameMenu.setSize(400, 300) ;
        frameMenu.setLocationRelativeTo(null) ;

        // Creating panel to organize components
        JPanel panelMenu = new JPanel(new BorderLayout()) ;
        frameMenu.add(panelMenu) ;
        
        // Add welcoming message
        JLabel welcomeLabel = new JLabel("Welcome " + nickname + " !", SwingConstants.CENTER) ;
        welcomeLabel.setFont(new Font("Serif", Font.BOLD, 24)) ;
        panelMenu.add(welcomeLabel, BorderLayout.CENTER) ;

        // Make window visible
        frameMenu.setVisible(true) ;
    }

}
