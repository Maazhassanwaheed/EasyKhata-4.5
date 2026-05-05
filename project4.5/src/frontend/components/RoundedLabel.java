package frontend.components;

import javax.swing.*;
import java.awt.*;

public class RoundedLabel extends JLabel {
    private Color bgColor;

    public RoundedLabel(String text) {
        super(text);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
    }

    @Override
    public void setBackground(Color bg) {
        this.bgColor = bg;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (bgColor != null) {
            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
        }

        super.paintComponent(g);
        g2.dispose();
    }
}
