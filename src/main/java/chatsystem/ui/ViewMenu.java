package chatsystem.ui;

import javax.swing.*;
import java.awt.*;

public class ViewMenu {

    public void openMainWindow(String nickname) {

        // Create and set up the window.
        JFrame frameMenu = new JFrame("Chatsystem Menu") ;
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
