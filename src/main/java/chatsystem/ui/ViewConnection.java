package chatsystem.ui;

import java.awt.* ;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.* ;

public class ViewConnection extends JFrame{

    private static final String connectionWindowTitle = "ChatSystem connection" ;

    private static final String mainWindowTitle = "ChatSystem" ;

    private JTextField username  ;

    private JButton logInButton ;

    private JLabel subLabel ;

    private JPanel panel ;

    public ViewConnection() {
        // Create the window.
        super(connectionWindowTitle) ;

        // Set up the window
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE) ;
        // Define initial window size
        this.setSize(600, 450) ;
        // Center window on screen
        this.setLocationRelativeTo(null) ;

        // Background picture
        BufferedImage img = null ;
        try {
            URL url = new URL("https://lemondedupapierpeint.fr/cdn/shop/files/papier-peint-fleurs-annes-70.jpg?v=1711548641") ;
            img = ImageIO.read(url) ;
        } catch (Exception e) {
            System.out.println("[VIEW CONNECTION] Could not download background picture " + e.getMessage()) ;
        }
        final BufferedImage bgImage = img ;

        // Background panel
        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (bgImage != null) {
                    // Dessine l'image étirée pour couvrir tout le panneau
                    // (Utilisez RenderingHints si vous voulez un redimensionnement plus joli, mais ici ça suffit)
                    g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                    } else {
                    // Fallback gris si pas d'internet
                    g.setColor(Color.LIGHT_GRAY);
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        backgroundPanel.setLayout(new GridBagLayout()) ;

        // Central panel
        JPanel cardPanel = new JPanel() ;
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS)) ;
        cardPanel.setBackground(new Color(255, 255, 255, 230)) ;
        cardPanel.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50)) ;

        // Label to indicate action to perform
        this.subLabel = new JLabel("Please enter your nickname") ;
        subLabel.setAlignmentX(Component.CENTER_ALIGNMENT) ;
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12)) ;
        subLabel.setForeground(Color.GRAY) ;

        // Initializing components
        this.username = new JTextField(15) ;
        username.setMaximumSize(new Dimension(300, 40)) ;
        username.setFont(new Font("Segoe UI", Font.PLAIN, 14)) ;
        username.setAlignmentX(Component.CENTER_ALIGNMENT) ;
        username.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        // Log in button
        this.logInButton = new JButton("Login") ; // bouton de connexion
        this.logInButton.setActionCommand("LOG_IN") ;

        logInButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        logInButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        logInButton.setBackground(new Color(236, 72, 153));
        logInButton.setForeground(Color.WHITE);
        logInButton.setFocusPainted(false);
        logInButton.setBorderPainted(false);
        logInButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logInButton.setMaximumSize(new Dimension(300, 40)) ;

        // Assembling
        cardPanel.add(subLabel);
        cardPanel.add(Box.createVerticalStrut(25));
        cardPanel.add(username);
        cardPanel.add(Box.createVerticalStrut(15));
        cardPanel.add(logInButton);
        backgroundPanel.add(cardPanel) ;



        // Creating panel to organize components
        /*this.panel = new JPanel() ;
        this.add(panel) ;

        // Add components

        panel.add(subLabel) ;
        // Add text field
        panel.add(this.getUsername()) ;
        // Add connection button
        panel.add(logInButton) ;*/

        this.setContentPane(backgroundPanel) ;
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
        this.subLabel.setText("Nickname unavailable, please enter new nickname") ;
        this.revalidate() ;
        this.repaint() ;
    }

}
