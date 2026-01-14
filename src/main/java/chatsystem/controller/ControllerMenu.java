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

        String myIp = NetworkUtils.getMyLanIP() ;

        // --- CHARGEMENT INITIAL ---
        // 1. Charger les contacts de la BDD dans le modèle (en offline)
        List<Contact> dbContacts = DatabaseManager.getInstance().getAllKnownContacts();
        for (Contact c : dbContacts) {
            if(c.getIpAddress().equals(myIp)) {
                continue ;
            }
            model.loadFromDB(c);
        }

        // Initialize view with already existing contacts
        for (Contact contact : model.getContactList()) {
            if (contact.isOnline()) {
                viewMenu.addContactToList(contact);
            } else {
                viewMenu.addDisconnectedContact(contact);
            }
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

        // Change Nickname
        this.viewMenu.addChangeNicknameListener(e -> {
            String newPseudo = viewMenu.getNewNicknameText().trim();
            if (!newPseudo.isEmpty() && !newPseudo.equals(this.nickname)) {
                if (model.hasNickname(newPseudo)) {
                    JOptionPane.showMessageDialog(viewMenu, "Nickname taken");
                } else {
                    performNicknameChange(newPseudo);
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
            // String myIp = NetworkUtils.getMyLanIP() ;
            Contact me = new Contact(nickname, myIp);

            // On s'assure qu'on est bien dans la BDD
            DatabaseManager.getInstance().upsertContact(me);

        } catch (Exception e) {
            System.err.println("Impossible de récupérer mon IP : " + e.getMessage());
        }
    }

    private void performNicknameChange(String newPseudo) {
        try {
            UDPClient.broadcastAll("#CHANGE#" + newPseudo, 1652);
            this.nickname = newPseudo;
            viewMenu.updateWelcomeMessage(newPseudo);
            Contact me = new Contact(newPseudo, NetworkUtils.getMyLanIP());
            DatabaseManager.getInstance().upsertContact(me);

            if(ViewManager.udpController != null) {
                ViewManager.udpController.setMyNickname(newPseudo) ;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(viewMenu, "Error changing nickname");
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

    @Override
    public void handleNewContact(Contact contact) {
        SwingUtilities.invokeLater(() -> {
            viewMenu.removeDisconnectedContactByIp(contact.getIpAddress()); // On l'ajoute aux connectés (la méthode gère les doublons)
            viewMenu.addContactToList(contact); // On rafraichit la liste pour être sûr (si changement de pseudo)
            viewMenu.getContactListUI().repaint();
        });
    }

    @Override
    public void handleContactRemoved(Contact contact) {
        SwingUtilities.invokeLater(() -> {
            viewMenu.removeContactFromList(contact);
            viewMenu.addDisconnectedContact(contact);
        });
    }

    @Override public void handleNicknameChanged(Contact contact, String previousNickname) {
        SwingUtilities.invokeLater(() -> {
            viewMenu.getContactListUI().repaint();
            viewMenu.repaint();
        });
    }



}
