package frontend.components;

import javax.swing.*;
import java.awt.*;

public class FilledCircularIcon extends JPanel {
    private String symbol;
    private Color color;

    public FilledCircularIcon(String symbol, Color color) {
        this.symbol = symbol;
        this.color = color;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Filled circle with the icon color (red or green)
        g2.setColor(color);
        g2.fillOval(0, 0, getWidth(), getHeight());

        // White arrow symbol
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 22));
        FontMetrics fm = g2.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(symbol)) / 2;
        int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
        g2.drawString(symbol, x, y);

        g2.dispose();
    }
}
