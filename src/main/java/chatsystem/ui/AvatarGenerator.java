package chatsystem.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;

/**
 * Utility class responsible for generating dynamic user avatars.
 * <p>
 * This class creates circular icons containing the user's initial, placed against
 * a background color deterministically derived from their nickname.
 * </p>
 */
public class AvatarGenerator {

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private AvatarGenerator() {}

    /**
     * Generates a circular avatar image based on the provided nickname.
     *
     * @param nickname The username used to determine the background color and the initial.
     * @param size     The diameter of the generated avatar in pixels.
     * @return An ImageIcon containing the rendered avatar.
     */
    public static ImageIcon createAvatar(String nickname, int size) {
        // Generate a hash code to ensure the color is consistent for the same nickname
        int hash = nickname.hashCode();
        // Extract RGB components from the hash using bitwise operations
        int r = (hash & 0xFF0000) >> 16;
        int g = (hash & 0x00FF00) >> 8;
        int b = hash & 0x0000FF;
        // Calculate a custom color (adding offset to avoid very dark colors)
        Color avatarColor = new Color((r + 100) % 255, (g + 100) % 255, (b + 100) % 255); // +100 pour éviter trop sombre

        // Create a blank buffered image with transparency support (ARGB)
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();

        // Enable anti-aliasing for smooth edges on the circle and text
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw the background circle
        g2.setColor(avatarColor);
        g2.fillOval(0, 0, size, size);

        // Configure font settings for the initial
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, size / 2));

        // Calculate precise centering using FontMetrics
        FontMetrics fm = g2.getFontMetrics();
        String letter = nickname.isEmpty() ? "?" : nickname.substring(0, 1).toUpperCase();

        // Determine X and Y coordinates to center the text
        int x = (size - fm.stringWidth(letter)) / 2;
        int y = ((size - fm.getHeight()) / 2) + fm.getAscent();
        g2.drawString(letter, x, y);

        // Release system resources used by the Graphics context
        g2.dispose();
        return new ImageIcon(image);
    }
}

