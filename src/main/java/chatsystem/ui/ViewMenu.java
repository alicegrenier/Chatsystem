package chatsystem.ui;

import chatsystem.contacts.Contact;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.image.BufferedImage;
import java.net.URL;
import javax.imageio.ImageIO;

public class ViewMenu extends JFrame {

    private String nickname;
    private JTextField newNicknameField;
    private JButton changeNicknameButton;
    private JLabel welcomeLabel;

    // Listes
    private JList<Contact> contactListUI;
    private DefaultListModel<Contact> listModel;
    private JList<Contact> disconnectedListUI;
    private DefaultListModel<Contact> disconnectedModel;

    public ViewMenu(String nickname) {
        super("ChatSystem Menu");
        this.nickname = nickname;

        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setSize(500, 600); // Format portrait plus adapté à une liste
        this.setLocationRelativeTo(null);

        // --- 1. IMAGE DE FOND ---
        BufferedImage img = null;
        try {
            URL url = new URL("https://i.pinimg.com/1200x/5e/e7/09/5ee709c895ccef30d9582c6120e78ece.jpg");
            img = ImageIO.read(url);
        } catch (Exception e) {
            System.err.println("Error menu image : " + e.getMessage());
        }
        final BufferedImage bgImage = img;

        // Panneau principal qui dessine l'image
        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (bgImage != null) {
                    // On utilise cover pour remplir sans déformer si possible, ou simple étirement
                    g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                } else {
                    g.setColor(new Color(245, 222, 179)); // Couleur sable par défaut
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        backgroundPanel.setLayout(new GridBagLayout()); // Pour centrer la carte

        // --- 2. LA CARTE CENTRALE (Semi-transparente) ---
        JPanel cardPanel = new JPanel(new BorderLayout());
        cardPanel.setBackground(new Color(255, 255, 255, 220)); // Blanc à 85% d'opacité
        cardPanel.setPreferredSize(new Dimension(400, 500));
        cardPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // --- HEADER (Welcome + Change Nickname) ---
        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 0, 10));
        headerPanel.setOpaque(false);

        welcomeLabel = new JLabel("Hello " + nickname + " !", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        welcomeLabel.setForeground(new Color(139, 69, 19)); // Marron vintage

        JPanel changePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        changePanel.setOpaque(false);
        newNicknameField = new JTextField(10);
        changeNicknameButton = new JButton("Change");
        styleButton(changeNicknameButton); // Méthode utilitaire définie plus bas

        changePanel.add(newNicknameField);
        changePanel.add(changeNicknameButton);

        headerPanel.add(welcomeLabel);
        headerPanel.add(changePanel);

        cardPanel.add(headerPanel, BorderLayout.NORTH);

        // --- LISTES DE CONTACTS ---
        listModel = new DefaultListModel<>();
        contactListUI = createStyledList(listModel, true); // True = Connectés

        disconnectedModel = new DefaultListModel<>();
        disconnectedListUI = createStyledList(disconnectedModel, false); // False = Déconnectés

        // ScrollPanes transparents
        JScrollPane scrollConnected = new JScrollPane(contactListUI);
        styleScrollPane(scrollConnected, "Connected classmates");

        JScrollPane scrollDisconnected = new JScrollPane(disconnectedListUI);
        styleScrollPane(scrollDisconnected, "Disconnected classmates");

        // SplitPane transparent
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollConnected, scrollDisconnected);
        splitPane.setOpaque(false);
        splitPane.setBorder(null);
        splitPane.setDividerSize(5);
        splitPane.setResizeWeight(0.5);

        // Hack pour rendre le divider transparent
        splitPane.setBackground(new Color(0,0,0,0));

        cardPanel.add(splitPane, BorderLayout.CENTER);

        backgroundPanel.add(cardPanel);
        this.setContentPane(backgroundPanel);
        this.setVisible(true);
    }

    // --- HELPER : Création de liste stylisée ---
    private JList<Contact> createStyledList(DefaultListModel<Contact> model, boolean isOnline) {
        JList<Contact> list = new JList<>(model);
        list.setOpaque(false); // Transparent pour voir le fond de la carte
        list.setBackground(new Color(0,0,0,0));

        list.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setOpaque(isSelected); // Seul l'élément sélectionné a un fond
                if (isSelected) {
                    label.setBackground(new Color(255, 228, 196)); // Bisque (Orange pâle vintage)
                    label.setForeground(Color.BLACK);
                }

                if (value instanceof Contact) {
                    Contact c = (Contact) value;
                    label.setText(c.getNickname());
                    // Avatar
                    label.setIcon(AvatarGenerator.createAvatar(c.getNickname(), 30));
                    label.setIconTextGap(15);
                    label.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

                    if (!isOnline) {
                        label.setForeground(Color.GRAY);
                    }
                }
                return label;
            }
        });
        return list;
    }

    private void styleScrollPane(JScrollPane scroll, String title) {
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(205, 133, 63)), // Bordure marron clair
                title,
                0, 0,
                new Font("Segoe UI", Font.BOLD, 12),
                new Color(139, 69, 19)
        ));
    }

    private void styleButton(JButton btn) {
        btn.setBackground(new Color(210, 105, 30)); // Chocolat
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
    }

    // --- GETTERS & METHODES CONTROLLEUR (Inchangés) ---
    public String getNewNicknameText() { return newNicknameField.getText(); }
    public JList<Contact> getContactListUI() { return contactListUI; }
    public void addChangeNicknameListener(ActionListener l) {
        changeNicknameButton.addActionListener(l);
        newNicknameField.addActionListener(l);
    }
    public void updateWelcomeMessage(String n) {
        this.nickname = n;
        this.welcomeLabel.setText("Hello " + n + " !");
        this.newNicknameField.setText("");
    }
    public void addContactToList(Contact c) { if (!listModel.contains(c)) listModel.addElement(c); }

    public void removeContactFromList(Contact c) { listModel.removeElement(c); }

    public void clearList() { listModel.clear(); }

    public void addContactListListener(MouseAdapter l) { contactListUI.addMouseListener(l); }

    public void addDisconnectedContact(Contact c) { if (!disconnectedModel.contains(c)) disconnectedModel.addElement(c); }

    public void removeDisconnectedContact(Contact c) { disconnectedModel.removeElement(c); }

    public void removeDisconnectedContactByIp(String ip) {
        for (int i = 0; i < disconnectedModel.getSize(); i++) {
            if (disconnectedModel.get(i).getIpAddress().equals(ip)) {
                disconnectedModel.remove(i);
                return;
            }
        }
    }
    public void addDisconnectedListListener(MouseAdapter l) { disconnectedListUI.addMouseListener(l); }
}


