package chatsystem.ui;

import chatsystem.contacts.Contact;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.net.InetAddress;

public class ViewChat extends JFrame {

    private Contact contact ;

    private Contact me ;

    private JPanel bottomPanel ;

    // private JLabel chatLabel ;

    private JButton sendButton ;

    private JTextArea historyArea ;

    private JTextArea messageField ;

    private JScrollPane scrollPane ;

    public ViewChat(Contact contact, Contact me) {
        super("Chat with " + contact.getNickname()) ;

        // Set up the window
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE) ;
        // Define initial window size
        this.setSize(500, 500) ;
        // Center window on screen
        this.setLocationRelativeTo(null) ;
        // Main layout
        this.setLayout(new BorderLayout()) ;

        // Defining colors
        Color primaryColor = new Color(79, 70, 229) ; // indigo
        Color backgroundColor = new Color(245, 247, 250) ; // soft grey
        Color white = Color.WHITE ;
        Font mainFont = new Font("Segoe UI", Font.PLAIN, 14) ;

        this.contact = contact ;
        this.me = me;

        // Chat history
        historyArea = new JTextArea() ;
        // User cannot modify chat history
        historyArea.setEditable(false) ;
        // Automatic return to the line
        historyArea.setLineWrap(true) ;
        historyArea.setWrapStyleWord(true) ;
        historyArea.setFont(mainFont) ;
        historyArea.setBackground(white) ;
        historyArea.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15)) ;

        // Add scroll feature for chat history
        scrollPane = new JScrollPane(historyArea) ;
        scrollPane.setBorder(null) ;
        this.add(scrollPane, BorderLayout.CENTER) ;

        // Create panel to organize message writing area
        bottomPanel = new JPanel(new BorderLayout(10, 0)) ;
        bottomPanel.setBackground(backgroundColor) ;
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15)) ;

        // Field to write message
        messageField = new JTextArea(3, 1) ;
        messageField.setFont(mainFont) ;
        // Activate return to line
        messageField.setLineWrap(true) ;
        messageField.setWrapStyleWord(true) ; // cuts between words
        messageField.setBorder(BorderFactory.createCompoundBorder
                (BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                        BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        // Scroll pane for text writing
        JScrollPane inputScroll = new JScrollPane(messageField) ;
        inputScroll.setBorder(null) ;
        // Send button
        sendButton = new JButton("send") ;
        sendButton.setFont(new Font("Segoe UI", Font.BOLD, 14)) ;
        sendButton.setForeground(white) ;
        sendButton.setBackground(primaryColor) ;
        sendButton.setOpaque(true) ;
        sendButton.setBorderPainted(false) ;
        sendButton.setFocusPainted(false) ;
        sendButton.setCursor(new Cursor(Cursor.HAND_CURSOR)) ;
        sendButton.setPreferredSize(new Dimension(100, 0)) ;

        bottomPanel.add(inputScroll, BorderLayout.CENTER) ;
        bottomPanel.add(sendButton, BorderLayout.EAST) ;
        this.add(bottomPanel, BorderLayout.SOUTH) ;

        this.setVisible(true) ;
        messageField.requestFocusInWindow() ;
    }

    // Retrieve text written by user
    public String getMessageText() {
        return messageField.getText() ;
    }

    // Empty text field
    public void clearMessageField() {
        messageField.setText("");
    }

    public void setChatTitle(String title) {
        this.setTitle(title) ;
    }

    // Display message in history area
    public void displayMessage(String senderName, String message, String timestamp) {
        // Displaying format [HH:mm:ss]
        String timePart = timestamp ;
        if(timestamp != null && timestamp.length() > 16) {
            // if full format SQL, keep only hour for fast display
            timePart = timestamp ;
        } else if (timestamp == null) {
            // if instant message, take local time
            timePart = java.time.LocalTime.now().withNano(0).toString() ;
        }

        historyArea.append("[" + timePart + "] " + senderName + " \n" + message + "\n\n");
        // Automatic bottom scroll
        historyArea.setCaretPosition(historyArea.getDocument().getLength());
    }

    // Link controller to send button and "entry"
    public void addSendListener(ActionListener listener) {
        sendButton.addActionListener(listener);
    }

    // Read-only mode
    public void disableInput() {
        messageField.setEditable(false) ;
        messageField.setText("Your classmate is currently disconnected") ;
        sendButton.setEnabled(false) ;
    }

    // Quit read-only mode
    public void enableInput() {
        messageField.setEditable(true) ;
        sendButton.setEnabled(true) ;

        if (messageField.getText().equals("Your classmate is currently disconnected")) {
            messageField.setText("") ;
        }
    }

    // Unlink obsolete controller
    public void removeSendListener(ActionListener listener) {
        sendButton.removeActionListener(listener) ;
    }

}
