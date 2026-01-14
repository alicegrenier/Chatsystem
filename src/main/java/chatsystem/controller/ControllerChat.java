package chatsystem.controller;

import chatsystem.contacts.Contact;
import chatsystem.contacts.ContactList;
import chatsystem.network.MessageListener;
import chatsystem.network.MessagingSession;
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
    private ContactList contactList;
    private String myIp; // for database
    private boolean isLocalClose = false;

    /**
     * Constructeur CLIENT : On initie la connexion (Clic dans le menu)
     */
    public ControllerChat(Contact contact, ViewChat view) {
        this.contact = contact;
        this.view = view;
        this.contactList = ContactList.getInstance();
        this.contactList.addObserver(this);

        initMyIp();
        loadHistory();

        this.view.addSendListener(this);

        try {
            TCPClient client = new TCPClient();
            // On se connecte au port 1652
            this.session = client.connect(contact.getIpAddress(), 1652, this);

            setupWindowClosing();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(view, "Impossible de se connecter à " + contact.getNickname());
            // Si connexion impossible, on ferme tout de suite
            ViewManager.openViews.remove(contact.getIpAddress());
            view.dispose();
        }
    }

    /**
     * Constructeur SERVEUR : On a reçu une connexion (Appel entrant)
     */
    public ControllerChat(MessagingSession session, Contact contact, ViewChat view) {
        this.contact = contact;
        this.view = view;
        this.contactList = ContactList.getInstance();
        this.contactList.addObserver(this);
        this.session = session;

        initMyIp();
        loadHistory();

        this.view.addSendListener(this);

        // On s'enregistre comme listener sur la session
        this.session.setListener(this);

        if (!this.session.isAlive()) {
            this.session.start();
        }

        setupWindowClosing();
    }

    // Constructeur Mode Read-Only (Offline)
    public ControllerChat(Contact contact, ViewChat view, boolean isReadOnly) {
        this.contact = contact;
        this.view = view;
        this.contactList = ContactList.getInstance();
        this.contactList.addObserver(this);

        initMyIp();
        loadHistory();

        if (isReadOnly) {
            // Mode Archive : Pas de réseau, juste l'historique
            view.disableInput();
            setupWindowClosing(); // Permet de fermer la fenêtre proprement
        } else {
            // Tentative de reconnexion (cas rare ici, mais géré)
            this.view.addSendListener(this);
            try {
                TCPClient client = new TCPClient();
                this.session = client.connect(contact.getIpAddress(), 1652, this);
                setupWindowClosing();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(view, "User offline, switching to history mode");
                view.disableInput();
                setupWindowClosing();
            }
        }
    }

    private void initMyIp() {
        try {
            this.myIp = InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            System.out.println("[CONTROLLER CHAT] Error while initializing ip " + e.getMessage());
        }
    }

    private void loadHistory() {
        SwingUtilities.invokeLater(() -> {
            List<String[]> history = DatabaseManager.getInstance().getHistory(myIp, contact.getIpAddress());
            for (String[] msgData : history) {
                String senderIp = msgData[0];
                String content = msgData[1];
                String date = msgData[2];

                String senderName;
                if (senderIp.equals(myIp)) {
                    senderName = "Me";
                } else {
                    senderName = contact.getNickname();
                }
                view.displayMessage(senderName, content, date);
            }
        });
    }

    @Override
    public void handleNicknameChanged(Contact contact, String previousNickname) {
        if (contact.getIpAddress().equals(this.contact.getIpAddress())) {
            SwingUtilities.invokeLater(() -> {
                view.setChatTitle("Chat with " + contact.getNickname());
                view.displayMessage("System", previousNickname + " changed their name to " + contact.getNickname(), null);
            });
        }
    }

    @Override
    public void handleNewContact(Contact contact) {}

    @Override
    public void handleContactRemoved(Contact contact) {
        // Optionnel : Si l'utilisateur quitte l'appli violemment sans fermer le TCP proprement,
        // UDP le détectera. On ferme la fenêtre ici aussi.
        if (contact.getIpAddress().equals(this.contact.getIpAddress())) {
            SwingUtilities.invokeLater(() -> {
                if (!isLocalClose) {
                    JOptionPane.showMessageDialog(view, "User disconnected (Offline).");
                    closeChatProperly();
                }
            });
        }
    }

    // Gestion de la fermeture par la croix (Local)
    private void setupWindowClosing() {
        this.view.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                isLocalClose = true;
                closeChatProperly();
            }
        });
    }

    // Méthode centrale de nettoyage
    private void closeChatProperly() {
        // 1. Retirer de la liste des vues actives pour permettre la réouverture
        ViewManager.openViews.remove(contact.getIpAddress());

        // 2. Arrêter d'observer les contacts
        contactList.removeObserver(this);

        // 3. Couper la session réseau
        if (session != null) session.closeSession();

        // 4. Détruire la fenêtre
        view.dispose();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String content = view.getMessageText();
        if (!content.trim().isEmpty()) {
            if (session != null) {
                session.sendMessage(content);
            }
            view.displayMessage("Me", content, null);
            DatabaseManager.getInstance().insertMessage(myIp, contact.getIpAddress(), content);
            view.clearMessageField();
        }
    }

    @Override
    public void onMessageReceived(String message) {
        DatabaseManager.getInstance().insertMessage(contact.getIpAddress(), myIp, message);
        SwingUtilities.invokeLater(() -> {
            view.displayMessage(contact.getNickname(), message, null);
        });
    }

    // --- C'est ici que la modification demandée opère ---
    @Override
    public void onConnectionClosed() {
        SwingUtilities.invokeLater(() -> {
            // Si ce n'est pas moi qui ai fermé (donc c'est l'autre qui a fermé ou quitté)
            if (!isLocalClose) {
                JOptionPane.showMessageDialog(view, "Chat session ended by " + contact.getNickname());
                // ON FERME AUTOMATIQUEMENT LA FENÊTRE
                closeChatProperly();
            }
        });
    }
}

