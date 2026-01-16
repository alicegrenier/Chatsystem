package chatsystem.ui;

import chatsystem.contacts.Contact;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.net.URL;
import javax.imageio.ImageIO;

/**
 * Represents a chat window for a specific conversation session.
 * <p>
 * This class provides the user interface for sending and receiving messages.
 * It features a custom design with a background image, message bubbles (rendered via
 * the inner class {@link BubblePanel}), and dynamic scrolling.
 * </p>
 */
public class ViewChat extends JFrame {

    /** Container for the vertical list of message bubbles. */
    private JPanel chatPanel;
    /** Scrollable area wrapping the chat history. */
    private JScrollPane scrollPane;
    /** Input field for typing messages. */
    private JTextArea messageField;
    /** Button to trigger the send action. */
    private JButton sendButton;
    /** Container for the input field and send button. */
    private JPanel bottomPanel;
    /** Represents the local user (used to align messages to the right). */
    private Contact me;

    /**
     * Constructs the chat window and initializes the UI components.
     *
     * @param contact The remote contact being chatted with (used for the window title).
     * @param me      The local user contact (used for message alignment).
     */
    public ViewChat(Contact contact, Contact me) {
        super("Chat with " + contact.getNickname());
        this.me = me;

        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        this.setSize(600, 700);
        this.setLocationRelativeTo(null);

        // Background picture
        BufferedImage img = null;
        try {
            // Load background image from remote URL
            URL url = new URL("https://cdn.pixabay.com/photo/2020/11/03/07/02/flowers-5708870_1280.png");
            img = ImageIO.read(url);
        } catch (Exception e) {
            System.err.println("Error chat image : " + e.getMessage());
        }
        final BufferedImage bgImage = img;

        // Custom content pane
        // Create a main panel that overrides paintComponent to draw the background image
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (bgImage != null) {
                    // Draw image scaled to fill the window
                    g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                } else {
                    // Fallback white background
                    g.setColor(Color.WHITE);
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        this.setContentPane(mainPanel);


        //Message area
        chatPanel = new JPanel();
        // Use vertical BoxLayout to stack messages one after another
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        // Make transparent to show background image
        chatPanel.setOpaque(false);

        scrollPane = new JScrollPane(chatPanel);
        // Remove default border
        scrollPane.setBorder(null);
        // Make scroll pane transparent
        scrollPane.setOpaque(false);
        // Make viewport transparent
        scrollPane.getViewport().setOpaque(false);
        // Smoother scrolling
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        this.add(scrollPane, BorderLayout.CENTER);


        // Typing area
        bottomPanel = new JPanel(new BorderLayout(10, 10));
        // Set semi-transparent white background (alpha 230) for readability
        bottomPanel.setBackground(new Color(255, 255, 255, 230));
        bottomPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        messageField = new JTextArea(3, 1);
        messageField.setLineWrap(true);
        messageField.setWrapStyleWord(true);
        messageField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        messageField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        sendButton = new JButton("Send");
        sendButton.setBackground(new Color(255, 105, 180));
        sendButton.setForeground(Color.WHITE);
        sendButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        sendButton.setFocusPainted(false);
        sendButton.setBorderPainted(false);
        sendButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        bottomPanel.add(new JScrollPane(messageField), BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);

        this.add(bottomPanel, BorderLayout.SOUTH);
        this.setVisible(true);
    }

    /**
     * Adds a new message bubble to the chat history.
     *
     * @param senderName The name of the message sender.
     * @param message    The content of the message.
     * @param timestamp  The time the message was sent.
     */
    public void displayMessage(String senderName, String message, String timestamp) {
        // Determine if the message is from the local user ("Me") to align right
        boolean isMe = senderName.equals("Me") || senderName.equals(me.getNickname());
        // Container for a single row (Avatar + Bubble)
        JPanel rowPanel = new JPanel(new BorderLayout());
        rowPanel.setOpaque(false);
        rowPanel.setBorder(new EmptyBorder(5, 10, 5, 10));
        // Generate avatar based on name
        JLabel avatar = new JLabel(AvatarGenerator.createAvatar(senderName, 35));
        avatar.setVerticalAlignment(SwingConstants.BOTTOM);
        // Create the custom bubble component
        BubblePanel bubble = new BubblePanel(isMe, senderName, message, timestamp);
        // Layout the row: left aligned for others, right aligned for "Me"
        JPanel contentPanel = new JPanel(new FlowLayout(isMe ? FlowLayout.RIGHT : FlowLayout.LEFT));
        contentPanel.setOpaque(false);

        if (!isMe) {
            contentPanel.add(avatar);
            contentPanel.add(bubble);
        } else {
            contentPanel.add(bubble);
        }

        rowPanel.add(contentPanel, BorderLayout.CENTER);
        chatPanel.add(rowPanel);

        // Force UI refresh and scroll to bottom
        chatPanel.revalidate();
        chatPanel.repaint();
        SwingUtilities.invokeLater(() -> {
            JScrollBar vertical = scrollPane.getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        });
    }

    // Controller

    /**
     * Retrieves the text currently entered in the message field.
     * @return The message string.
     */
    public String getMessageText() { return messageField.getText(); }

    /**
     * Clears the message input field.
     */
    public void clearMessageField() { messageField.setText(""); }

    /**
     * Registers a listener for the send button action.
     * @param l The ActionListener to handle the event.
     */
    public void addSendListener(ActionListener l) { sendButton.addActionListener(l); }

    /**
     * Updates the window title (e.g., if a nickname changes).
     * @param t The new title.
     */
    public void setChatTitle(String t) { this.setTitle(t); }

    /**
     * Disables the input field and button (Read-only mode).
     */
    public void disableInput() {
        messageField.setEditable(false);
        messageField.setText("Chat is over");
        messageField.setBackground(new Color(240, 240, 240));
        sendButton.setEnabled(false);
    }

    /**
     * Enables the input field and button (Active mode).
     */
    public void enableInput() {
        messageField.setEditable(true);
        messageField.setText("");
        messageField.setBackground(Color.WHITE);
        sendButton.setEnabled(true);
    }

    /**
     * Removes the listener from the send button.
     * @param l The listener to remove.
     */
    public void removeSendListener(ActionListener l) { sendButton.removeActionListener(l); }

    // Bubbles

    /**
     * Inner class responsible for rendering a single message bubble.
     * <p>
     * It uses custom 2D graphics to draw a rounded rectangle with specific colors
     * depending on who sent the message.
     * </p>
     */
    private class BubblePanel extends JPanel {
        private boolean isMe;

        /**
         * Constructs a bubble panel.
         *
         * @param isMe      True if the message is from the local user.
         * @param sender    The name of the sender.
         * @param msg       The message content.
         * @param time      The timestamp string.
         */
        public BubblePanel(boolean isMe, String sender, String msg, String time) {
            this.isMe = isMe;
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            // Important for custom painting of the rounded background
            setOpaque(false);
            setBorder(new EmptyBorder(10, 15, 10, 15));

            // Display Sender Name (Only if it's not me)
            if (!isMe) {
                JLabel nameLabel = new JLabel(sender);
                nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
                nameLabel.setForeground(new Color(139, 69, 19));
                add(nameLabel);
                add(Box.createVerticalStrut(3));
            }

            // Message Content (TextArea for wrapping)
            JTextArea text = new JTextArea(msg);
            text.setWrapStyleWord(true);
            text.setLineWrap(true);
            // Transparent to show bubble color
            text.setOpaque(false);
            text.setEditable(false);
            text.setFont(new Font("Segoe UI", Font.PLAIN, 14));

            // Text colors based on theme
            if (isMe) {
                text.setForeground(Color.WHITE);
            } else {
                text.setForeground(Color.BLACK);
            }

            // Limit width to create a vertical bubble effect
            text.setSize(new Dimension(250, Short.MAX_VALUE));
            text.setColumns(20);

            add(text);
            add(Box.createVerticalStrut(5));

            // Timestamp
            String timeStr = (time != null) ? time : java.time.LocalTime.now().toString().substring(0, 5);
            JLabel timeLabel = new JLabel(timeStr);
            timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            if (isMe) timeLabel.setForeground(new Color(240, 240, 240));
            else timeLabel.setForeground(Color.GRAY);
            timeLabel.setAlignmentX(RIGHT_ALIGNMENT);
            add(timeLabel);
        }

        /**
         * Custom painting to draw the rounded rectangle background.
         */
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            // Enable Anti-aliasing for smooth edges
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (isMe) {
                // Pink bubble for "Me"
                g2.setColor(new Color(255, 105, 180));
            } else {
                // Semi-transparent white bubble for "Other"
                g2.setColor(new Color(255, 255, 255, 240));
            }

            // Draw rounded rectangle filling the panel
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            super.paintComponent(g);
        }
    }
}


