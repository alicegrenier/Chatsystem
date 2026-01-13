package chatsystem.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;

public class AvatarGenerator {

    public static ImageIcon createAvatar(String nickname, int size) {
        // Chose unique color based on pseudo
        int hash = nickname.hashCode();
        int r = (hash & 0xFF0000) >> 16;
        int g = (hash & 0x00FF00) >> 8;
        int b = hash & 0x0000FF;
        Color avatarColor = new Color((r + 100) % 255, (g + 100) % 255, (b + 100) % 255); // +100 pour éviter trop sombre

        // Create picture
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();

        // Draw circle (Anti-aliasing activated)
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(avatarColor);
        g2.fillOval(0, 0, size, size);

        // Draw user's initial
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, size / 2));
        FontMetrics fm = g2.getFontMetrics();
        String letter = nickname.isEmpty() ? "?" : nickname.substring(0, 1).toUpperCase();
        int x = (size - fm.stringWidth(letter)) / 2;
        int y = ((size - fm.getHeight()) / 2) + fm.getAscent();
        g2.drawString(letter, x, y);

        g2.dispose();
        return new ImageIcon(image);
    }
}

