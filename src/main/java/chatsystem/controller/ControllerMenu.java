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

public class ControllerMenu implements ContactList.Observer {

    private ViewMenu viewMenu;
    private ContactList model;
    private String nickname ;

    public ControllerMenu(ViewMenu view, ContactList model, String nickname) {
        this.viewMenu = view;
        this.model = model;
        this.nickname = nickname ;

        // Subscribe to model changes (ContactList)
        this.model.addObserver(this);

        // Initialize view with already existing contacts
        for (Contact contact : model.getContactList()) {
            view.addContactToList(contact);
        }

        // Add mouse listener to observer list
        this.viewMenu.addContactListListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                JList list = (JList) event.getSource();
                // Double-click necessary to open chat session
                if (event.getClickCount() == 2) {
                    int index = list.locationToIndex(event.getPoint());
                    if (index >= 0) {
                        Contact selectedContact = (Contact) list.getModel().getElementAt(index);
                        openChatSession(selectedContact, false);
                    }
                }
            }
        });

        this.viewMenu.addDisconnectedListListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                JList list = (JList) event.getSource() ;
                if(event.getClickCount() == 2) {
                    int index = list.locationToIndex(event.getPoint()) ;

                    if (index >= 0) {
                        Contact selectedContact = (Contact) list.getModel().getElementAt(index) ;
                        // Read-only mode
                        openChatSession(selectedContact, true) ;
                    }
                }
            }
        });

        this.viewMenu.addChangeNicknameListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent actionEvent) {
                String newPseudo = viewMenu.getNewNicknameText().trim() ;
                // Basic check
                if(newPseudo.isEmpty() || newPseudo.equals(nickname)) {
                    return ;
                }

                // Local check
                if(model.hasNickname(newPseudo)) {
                    JOptionPane.showMessageDialog(viewMenu, "Nickname " + newPseudo + " is already taken", "Error", JOptionPane.ERROR_MESSAGE) ;
                } else {
                    performNicknameChange(newPseudo) ;
                }
            }
        });

        this.viewMenu.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                try {
                    System.out.println("[CONTROLLER MENU] Closing application...") ;

                    // Send de connection message to everybody
                    UDPClient.broadcastAll("#QUIT#", 1652) ;

                    String myIp = NetworkUtils.getMyLanIP();
                    DatabaseManager.getInstance().setContactOffline(myIp);

                } catch (Exception exc) {
                    System.out.println("[CONTROLLER MENU] Error while closing chatsystem " + exc.getMessage()) ;
                }
            }
        });

        try {
            String myIp = NetworkUtils.getMyLanIP() ;
            Contact me = new Contact(nickname, myIp);

            // On s'assure qu'on est bien dans la BDD
            DatabaseManager.getInstance().upsertContact(me);

        } catch (Exception e) {
            System.err.println("Impossible de récupérer mon IP : " + e.getMessage());
        }
    }

    private void performNicknameChange(String newPseudo) {
        try {
            // Notify network (broadcast)
            UDPClient.broadcastAll("#CHANGE#" + newPseudo, 1652) ;

            // Local update
            System.out.println("[CONTROLLER MENU] Changing local nickname to " + newPseudo) ;
            this.nickname = newPseudo ;
            viewMenu.updateWelcomeMessage(newPseudo) ;
        } catch (Exception e) {
            System.out.println("[CONTROLLER MENU] Could not perform nickname change " + e.getMessage()) ;
            JOptionPane.showMessageDialog(viewMenu, "Error while trying to change nickname") ;
        }
    }

    // Method called when user double-clicks on contact
    private void openChatSession(Contact contact, boolean isReadOnly) {
        try {
            System.out.println("[CONTROLLER MENU] Opening chat with " + contact.getNickname()) ;

            // Create contact "me"
            String myIp = InetAddress.getLocalHost().getHostAddress() ;
            Contact me = new Contact(this.nickname, myIp) ;

            // Create window
            ViewChat chatWindow ;

            // Check if a window already exists
            if (ViewManager.openViews.containsKey(contact.getIpAddress())) {
                chatWindow = ViewManager.openViews.get(contact.getIpAddress()) ;
                chatWindow.setVisible(true) ;
                if (!isReadOnly) chatWindow.enableInput();
            } else {
                chatWindow = new ViewChat(contact, me) ;
                ViewManager.openViews.put(contact.getIpAddress(), chatWindow) ;
            }

            // Create controller (launch TCP session with TCP client)
            new ControllerChat(contact, chatWindow, isReadOnly) ;

            //JOptionPane.showMessageDialog(viewMenu, "Opening chat with " + contact.getNickname()) ;

        } catch (Exception e) {
            System.out.println("[CONTROLLER MENU] " + e.getMessage()) ;
        }
    }

    /* --- Implement ContactList.Observer --- */

    // à compléter
    @Override
    public void handleNewContact(Contact contact) {
        // Use invokelater for thread safety, as Swing is not thread safe and handleNewContact comes from thread UDP
        SwingUtilities.invokeLater(() -> {
            // If someone reconnects, they are removed from the disconnected users list
            viewMenu.removeDisconnectedContactByIp(contact.getIpAddress()); ;
            // And added to the connected users list
            viewMenu.addContactToList(contact);
        });
    }

    // à compléter
    @Override
    public void handleNicknameChanged(Contact contact, String previousNickname) {
        SwingUtilities.invokeLater(() -> {
            // Repaint list to update name
            // viewMenu.repaint() ;
            viewMenu.getContactListUI().updateUI() ;
        });
    }


    @Override
    public void handleContactRemoved(Contact contact) {
        SwingUtilities.invokeLater(() -> {
            viewMenu.removeContactFromList(contact);
            viewMenu.addDisconnectedContact(contact) ;
        });
    }


}
