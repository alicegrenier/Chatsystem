package chatsystem.ui;

import javax.swing.*;
import java.awt.*;

public class ViewMenu extends JFrame {

    private String nickname ;

    private static String menuWindowTitle = "ChatSystem menu";

    private JPanel panelMenu ;

    private JLabel welcomeLabel ;

    public ViewMenu(String nickname) {
        super(menuWindowTitle) ;
        this.nickname = nickname ;

        // Create and set up the window.
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE) ;
        this.setSize(400, 300) ;
        this.setLocationRelativeTo(null) ;

        // Creating panel to organize components
        panelMenu = new JPanel(new BorderLayout()) ;
        this.add(panelMenu) ;

        // Add welcoming message
        welcomeLabel = new JLabel("Welcome " + nickname + " !", SwingConstants.CENTER) ;
        welcomeLabel.setFont(new Font("Serif", Font.BOLD, 24)) ;
        panelMenu.add(welcomeLabel, BorderLayout.CENTER) ;

        // Make window visible
        this.setVisible(true) ;
    }
}
