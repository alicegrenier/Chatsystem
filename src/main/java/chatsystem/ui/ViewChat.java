package chatsystem.ui;

import chatsystem.contacts.Contact;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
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
    private JPanel chatPanel ;

    private JTextArea messageField ;

    private JScrollPane scrollPane ;

    public ViewChat(Contact contact, Contact me) {
        super("Chat with " + contact.getNickname()) ;

        this.contact = contact ;
        this.me = me;

        // Set up the window
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE) ;
        // Define initial window size
        this.setSize(600, 700) ;
        // Center window on screen
        this.setLocationRelativeTo(null) ;
        // Main layout
        this.setLayout(new BorderLayout()) ;

        // Defining colors
        Color primaryColor = new Color(79, 70, 229) ; // indigo
        Color backgroundColor = new Color(245, 247, 250) ; // soft grey
        Color white = Color.WHITE ;
        Font mainFont = new Font("Segoe UI", Font.PLAIN, 14) ;

        // Chat history
        chatPanel = new JPanel() ;
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS)) ;
        chatPanel.setBackground(new Color(240, 242, 245)) ;

        // Chat history
        /*historyArea = new JTextArea() ;
        // User cannot modify chat history
        historyArea.setEditable(false) ;
        // Automatic return to the line
        historyArea.setLineWrap(true) ;
        historyArea.setWrapStyleWord(true) ;
        historyArea.setFont(mainFont) ;
        historyArea.setBackground(white) ;
        historyArea.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15)) ;*/

        // Add scroll feature for chat history
        scrollPane = new JScrollPane(chatPanel) ;
        scrollPane.setBorder(null) ;
        scrollPane.getVerticalScrollBar().setUnitIncrement(16) ;
        this.add(scrollPane, BorderLayout.CENTER) ;

        // Create panel to organize message writing area
        bottomPanel = new JPanel(new BorderLayout(10, 10)) ;
        bottomPanel.setBackground(Color.WHITE) ;
        bottomPanel.setBorder(new EmptyBorder(10, 10, 10, 10)) ;

        // Field to write message
        messageField = new JTextArea(3, 1) ;
        messageField.setFont(mainFont) ;
        // Activate return to line
        messageField.setLineWrap(true) ;
        messageField.setWrapStyleWord(true) ; // cuts between words
        messageField.setFont(new Font("Segoe UI", Font.PLAIN, 14)) ;
        messageField.setBorder(BorderFactory.createCompoundBorder
                (BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                        BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        // Scroll pane for text writing
        JScrollPane inputScroll = new JScrollPane(messageField) ;
        inputScroll.setBorder(null) ;
        // Send button
        sendButton = new JButton("send") ;
        sendButton.setFont(new Font("Segoe UI", Font.BOLD, 14)) ;
        sendButton.setForeground(white) ;
        sendButton.setBackground(new Color(0, 132, 255)) ;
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
        boolean isMe = senderName.equals("Me") || senderName.equals(me.getNickname()) ;

        // Displaying format [HH:mm:ss]
        String timePart = timestamp ;
        if(timestamp != null && timestamp.length() > 16) {
            // if full format SQL, keep only hour for fast display
            timePart = timestamp ;
        } else if (timestamp == null) {
            // if instant message, take local time
            timePart = java.time.LocalTime.now().withNano(0).toString() ;
        }

        // Panel for message line (avatar + message)
        JPanel rowPanel = new JPanel(new BorderLayout()) ;
        rowPanel.setOpaque(false) ;
        rowPanel.setBorder(new EmptyBorder(5, 10, 5, 10)) ;

        // Avatar
        JLabel senderAvatar = new JLabel(AvatarGenerator.createAvatar(senderName, 35)) ;
        JLabel myAvatar = new JLabel(AvatarGenerator.createAvatar(me.getNickname(), 35)) ;
        senderAvatar.setVerticalAlignment(SwingConstants.BOTTOM) ;
        myAvatar.setVerticalAlignment(SwingConstants.BOTTOM) ;

        // Message
        BubblePanel bubble = new BubblePanel(isMe, senderName, message, timestamp) ;

        JPanel contentPanel = new JPanel((new FlowLayout(isMe ? FlowLayout.RIGHT : FlowLayout.LEFT))) ;
        contentPanel.setOpaque(false) ;

        if(!isMe) {
            contentPanel.add(senderAvatar) ;
            contentPanel.add(bubble) ;
        } else {
            contentPanel.add(myAvatar) ;
            contentPanel.add(bubble) ;
        }

        rowPanel.add(contentPanel, BorderLayout.CENTER) ;
        chatPanel.add(rowPanel) ;

        chatPanel.revalidate() ;
        chatPanel.repaint() ;
        SwingUtilities.invokeLater(() -> {
            JScrollBar vertical = scrollPane.getVerticalScrollBar() ;
            vertical.setValue(vertical.getMaximum()) ;
                });
    }

    // Link controller to send button and "entry"
    public void addSendListener(ActionListener listener) {
        sendButton.addActionListener(listener);
    }

    // Read-only mode
    public void disableInput() {
        messageField.setEditable(false) ;
        messageField.setText("Your classmate is currently disconnected") ;
        messageField.setBackground(new Color(240, 240, 240));
        sendButton.setEnabled(false) ;
    }

    // Quit read-only mode
    public void enableInput() {
        messageField.setEditable(true) ;
        sendButton.setEnabled(true) ;

        if (messageField.getText().equals("Your classmate is currently disconnected")) {
            messageField.setText("") ;
        }

        messageField.setBackground(Color.WHITE) ;
    }

    // Unlink obsolete controller
    public void removeSendListener(ActionListener listener) {
        sendButton.removeActionListener(listener) ;
    }

    // Internal class to draw a bubble
    private class BubblePanel extends JPanel {
        private boolean isMe;

        public BubblePanel(boolean isMe, String sender, String msg, String time) {
            this.isMe = isMe;
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setOpaque(false);
            setBorder(new EmptyBorder(10, 15, 10, 15));

            // Sender name
            if (!isMe) {
                JLabel nameLabel = new JLabel(sender);
                nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
                nameLabel.setForeground(new Color(255, 140, 0)); // Orange for the name
                add(nameLabel);
                add(Box.createVerticalStrut(3));
            }

            // Message content (JTextArea for multi-line auto)
            JTextArea text = new JTextArea(msg);
            text.setWrapStyleWord(true);
            text.setLineWrap(true);
            text.setOpaque(false);
            text.setEditable(false);
            text.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            if (isMe) text.setForeground(Color.WHITE);
            else text.setForeground(Color.BLACK);

            // Limit bubble width
            text.setSize(new Dimension(250, Short.MAX_VALUE));
            int lines = msg.length() / 30;
            text.setColumns(20);

            add(text);
            add(Box.createVerticalStrut(5));

            // Hour
            String timeStr = (time != null) ? time : java.time.LocalTime.now().toString().substring(0, 5);
            JLabel timeLabel = new JLabel(timeStr);
            timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            if (isMe) timeLabel.setForeground(new Color(220, 220, 220));
            else timeLabel.setForeground(Color.GRAY);
            timeLabel.setAlignmentX(RIGHT_ALIGNMENT);
            add(timeLabel);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (isMe) {
                g2.setColor(new Color(0, 132, 255));
            } else {
                g2.setColor(Color.WHITE); // Blanc
            }

            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

            super.paintComponent(g);
        }
    }


}
