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
import java.util.List;

/**
 * Controller responsible for managing a specific chat session with a contact.
 * <p>
 * This class acts as the bridge between the Chat UI (ViewChat), the network session (MessagingSession),
 * and the persistence layer (DatabaseManager). It handles sending/receiving messages,
 * loading history, and managing the window lifecycle.
 * </p>
 */
public class ControllerChat implements MessageListener, ActionListener, ContactList.Observer {

    /** The GUI window associated with this chat session. */
    private ViewChat view;
    /** The active TCP network session (can be null in read-only mode). */
    private MessagingSession session;
    /** The remote contact this chat is targeting. */
    private Contact contact;
    /** Reference to the shared contact list to observe nickname changes or status updates. */
    private ContactList contactList;
    /** The local IP address, used for logging messages in the database. */
    private String myIp;
    /** Flag to distinguish between a user-initiated close (X button) and a remote disconnection. */
    private boolean isLocalClose = false;

    /**
     * Client Constructor: Initiates a new connection to a remote user.
     * <p>
     * Called when the user double-clicks a connected contact in the menu.
     * </p>
     *
     * @param contact The remote contact to connect to.
     * @param view    The chat window interface.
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
            // Attempt to establish a TCP connection on port 1652
            TCPClient client = new TCPClient();
            this.session = client.connect(contact.getIpAddress(), 1652, this);

            setupWindowClosing();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(view, "Connection to " + contact.getNickname() + " impossible");
            // If connection fails, cleanup immediately
            ViewManager.openViews.remove(contact.getIpAddress());
            view.dispose();
        }
    }

    /**
     * Server Constructor: Handles an incoming connection request.
     * <p>
     * Called by the ViewManager when the TCPServer accepts a new socket.
     * </p>
     *
     * @param session The already established network session.
     * @param contact The identified remote contact.
     * @param view    The chat window interface.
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

        // Register this controller as the listener for incoming network messages
        this.session.setListener(this);

        if (!this.session.isAlive()) {
            this.session.start();
        }

        setupWindowClosing();
    }

    /**
     * Read-Only / Offline Constructor.
     * <p>
     * Used when opening a chat with a disconnected user to view message history.
     * </p>
     *
     * @param contact    The offline contact.
     * @param view       The chat window interface.
     * @param isReadOnly If true, disables input fields. If false, attempts reconnection.
     */
    public ControllerChat(Contact contact, ViewChat view, boolean isReadOnly) {
        this.contact = contact;
        this.view = view;
        this.contactList = ContactList.getInstance();
        this.contactList.addObserver(this);

        initMyIp();
        loadHistory();

        if (isReadOnly) {
            // Archive mode: No network, just history visualization
            view.disableInput();
            setupWindowClosing();
        } else {
            // Attempt reconnection logic (rarely used path in current logic but kept for robustness)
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

    /**
     * Initializes the local IP address using the NetworkUtils helper.
     */
    private void initMyIp() {
        try {
            // Retrieve the real LAN IP instead of localhost
            this.myIp = NetworkUtils.getMyLanIP();
        } catch (Exception e) {
            System.out.println("[CONTROLLER CHAT] Error while initializing ip " + e.getMessage());
        }
    }

    /**
     * Loads past messages from the database and displays them in the view.
     */
    private void loadHistory() {
        // UI updates must happen on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            List<String[]> history = DatabaseManager.getInstance().getHistory(myIp, contact.getIpAddress());
            for (String[] msgData : history) {
                String senderIp = msgData[0];
                String content = msgData[1];
                String date = msgData[2];

                // Determine if the message was sent by "Me" or the contact based on IP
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

    // --- Observer Implementation (Contact Updates) ---

    @Override
    public void handleNicknameChanged(Contact contact, String previousNickname) {
        // Update the window title if the chat partner changes their name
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
        // Safety check: If the user quits the app abruptly (UDP detected offline)
        if (contact.getIpAddress().equals(this.contact.getIpAddress())) {
            SwingUtilities.invokeLater(() -> {
                if (!isLocalClose) {
                    JOptionPane.showMessageDialog(view, "User disconnected (Offline).");
                    // Close the chat automatically if the peer goes offline unexpectedly
                    // JOptionPane.showMessageDialog(view, "User disconnected (Offline).");
                    closeChatProperly();
                }
            });
        }
    }

    /**
     * Attaches a window listener to handle the user closing the window via the X button.
     */
    private void setupWindowClosing() {
        this.view.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                // Mark as local closure to prevent "connection closed" popups
                isLocalClose = true;
                closeChatProperly();
            }
        });
    }

    /**
     * Performs a clean shutdown of the chat session.
     * <p>
     * Deregisters the view, removes observers, closes the TCP socket, and disposes the frame.
     * </p>
     */
    private void closeChatProperly() {
        // Remove from ViewManager to allow re-opening later
        ViewManager.openViews.remove(contact.getIpAddress());
        // Stop observing contact updates
        contactList.removeObserver(this);
        // Terminate the network session
        if (session != null) session.closeSession();
        // Destroy the UI window
        view.dispose();
    }

    /**
     * Handles the "Send" button action.
     *
     * @param e The action event.
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        String content = view.getMessageText();
        if (!content.trim().isEmpty()) {
            // Send over network
            if (session != null) {
                session.sendMessage(content);
            }
            // Display locally
            view.displayMessage("Me", content, null);
            // Persist to DB
            DatabaseManager.getInstance().insertMessage(myIp, contact.getIpAddress(), content);
            view.clearMessageField();
        }
    }

    /**
     * Callback when a new TCP message is received from the remote user.
     *
     * @param message The received text content.
     */
    @Override
    public void onMessageReceived(String message) {
        // Save to DB (Sender is Contact, Receiver is Me)
        DatabaseManager.getInstance().insertMessage(contact.getIpAddress(), myIp, message);
        // Update UI on EDT
        SwingUtilities.invokeLater(() -> {
            view.displayMessage(contact.getNickname(), message, null);
        });
    }

    /**
     * Callback when the TCP connection is broken (Remote close or error).
     */
    @Override
    public void onConnectionClosed() {
        SwingUtilities.invokeLater(() -> {
            // If the closure was not initiated locally, it means the other user left
            if (!isLocalClose) {
                // Automatically close the window to reflect the end of the session
                closeChatProperly();
            }
        });
    }
}

