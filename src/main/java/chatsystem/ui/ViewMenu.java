package chatsystem.ui;

import chatsystem.contacts.Contact;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.image.BufferedImage;
import java.net.URL;
import javax.imageio.ImageIO;

/**
 * Represents the main menu window of the ChatSystem application.
 * <p>
 * This class displays the user's dashboard, including the list of connected
 * and disconnected contacts, the option to change the nickname, and handles
 * the visual organization of these elements with a custom aesthetic.
 * </p>
 */
public class ViewMenu extends JFrame {

    /** The current nickname of the local user. */
    private String nickname;
    /** Text field for entering a new nickname. */
    private JTextField newNicknameField;
    /** Button to trigger the nickname change action. */
    private JButton changeNicknameButton;
    /** Label displaying the welcome message. */
    private JLabel welcomeLabel;
    /** Swing component to display the list of connected contacts. */
    private JList<Contact> contactListUI;
    /** Data model for the connected contacts list. */
    private DefaultListModel<Contact> listModel;
    /** Swing component to display the list of disconnected contacts. */
    private JList<Contact> disconnectedListUI;
    /** Data model for the disconnected contacts list. */
    private DefaultListModel<Contact> disconnectedModel;

    /**
     * Constructs a new ViewMenu and initializes the user interface.
     *
     * @param nickname The initial nickname of the user to display.
     */
    public ViewMenu(String nickname) {
        super("ChatSystem Menu");
        this.nickname = nickname;

        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setSize(700, 700);
        this.setLocationRelativeTo(null);

        // Background picture
        BufferedImage img = null;
        try {
            // Load the background image from a remote URL
            URL url = new URL("https://cdn.pixabay.com/photo/2023/08/12/03/03/flowers-8184659_1280.png");
            img = ImageIO.read(url);
        } catch (Exception e) {
            System.err.println("Error menu image : " + e.getMessage());
        }
        final BufferedImage bgImage = img;

        // Custom panel to paint the background image covering the whole window
        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (bgImage != null) {
                    // Draw the image scaled to fill the panel
                    g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                } else {
                    // Fallback color if image fails to load
                    g.setColor(new Color(250, 240, 230));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        // Use GridBagLayout to center the inner card panel
        backgroundPanel.setLayout(new GridBagLayout()); // Pour centrer la carte

        // Central panel
        JPanel cardPanel = new JPanel(new BorderLayout());
        cardPanel.setBackground(new Color(255, 255, 255, 230));
        cardPanel.setPreferredSize(new Dimension(400, 500));
        cardPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header (welcome label + nickname change option)
        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 0, 10));
        headerPanel.setOpaque(false);

        welcomeLabel = new JLabel("Hello " + nickname + " !", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        welcomeLabel.setForeground(new Color(70, 70, 70));

        JPanel changePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        changePanel.setOpaque(false);
        newNicknameField = new JTextField(10);
        changeNicknameButton = new JButton("Change");
        styleButton(changeNicknameButton);

        changePanel.add(newNicknameField);
        changePanel.add(changeNicknameButton);

        headerPanel.add(welcomeLabel);
        headerPanel.add(changePanel);

        cardPanel.add(headerPanel, BorderLayout.NORTH);

        // Contact lists (connected and disconnected users)
        listModel = new DefaultListModel<>();
        // Create a styled list for online contacts (true = connected)
        contactListUI = createStyledList(listModel, true);

        disconnectedModel = new DefaultListModel<>();
        // Create a styled list for offline contacts (false = disconnected)
        disconnectedListUI = createStyledList(disconnectedModel, false);

        // Transparent scroll panes
        JScrollPane scrollConnected = new JScrollPane(contactListUI);
        styleScrollPane(scrollConnected, "Connected classmates");

        JScrollPane scrollDisconnected = new JScrollPane(disconnectedListUI);
        styleScrollPane(scrollDisconnected, "Disconnected classmates");

        // Transparent split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollConnected, scrollDisconnected);
        splitPane.setOpaque(false);
        splitPane.setBorder(null);
        splitPane.setDividerSize(5);
        splitPane.setResizeWeight(0.5);

        // Make the split pane divider transparent
        splitPane.setBackground(new Color(0,0,0,0));

        cardPanel.add(splitPane, BorderLayout.CENTER);

        backgroundPanel.add(cardPanel);
        this.setContentPane(backgroundPanel);
        this.setVisible(true);
    }

    /**
     * Creates a JList with a custom cell renderer for Contacts.
     *
     * @param model    The data model for the list.
     * @param isOnline Flag indicating if the list represents online users (affects styling).
     * @return A configured JList instance.
     */
    private JList<Contact> createStyledList(DefaultListModel<Contact> model, boolean isOnline) {
        JList<Contact> list = new JList<>(model);
        // Transparent to show the card background
        list.setOpaque(false);
        list.setBackground(new Color(0,0,0,0));

        // Define a custom renderer to display avatars and specific colors
        list.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setOpaque(isSelected);
                if (isSelected) {
                    // Custom selection color (Pale Lavender Blush)
                    label.setBackground(new Color(255, 240, 245));
                    label.setForeground(Color.BLACK);
                }

                if (value instanceof Contact) {
                    Contact c = (Contact) value;
                    label.setText(c.getNickname());
                    // Generate dynamic avatar based on nickname
                    label.setIcon(AvatarGenerator.createAvatar(c.getNickname(), 30));
                    label.setIconTextGap(15);
                    label.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

                    if (!isOnline) {
                        label.setForeground(Color.GRAY);
                    }
                }
                return label;
            }
        });
        return list;
    }

    /**
     * Applies custom styling to a JScrollPane.
     *
     * @param scroll The scroll pane to style.
     * @param title  The title to display in the border.
     */
    private void styleScrollPane(JScrollPane scroll, String title) {
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        Color borderColor = new Color(190, 190, 210);
        Color titleColor = new Color(160, 82, 110);

        scroll.setBorder(BorderFactory.createTitledBorder( BorderFactory.createLineBorder(borderColor),
                title, 0, 0, new Font("Segoe UI", Font.BOLD, 12), titleColor ));
    }

    /**
     * Applies custom visual styling to a button.
     *
     * @param btn The button to style.
     */
    private void styleButton(JButton btn) {
        btn.setBackground(new Color(214, 122, 145));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
    }

    /**
     * Gets the text entered in the new nickname field.
     * @return The text content of the field.
     */
    public String getNewNicknameText() { return newNicknameField.getText(); }

    /**
     * Gets the UI component for the connected contact list.
     * @return The JList component.
     */
    public JList<Contact> getContactListUI() { return contactListUI; }

    /**
     * Adds a listener for the nickname change action.
     * @param l The ActionListener to add.
     */
    public void addChangeNicknameListener(ActionListener l) {
        changeNicknameButton.addActionListener(l);
        newNicknameField.addActionListener(l);
    }

    /**
     * Updates the welcome message and internal nickname state.
     * @param n The new nickname to display.
     */
    public void updateWelcomeMessage(String n) {
        this.nickname = n;
        this.welcomeLabel.setText("Hello " + n + " !");
        this.newNicknameField.setText("");
    }

    /**
     * Adds a contact to the connected list if not already present.
     * @param c The contact to add.
     */
    public void addContactToList(Contact c) { if (!listModel.contains(c)) listModel.addElement(c); }

    /**
     * Removes a contact from the connected list.
     * @param c The contact to remove.
     */
    public void removeContactFromList(Contact c) { listModel.removeElement(c); }

    /**
     * Clears all contacts from the connected list.
     */
    public void clearList() { listModel.clear(); }

    /**
     * Adds a mouse listener to the connected contact list.
     * @param l The MouseAdapter to add.
     */
    public void addContactListListener(MouseAdapter l) { contactListUI.addMouseListener(l); }

    /**
     * Adds a contact to the disconnected list if not already present.
     * @param c The contact to add.
     */
    public void addDisconnectedContact(Contact c) { if (!disconnectedModel.contains(c)) disconnectedModel.addElement(c); }

    /**
     * Removes a contact from the disconnected list.
     * @param c The contact to remove.
     */
    public void removeDisconnectedContact(Contact c) { disconnectedModel.removeElement(c); }

    /**
     * Removes a disconnected contact by its IP address.
     * @param ip The IP address of the contact to remove.
     */
    public void removeDisconnectedContactByIp(String ip) {
        for (int i = 0; i < disconnectedModel.getSize(); i++) {
            if (disconnectedModel.get(i).getIpAddress().equals(ip)) {
                disconnectedModel.remove(i);
                return;
            }
        }
    }

    /**
     * Adds a mouse listener to the disconnected contact list.
     * @param l The MouseAdapter to add.
     */
    public void addDisconnectedListListener(MouseAdapter l) { disconnectedListUI.addMouseListener(l); }
}


