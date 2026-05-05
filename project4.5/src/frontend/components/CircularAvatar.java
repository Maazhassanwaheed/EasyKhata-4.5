package frontend.components;

import javax.swing.*;
import java.awt.*;

public class CircularAvatar extends JPanel {
    private String initials;

    public CircularAvatar(String initials) {
        this.initials = initials;
        setOpaque(false);
    }

    public void setInitials(String initials) {
        this.initials = initials;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(new Color(67, 97, 238));
        g2.fillOval(0, 0, getWidth(), getHeight());

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 18));
        FontMetrics fm = g2.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(initials)) / 2;
        int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
        g2.drawString(initials, x, y);

        g2.dispose();
    }
}
