package chatsystem.ui;

import java.awt.* ;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.* ;

public class ViewConnection extends JFrame{

    private static final String connectionWindowTitle = "ChatSystem connection" ;

    private static final String mainWindowTitle = "ChatSystem" ;

    private JTextField username  ;

    private JButton logInButton ;

    private JLabel label ;

    private JPanel panel ;

    public ViewConnection() {
        // Create the window.
        super(connectionWindowTitle) ;

        // Initializing components
        this.username = new JTextField(15) ; // champ prénom
        this.logInButton = new JButton("Login") ; // bouton de connexion
        this.logInButton.setActionCommand("LOG_IN") ;

        // Set up the window
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE) ;
        // Define initial window size
        this.setSize(300, 300) ;
        // Center window on screen
        this.setLocationRelativeTo(null) ;

        // Creating panel to organize components
        this.panel = new JPanel() ;
        this.add(panel) ;

        // Add components
        // Label to indicate action to perform
        this.label = new JLabel("Please enter your nickname") ;
        panel.add(label) ;
        // Add text field
        panel.add(this.getUsername()) ;
        // Add connection button
        panel.add(logInButton) ;

        // Make window visible
        this.setVisible(true) ;

    }

    public JTextField getUsername() {
        return this.username ;
    }

    public JButton getLogInButton() {
        return this.logInButton ;
    }
    
    public String getUsernameEntered() {
        return username.getText() ;
    }

    public void addConnectionListener(ActionListener listener) {
        logInButton.addActionListener(listener) ;
        username.addActionListener(listener);
        username.setActionCommand("LOG_IN");
    }

    public void refreshWindow() {
        this.username.setText("") ; // vide le texte
        this.username.setEnabled(true) ; // réactive la saisie
        this.logInButton.setEnabled(true) ; // réactive le bouton
        this.label.setText("Nickname unavailable, please enter new nickname") ;
        this.revalidate() ;
        this.repaint() ;
    }

}
