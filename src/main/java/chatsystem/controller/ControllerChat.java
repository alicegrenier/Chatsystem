package chatsystem.controller;

import chatsystem.contacts.Contact;
import chatsystem.contacts.ContactList;
import chatsystem.network.MessageListener;
import chatsystem.network.MessagingSession;
import chatsystem.network.NetworkUtils;
import chatsystem.network.TCPClient;
import chatsystem.ui.ViewChat;
import chatsystem.ui.ViewManager;
import chatsystem.util.database.DatabaseManager;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.net.InetAddress;
import java.util.List;

public class ControllerChat implements MessageListener, ActionListener, ContactList.Observer {

    private ViewChat view;
    private MessagingSession session;
    private Contact contact; // L'interlocuteur
    private ContactList contactList ;
    private String myIp ; // for database
    private boolean isLocalClose = false ;

    /**
     * Constructeur CLIENT : On initie la connexion (Clic dans le menu)
     */
    public ControllerChat(Contact contact, ViewChat view) {
        this.contact = contact;
        this.view = view;
        this.contactList = ContactList.getInstance() ;
        this.contactList.addObserver(this) ;

        initMyIp() ;
        loadHistory() ;

        this.view.addSendListener(this) ;

        try {
            // On utilise votre TCPClient pour se connecter
            TCPClient client = new TCPClient();
            // On se connecte au port 1652 (le même que celui du serveur)
            this.session = client.connect(contact.getIpAddress(), 1652, this);

            setupWindowClosing();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(view, "Impossible de se connecter à " + contact.getNickname());
            view.dispose();
        }
    }

    /**
     * Constructeur SERVEUR : On a reçu une connexion (Appel entrant)
     */
    public ControllerChat(MessagingSession session, Contact contact, ViewChat view) {
        this.contact = contact;
        this.view = view;
        this.contactList = ContactList.getInstance() ;
        this.contactList.addObserver(this) ;
        this.session = session;

        initMyIp() ;
        loadHistory() ;

        this.view.addSendListener(this) ;

        // On s'enregistre comme listener sur la session existante créée par TCPServer
        this.session.setListener(this);

        // Si le thread de la session n'est pas lancé, on le lance
        if (!this.session.isAlive()) {
            this.session.start();
        }

        setupWindowClosing();
    }

    // New constructor for offline mode
    public ControllerChat(Contact contact, ViewChat view, boolean isReadOnly) {
        this.contact = contact;
        this.view = view;
        this.contactList = ContactList.getInstance() ;
        this.contactList.addObserver(this) ;

        initMyIp();
        loadHistory();

        if(isReadOnly) {
            view.disableInput();
            setupWindowClosing();

        } else {
            this.view.addSendListener(this);

            try {
                TCPClient client = new TCPClient();
                this.session = client.connect(contact.getIpAddress(), 1652, this) ;
                setupWindowClosing();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(view, "User offline, switching to history mode");
                view.disableInput();
                setupWindowClosing();
            }
        }
    }

    // Retrieve local IP for database
    private void initMyIp() {
        try {
            this.myIp = NetworkUtils.getMyLanIP();
        } catch (Exception e) {
            System.out.println("[CONTROLLER CHAT] Error while initializing ip " + e.getMessage()) ;
        }
    }

    // Method to load message history
    private void loadHistory() {
        SwingUtilities.invokeLater(() -> {
            // Retrieve raw messages from DB
            List<String[]> history = DatabaseManager.getInstance().getHistory(myIp, contact.getIpAddress()) ;

            for (String[] msgData : history) {
                String senderIp = msgData[0] ;
                String content = msgData[1] ;
                String date = msgData[2] ;

                String senderName ;
                if (senderIp.equals(myIp)) {
                    senderName = "Me" ;
                } else {
                    senderName = contact.getNickname() ;
                }
                view.displayMessage(senderName, content, date) ;
            }
        });
    }

    @Override
    public void handleNicknameChanged(Contact contact, String previousNickname) {
        if (contact.getIpAddress().equals(this.contact.getIpAddress())) {
            SwingUtilities.invokeLater(() -> {
                view.setChatTitle("Chat with " + contact.getNickname()) ;
                view.displayMessage("System", previousNickname + " changed their name to " + contact.getNickname(), null);
            });
        }
    }

    @Override
    public void handleNewContact(Contact contact) {}

    @Override
    public void handleContactRemoved(Contact contact) {
        if (contact.getIpAddress().equals(this.contact.getIpAddress())) {
            SwingUtilities.invokeLater(() -> {
                view.displayMessage("System", "Your friend left the chat", null);
                view.disableInput();
                if (session != null) session.closeSession();
            });
        }
    }

    // Gérer la fermeture propre de la session quand on ferme la fenêtre
    private void setupWindowClosing() {
        this.view.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {

                // I am the one to close the window
                isLocalClose = true ;

                // Remove my view from active views list
                ViewManager.openViews.remove(contact.getIpAddress()) ;

                if (session != null) session.closeSession();
                contactList.removeObserver(ControllerChat.this) ;

                // Destroy my window
                view.dispose() ;
            }
        });
    }

    // --- Action : L'utilisateur clique sur "Send" ---
    @Override
    public void actionPerformed(ActionEvent e) {
        String content = view.getMessageText();
        if (!content.trim().isEmpty()) {
            // Envoyer le message sur le réseau
            session.sendMessage(content);
            // L'afficher localement (Moi)
            view.displayMessage("Me", content, null);
            // Save in DB
            DatabaseManager.getInstance().insertMessage(myIp, contact.getIpAddress(), content) ;
            // Vider le champ
            view.clearMessageField();
        }
    }

    // --- Réseau : Un message est reçu (TCP) ---
    @Override
    public void onMessageReceived(String message) {
        // Save in DB, here sender is distant contact
        DatabaseManager.getInstance().insertMessage(contact.getIpAddress(), myIp, message) ;
        // Swing n'est pas thread-safe, il faut utiliser invokeLater pour toucher à l'UI
        SwingUtilities.invokeLater(() -> {
            view.displayMessage(contact.getNickname(), message, null) ;
        });
    }

    @Override
    public void onConnectionClosed() {
        SwingUtilities.invokeLater(() -> {

            // If I am not the one who closed the window -> read-only mode
            if(!isLocalClose) {
                view.displayMessage("System", "User disconnected", null);
                // Switch to read-only mode
                view.disableInput() ;
                // Unlink controller from view
                view.removeSendListener(this) ;

                // Do not dispose, window remains ope,
            } else {
                // I closed the window
                view.dispose();
            }
        });
    }
}
