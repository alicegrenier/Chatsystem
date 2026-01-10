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

    private JTextField messageField ;

    private JScrollPane scrollPane ;

    public ViewChat(Contact contact, Contact me) {
        super("Chat with " + contact.getNickname()) ;

        // Set up the window
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE) ;
        // Define initial window size
        this.setSize(500, 400) ;
        // Center window on screen
        this.setLocationRelativeTo(null) ;
        // Main layout
        this.setLayout(new BorderLayout()) ;

        this.contact = contact ;
        this.me = me;

        // Chat history
        historyArea = new JTextArea() ;
        // User cannot modify chat history
        historyArea.setEditable(false) ;
        // Automatic return to the line
        historyArea.setLineWrap(true) ;
        historyArea.setWrapStyleWord(true) ;
        historyArea.setFont(new Font("Monospaced", Font.PLAIN, 14)) ;

        // Add scroll feature for chat history
        scrollPane = new JScrollPane(historyArea) ;
        this.add(scrollPane, BorderLayout.CENTER) ;

        // Create panel to organize message writing area
        bottomPanel = new JPanel(new BorderLayout()) ;
        // Field to write message
        messageField = new JTextField() ;
        messageField.setFont(new Font("SansSerif", Font.PLAIN, 14)) ;
        // Send button
        sendButton = new JButton("send") ;

        bottomPanel.add(messageField, BorderLayout.CENTER) ;
        bottomPanel.add(sendButton, BorderLayout.EAST) ;
        this.add(bottomPanel) ;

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
    public void displayMessage(String sender, String message) {
        historyArea.append("[" + sender + "] " + message + "\n");
        // Automatic bottom scroll
        historyArea.setCaretPosition(historyArea.getDocument().getLength());
    }

    // Link controller to send button and "entry"
    public void addSendListener(ActionListener listener) {
        sendButton.addActionListener(listener);
        messageField.addActionListener(listener);
    }

}
