package chatsystem.ui;

import chatsystem.contacts.Contact;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.net.URL;
import javax.imageio.ImageIO;

public class ViewChat extends JFrame {

    private JPanel chatPanel;
    private JScrollPane scrollPane;
    private JTextArea messageField;
    private JButton sendButton;
    private JPanel bottomPanel;
    private Contact me;

    public ViewChat(Contact contact, Contact me) {
        super("Chat with " + contact.getNickname());
        this.me = me;

        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        this.setSize(600, 700);
        this.setLocationRelativeTo(null);

        // --- 1. IMAGE DE FOND ---
        BufferedImage img = null;
        try {
            URL url = new URL("https://img.freepik.com/vecteurs-premium/motif-floral-vintage-tendance-dans-style-annees-70-fleurs-marguerite-groovy-couleurs-vives_651519-311.jpg");
            img = ImageIO.read(url);
        } catch (Exception e) {
            System.err.println("Error chat image : " + e.getMessage());
        }
        final BufferedImage bgImage = img;

        // ContentPane qui dessine le fond
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (bgImage != null) {
                    g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                } else {
                    g.setColor(Color.WHITE);
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        this.setContentPane(mainPanel);


        // --- 2. ZONE DE MESSAGES (Transparente) ---
        chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        chatPanel.setOpaque(false); // IMPORTANT : Laisse voir le fond fleuri

        scrollPane = new JScrollPane(chatPanel);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false); // IMPORTANT
        scrollPane.getViewport().setOpaque(false); // IMPORTANT
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        this.add(scrollPane, BorderLayout.CENTER);


        // --- 3. ZONE DE SAISIE (Semi-Transparente) ---
        bottomPanel = new JPanel(new BorderLayout(10, 10));
        // Blanc à 90% pour cacher un peu les fleurs sous le texte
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
        sendButton.setBackground(new Color(255, 105, 180)); // Hot Pink (Style 70s)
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

    public void displayMessage(String senderName, String message, String timestamp) {
        boolean isMe = senderName.equals("Me") || senderName.equals(me.getNickname());

        JPanel rowPanel = new JPanel(new BorderLayout());
        rowPanel.setOpaque(false); // Transparent
        rowPanel.setBorder(new EmptyBorder(5, 10, 5, 10));

        JLabel avatar = new JLabel(AvatarGenerator.createAvatar(senderName, 35));
        avatar.setVerticalAlignment(SwingConstants.BOTTOM);

        BubblePanel bubble = new BubblePanel(isMe, senderName, message, timestamp);

        JPanel contentPanel = new JPanel(new FlowLayout(isMe ? FlowLayout.RIGHT : FlowLayout.LEFT));
        contentPanel.setOpaque(false); // Transparent

        if (!isMe) {
            contentPanel.add(avatar);
            contentPanel.add(bubble);
        } else {
            contentPanel.add(bubble);
        }

        rowPanel.add(contentPanel, BorderLayout.CENTER);
        chatPanel.add(rowPanel);

        chatPanel.revalidate();
        chatPanel.repaint();
        SwingUtilities.invokeLater(() -> {
            JScrollBar vertical = scrollPane.getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        });
    }

    // --- Controlleur ---
    public String getMessageText() { return messageField.getText(); }
    public void clearMessageField() { messageField.setText(""); }
    public void addSendListener(ActionListener l) { sendButton.addActionListener(l); }
    public void setChatTitle(String t) { this.setTitle(t); }

    public void disableInput() {
        messageField.setEditable(false);
        messageField.setText("Chat is over");
        messageField.setBackground(new Color(240, 240, 240));
        sendButton.setEnabled(false);
    }
    public void enableInput() {
        messageField.setEditable(true);
        messageField.setText("");
        messageField.setBackground(Color.WHITE);
        sendButton.setEnabled(true);
    }
    public void removeSendListener(ActionListener l) { sendButton.removeActionListener(l); }

    // --- BULLES ---
    private class BubblePanel extends JPanel {
        private boolean isMe;

        public BubblePanel(boolean isMe, String sender, String msg, String time) {
            this.isMe = isMe;
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setOpaque(false);
            setBorder(new EmptyBorder(10, 15, 10, 15));

            if (!isMe) {
                JLabel nameLabel = new JLabel(sender);
                nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
                nameLabel.setForeground(new Color(139, 69, 19)); // Marron pour la lisibilité sur fond clair
                add(nameLabel);
                add(Box.createVerticalStrut(3));
            }

            JTextArea text = new JTextArea(msg);
            text.setWrapStyleWord(true);
            text.setLineWrap(true);
            text.setOpaque(false);
            text.setEditable(false);
            text.setFont(new Font("Segoe UI", Font.PLAIN, 14));

            // Couleurs des bulles adaptées au thème floral
            if (isMe) {
                text.setForeground(Color.WHITE);
            } else {
                text.setForeground(Color.BLACK);
            }

            text.setSize(new Dimension(250, Short.MAX_VALUE));
            text.setColumns(20);

            add(text);
            add(Box.createVerticalStrut(5));

            String timeStr = (time != null) ? time : java.time.LocalTime.now().toString().substring(0, 5);
            JLabel timeLabel = new JLabel(timeStr);
            timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            if (isMe) timeLabel.setForeground(new Color(240, 240, 240));
            else timeLabel.setForeground(Color.GRAY);
            timeLabel.setAlignmentX(RIGHT_ALIGNMENT);
            add(timeLabel);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (isMe) {
                // Bulle Rose Vif (Hot Pink) pour aller avec le thème 70s
                g2.setColor(new Color(255, 105, 180));
            } else {
                // Bulle Blanche semi-transparente
                g2.setColor(new Color(255, 255, 255, 240));
            }

            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            super.paintComponent(g);
        }
    }
}


