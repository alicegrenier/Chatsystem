package chatsystem.controller;

import chatsystem.contacts.Contact;
import chatsystem.contacts.ContactList;
import chatsystem.network.UDPClient;
import chatsystem.ui.ViewChat;
import chatsystem.ui.ViewManager;
import chatsystem.ui.ViewMenu;
import chatsystem.util.database.DatabaseManager;
import chatsystem.network.NetworkUtils ;

import javax.swing.*;
import java.awt.event.*;
import java.net.InetAddress;
import java.util.List;

/**
 * Controller class for the Main Menu window.
 * <p>
 * This class manages the interactions between the {@link ViewMenu} (GUI) and the
 * {@link ContactList} (Model). It handles loading contacts from the database,
 * processing nickname changes, opening chat sessions, and reacting to network events
 * via the Observer pattern.
 * </p>
 */
public class ControllerMenu implements ContactList.Observer {

    /** The UI component representing the main menu. */
    private ViewMenu viewMenu;
    /** The data model containing the list of contacts. */
    private ContactList model;
    /** The current nickname of the local user. */
    private String nickname ;

    /**
     * Constructs the menu controller and initializes event listeners and data loading.
     *
     * @param view     The ViewMenu instance to control.
     * @param model    The ContactList model to observe.
     * @param nickname The initial nickname of the user.
     */
    public ControllerMenu(ViewMenu view, ContactList model, String nickname) {
        this.viewMenu = view;
        this.model = model;
        this.nickname = nickname ;

        // Subscribe to model changes (ContactList) to update the UI automatically
        this.model.addObserver(this);

        // Retrieve local LAN IP to filter out own data from the database
        String myIp = NetworkUtils.getMyLanIP() ;

        // --- INITIAL LOADING ---
        // Load known contacts from the SQLite database into the model (offline by default)
        List<Contact> dbContacts = DatabaseManager.getInstance().getAllKnownContacts();
        for (Contact c : dbContacts) {
            // Prevent adding the local user (previous session ghost) to the contact list
            if(c.getIpAddress().equals(myIp)) {
                continue ;
            }
            model.loadFromDB(c);
        }

        // Populate the view lists (Connected vs Disconnected) based on the model state
        for (Contact contact : model.getContactList()) {
            if (contact.isOnline()) {
                viewMenu.addContactToList(contact);
            } else {
                viewMenu.addDisconnectedContact(contact);
            }
        }

        // --- EVENT LISTENERS ---

        // Double-click on CONNECTED list -> Open active chat session
        this.viewMenu.addContactListListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                JList list = (JList) event.getSource();
                if (event.getClickCount() == 2) {
                    int index = list.locationToIndex(event.getPoint());
                    if (index >= 0) {
                        Contact selectedContact = (Contact) list.getModel().getElementAt(index);
                        openChatSession(selectedContact, false); // False = Active mode
                    }
                }
            }
        });

        // Double-click on DISCONNECTED list -> Open read-only chat session (History)
        this.viewMenu.addDisconnectedListListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                JList list = (JList) event.getSource() ;
                if(event.getClickCount() == 2) {
                    int index = list.locationToIndex(event.getPoint()) ;
                    if (index >= 0) {
                        Contact selectedContact = (Contact) list.getModel().getElementAt(index) ;
                        openChatSession(selectedContact, true) ; // True = Read-only mode
                    }
                }
            }
        });

        // Nickname change request
        this.viewMenu.addChangeNicknameListener(e -> {
            String newPseudo = viewMenu.getNewNicknameText().trim();
            // Validate input: not empty and different from current
            if (!newPseudo.isEmpty() && !newPseudo.equals(this.nickname)) {
                // Check if nickname exists locally among connected users
                if (model.hasNickname(newPseudo)) {
                    JOptionPane.showMessageDialog(viewMenu, "Nickname taken");
                } else {
                    performNicknameChange(newPseudo);
                }
            }
        });

        // Window closing event -> Broadcast QUIT and save offline state
        this.viewMenu.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                try {
                    // Notify everyone on the network that we are leaving
                    UDPClient.broadcastAll("#QUIT#", 1652) ;
                    // Update own status in local database
                    String myIp = NetworkUtils.getMyLanIP();
                    DatabaseManager.getInstance().setContactOffline(myIp);

                } catch (Exception exc) {
                    System.out.println("[CONTROLLER MENU] Error while closing Chatsystem " + exc.getMessage()) ;
                }
            }
        });

        // Save current user session in DB to persist nickname for next startup
        try {
            Contact me = new Contact(nickname, myIp);
            DatabaseManager.getInstance().upsertContact(me);
        }
        catch (Exception e) {
            System.out.println("[CONTROLLER MENU] Unable to retrieve IP " + e.getMessage());
        }
    }

    /**
     * Executes the logic to change the local user's nickname.
     * <p>
     * It broadcasts the change to the network, updates the local UI, the database,
     * and informs the {@link chatsystem.controller.UDPServerController} to handle future responses.
     * </p>
     *
     * @param newPseudo The new validated nickname.
     */
    private void performNicknameChange(String newPseudo) {
        try {
            // Broadcast the change to the network (Type 2 message)
            UDPClient.broadcastAll("#CHANGE#" + newPseudo, 1652);
            // Local update
            this.nickname = newPseudo;
            viewMenu.updateWelcomeMessage(newPseudo);
            // Database update
            Contact me = new Contact(newPseudo, NetworkUtils.getMyLanIP());
            DatabaseManager.getInstance().upsertContact(me);

            // Update the UDP Controller
            // Ensures that if a new user broadcasts "Login", we reply with the NEW nickname.
            if(ViewManager.udpController != null) {
                ViewManager.udpController.setMyNickname(newPseudo) ;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(viewMenu, "Error changing nickname");
        }
    }

    /**
     * Opens a chat window for a specific contact.
     * <p>
     * If a window already exists, it brings it to the front. Otherwise, it creates a new one.
     * </p>
     *
     * @param contact    The remote user to chat with.
     * @param isReadOnly Whether the chat should allow typing (False) or just show history (True).
     */
    private void openChatSession(Contact contact, boolean isReadOnly) {
        try {
            // Create contact "me"
            String myIp = InetAddress.getLocalHost().getHostAddress() ;
            Contact me = new Contact(this.nickname, myIp) ;
            // Create window
            ViewChat chatWindow ;

            // Check if the view is already open in the ViewManager registry
            if (ViewManager.openViews.containsKey(contact.getIpAddress())) {
                chatWindow = ViewManager.openViews.get(contact.getIpAddress()) ;
                chatWindow.setVisible(true) ;
                // If switching from read-only to active (e.g., user reconnected)
                if (!isReadOnly) chatWindow.enableInput();
            } else {
                // Create a new view and register it
                chatWindow = new ViewChat(contact, me) ;
                ViewManager.openViews.put(contact.getIpAddress(), chatWindow) ;
            }

            // Initialize the chat controller (Handles TCP session logic)
            new ControllerChat(contact, chatWindow, isReadOnly) ;

        } catch (Exception e) {
            System.out.println("[CONTROLLER MENU] " + e.getMessage()) ;
        }
    }

    // --- Observer Methods (Updates from Network/Model) ---

    /**
     * Called when a new contact comes online.
     *
     * @param contact The new contact.
     */
    @Override
    public void handleNewContact(Contact contact) {
        // Swing operations must be run on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            viewMenu.removeDisconnectedContactByIp(contact.getIpAddress());
            viewMenu.addContactToList(contact);
            // Force repaint to ensure UI consistency
            viewMenu.getContactListUI().repaint();
        });
    }

    /**
     * Called when a contact goes offline.
     *
     * @param contact The removed contact.
     */
    @Override
    public void handleContactRemoved(Contact contact) {
        SwingUtilities.invokeLater(() -> {
            viewMenu.removeContactFromList(contact);
            viewMenu.addDisconnectedContact(contact);
        });
    }

    /**
     * Called when a contact changes their nickname.
     *
     * @param contact          The updated contact.
     * @param previousNickname The old nickname (unused in UI logic but available).
     */
    @Override public void handleNicknameChanged(Contact contact, String previousNickname) {
        SwingUtilities.invokeLater(() -> {
            viewMenu.getContactListUI().repaint();
            viewMenu.repaint();
        });
    }



}
