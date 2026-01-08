package chatsystem.ui;

import chatsystem.contacts.Contact;

import javax.swing.*;
import java.awt.*;
import java.net.InetAddress;

public class ViewChat extends JFrame {

    private Contact sender ;

    private Contact receiver ;

    private JPanel bottomPanel ;

    // private JLabel chatLabel ;

    private JButton sendButton ;

    private JTextArea historyArea ;

    private JTextField messageField ;

    private JScrollPane scrollPane ;

    public ViewChat(Contact sender, Contact receiver) {
        super("Chat with " + sender.getNickname()) ;

        // Set up the window
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE) ;
        // Define initial window size
        this.setSize(500, 400) ;
        // Center window on screen
        this.setLocationRelativeTo(null) ;
        // Main layout
        this.setLayout(new BorderLayout()) ;

        this.sender = sender ;
        this.receiver = receiver;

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

}
