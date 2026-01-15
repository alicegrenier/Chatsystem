package chatsystem.ui;

import java.awt.* ;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.* ;

/**
 * Represents the initial connection window (Login Screen) of the ChatSystem application.
 * <p>
 * This class provides the user interface for entering a nickname. It features a custom
 * background image fetched from a URL and a centered login form styled with Flat design principles.
 * </p>
 */
public class ViewConnection extends JFrame{

    /** Title displayed on the window border. */
    private static final String connectionWindowTitle = "ChatSystem connection" ;
    /** Input field for the user to type their nickname. */
    private static final String mainWindowTitle = "ChatSystem" ;
    /** Button to trigger the login process. */
    private JTextField username  ;
    /** Label displaying instructions or error messages (e.g., "Nickname taken"). */
    private JButton logInButton ;
    /** Container panel (unused in current implementation but kept for structure). */
    private JLabel subLabel ;

    /**
     * Constructs the ViewConnection frame.
     * <p>
     * Initializes the window properties, loads the background image, sets up the
     * layout managers, and creates the UI components (text fields, buttons).
     * </p>
     */
    public ViewConnection() {
        // Create the window.
        super(connectionWindowTitle) ;
        // Set up the window
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE) ;
        // Define initial window size
        this.setSize(600, 450) ;
        // Center window on screen
        this.setLocationRelativeTo(null) ;

        // Background image loading
        BufferedImage img = null ;
        try {
            // Attempt to load the retro-style flower background from a remote URL
            URL url = new URL("https://lemondedupapierpeint.fr/cdn/shop/files/papier-peint-fleurs-annes-70.jpg?v=1711548641") ;
            img = ImageIO.read(url) ;
        } catch (Exception e) {
            System.out.println("[VIEW CONNECTION] Could not download background picture " + e.getMessage()) ;
        }
        final BufferedImage bgImage = img ;

        // Custom background panel
        // Create a JPanel that overrides paintComponent to draw the image
        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (bgImage != null) {
                    // Draw the image scaled to cover the entire panel area
                    g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                    } else {
                    // Fallback to a solid gray color if the image failed to load (no internet)
                    g.setColor(Color.LIGHT_GRAY);
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        backgroundPanel.setLayout(new GridBagLayout()) ;

        // Central form card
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

        // Log in button configuration
        this.logInButton = new JButton("Login") ; // bouton de connexion
        this.logInButton.setActionCommand("LOG_IN") ;
        // Styling the button
        logInButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        logInButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        logInButton.setBackground(new Color(236, 72, 153));
        logInButton.setForeground(Color.WHITE);
        logInButton.setFocusPainted(false);
        logInButton.setBorderPainted(false);
        logInButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logInButton.setMaximumSize(new Dimension(300, 40)) ;

        // Assembling the card panel
        cardPanel.add(subLabel);
        cardPanel.add(Box.createVerticalStrut(25));
        cardPanel.add(username);
        cardPanel.add(Box.createVerticalStrut(15));
        cardPanel.add(logInButton);
        // Add the card to the background (it will be centered by GridBagLayout)
        backgroundPanel.add(cardPanel) ;

        this.setContentPane(backgroundPanel) ;
        this.setVisible(true) ;

    }

    /**
     * Gets the text field component used for username entry.
     * @return The JTextField instance.
     */
    public JTextField getUsername() {
        return this.username ;
    }

    /**
     * Gets the login button component.
     * @return The JButton instance.
     */
    public JButton getLogInButton() {
        return this.logInButton ;
    }

    /**
     * Retrieves the text currently entered in the username field.
     * @return The nickname string.
     */
    public String getUsernameEntered() {
        return username.getText() ;
    }

    /**
     * Registers an ActionListener to handle login events.
     * <p>
     * This attaches the listener to both the "Login" button and the "Enter" key
     * action on the text field.
     * </p>
     * @param listener The controller that will handle the login logic.
     */
    public void addConnectionListener(ActionListener listener) {
        logInButton.addActionListener(listener) ;
        username.addActionListener(listener);
        username.setActionCommand("LOG_IN");
    }

    /**
     * Resets the window state, typically called when a nickname is invalid or taken.
     * <p>
     * Clears the input field, re-enables controls, and updates the label to show an error message.
     * </p>
     */
    public void refreshWindow() {
        this.username.setText("") ; // vide le texte
        this.username.setEnabled(true) ; // réactive la saisie
        this.logInButton.setEnabled(true) ; // réactive le bouton
        this.subLabel.setText("Nickname unavailable, please enter new nickname") ;
        this.revalidate() ;
        this.repaint() ;
    }

}
