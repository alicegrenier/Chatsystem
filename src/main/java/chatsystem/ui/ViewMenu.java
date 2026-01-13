package chatsystem.ui;

import chatsystem.contacts.Contact;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;

public class ViewMenu extends JFrame {

    private String nickname ;

    private static String menuWindowTitle = "ChatSystem menu";

    private JPanel panelMenu ;
    private JPanel topPanel ;
    private JPanel northContainer ;

    private JLabel welcomeLabel ;

    private JTextField newNicknameField ;

    private JButton changeNicknameButton ;

    // Contact list components for connected users
    private JList<Contact> contactListUI ;
    private DefaultListModel<Contact> listModel ;

    // Contact list components for disconnected users
    private JList<Contact> disconnectedListUI ;
    private DefaultListModel<Contact> disconnectedModel ;

    public ViewMenu(String nickname) {
        super(menuWindowTitle) ;
        this.nickname = nickname ;

        // Create and set up the window.
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE) ;
        this.setSize(400, 300) ;
        this.setLocationRelativeTo(null) ;

        // Creating panel to organize components
        panelMenu = new JPanel(new BorderLayout()) ;
        panelMenu.setBackground(Color.WHITE) ;
        this.add(panelMenu) ;

        // Add welcoming message
        welcomeLabel = new JLabel("Welcome " + nickname + " !", SwingConstants.CENTER) ;
        welcomeLabel.setFont(new Font("Serif", Font.BOLD, 24)) ;
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)) ;
        welcomeLabel.setOpaque(true);
        welcomeLabel.setBackground(new Color(79, 70, 229));
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        panelMenu.add(welcomeLabel, BorderLayout.EAST) ;

        // Pseudo changing area
        topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT)) ;
        topPanel.add(new JLabel("New nickname")) ;
        newNicknameField = new JTextField(10) ;
        topPanel.add(newNicknameField) ;
        changeNicknameButton = new JButton("Change") ;
        topPanel.add(changeNicknameButton) ;
        // Add this panel to NORTH area
        northContainer = new JPanel(new GridLayout(2, 1)) ;
        northContainer.add(welcomeLabel) ;
        northContainer.add(topPanel) ;

        panelMenu.add(northContainer, BorderLayout.NORTH) ;

        // Add connected users contact list
        listModel = new DefaultListModel<>() ;
        contactListUI = new JList<>(listModel) ;

        // Custom Renderer to display only pseudo
        contactListUI.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {

                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus) ;

                if (value instanceof Contact) {
                    Contact c = (Contact) value ;
                    // Display pseudo only
                    label.setText(c.getNickname());
                    // Add avatar
                    label.setIcon(AvatarGenerator.createAvatar(c.getNickname(), 30)) ;
                    label.setIconTextGap(15) ; // space between icon and text

                    // Padding to space names and make list more reader-friendly
                    label.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                }
                return label;
            }
        });

        // Add scrollpane in case there are many contacts connected
        JScrollPane connectedScroll = new JScrollPane(contactListUI) ;
        connectedScroll.setBorder(BorderFactory.createTitledBorder("Connected classmates")) ;

        // Add disconnected users contact list
        disconnectedModel = new DefaultListModel<>() ;
        disconnectedListUI = new JList<>(disconnectedModel) ;

        // Custom Renderer to display only pseudo and make them grey
        disconnectedListUI.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {

                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus) ;

                if (value instanceof Contact) {
                    Contact c = (Contact) value ;
                    // Display pseudo only
                    label.setText(((Contact) value).getNickname());
                    label.setForeground(Color.GRAY) ;
                    label.setEnabled(false) ;
                    // Add avatar
                    label.setIcon(AvatarGenerator.createAvatar(c.getNickname(), 30)) ;
                    label.setIconTextGap(15) ; // space between icon and text

                    // Padding to space names and make list more reader-friendly
                    label.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                }
                return this;
            }
        });

        // Add scrollpane in case there are many contacts connected
        JScrollPane disconnectedScroll = new JScrollPane(disconnectedListUI) ;
        disconnectedScroll.setBorder(BorderFactory.createTitledBorder("Disconnected classmates")) ;

        connectedScroll.setMinimumSize(new Dimension(150, 100)) ;
        disconnectedScroll.setMinimumSize(new Dimension(150, 100)) ;

        // Split lists
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, connectedScroll, disconnectedScroll) ;
        splitPane.setResizeWeight(0.5);
        splitPane.setPreferredSize(new Dimension(400, 100)) ;

        panelMenu.add(splitPane, BorderLayout.CENTER) ;

        // Make window visible
        this.setVisible(true) ;

        splitPane.setDividerLocation(150) ;
    }

    // Getters for controller
    public String getNewNicknameText() {
        return newNicknameField.getText() ;
    }

    public JList<Contact> getContactListUI() {
        return this.contactListUI ;
    }
    public void addChangeNicknameListener(ActionListener listener) {
        changeNicknameButton.addActionListener(listener) ;
        newNicknameField.addActionListener(listener);
    }

    // Update welcome label locally
    public void updateWelcomeMessage(String newNickname) {
        this.nickname = newNickname ;
        this.welcomeLabel.setText("Welcome " + newNickname + " !") ;
        this.newNicknameField.setText("") ;
    }

    // Methods to manipulate connected users contact list from controller

    public void addContactToList(Contact contact) {
        if (!listModel.contains(contact)) {
            listModel.addElement(contact);
        }
    }

    public void removeContactFromList(Contact contact) {
        listModel.removeElement(contact);
    }

    // Method to empty the list
    public void clearList() {
        listModel.clear();
    }

    // Method to add mouse listener (Controller)
    public void addContactListListener(MouseAdapter listener) {
        contactListUI.addMouseListener(listener);
    }

    // Methods to manipulate disconnected users contact list

    public void addDisconnectedContact(Contact contact) {
        if (!disconnectedModel.contains(contact)) {
            disconnectedModel.addElement(contact) ;
        }
    }

    public void removeDisconnectedContact(Contact contact) {
        disconnectedModel.removeElement(contact) ;
    }

    public void removeDisconnectedContactByIp(String ipAddress) {
        for (int i = 0 ; i < disconnectedModel.getSize() ; i++) {
            Contact c = disconnectedModel.get(i) ;
            if (c.getIpAddress().equals(ipAddress)) {
                disconnectedModel.remove(i) ;
                return ;
            }
        }
    }

    public void addDisconnectedListListener(MouseAdapter listener) {
        disconnectedListUI.addMouseListener(listener) ;
    }

}
