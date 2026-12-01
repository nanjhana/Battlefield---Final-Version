package com.battleship.ui;

import com.battleship.util.ThemeConstants;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Custom-painted naval UI button with consistent dark-navy styling, hover glow,
 * and disabled appearance across all operating system Look-and-Feels.
 */
public class NavalButton extends JButton {

    private Color baseColor;
    private Color hoverColor;
    private Color borderColor;
    private boolean hovered;

    public NavalButton(String text, Color baseColor, Color borderColor) {
        super(text);
        this.baseColor = baseColor;
        this.hoverColor = brighten(baseColor, 22);
        this.borderColor = borderColor;
        this.hovered = false;

        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setForeground(ThemeConstants.WHITE_TEXT);
        setFont(new Font("SansSerif", Font.BOLD, 14));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(180, 42));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }
        });
    }

    public void setColors(Color baseColor, Color borderColor) {
        this.baseColor = baseColor;
        this.hoverColor = brighten(baseColor, 22);
        this.borderColor = borderColor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        Color fill;
        Color border;
        if (!isEnabled()) {
            fill = new Color(25, 42, 68);
            border = new Color(54, 78, 110);
        } else if (getModel().isPressed()) {
            fill = darken(baseColor, 18);
            border = borderColor;
        } else if (hovered) {
            fill = hoverColor;
            border = ThemeConstants.CYAN_HIGHLIGHT;
        } else {
            fill = baseColor;
            border = borderColor;
        }

        g2.setColor(fill);
        g2.fillRoundRect(1, 1, w - 3, h - 3, 10, 10);

        g2.setColor(border);
        g2.drawRoundRect(1, 1, w - 3, h - 3, 10, 10);

        g2.dispose();

        setForeground(isEnabled() ? ThemeConstants.WHITE_TEXT : ThemeConstants.MUTED_TEXT);
        super.paintComponent(g);
    }

    private static Color brighten(Color c, int amount) {
        return new Color(
                Math.min(255, c.getRed() + amount),
                Math.min(255, c.getGreen() + amount),
                Math.min(255, c.getBlue() + amount)
        );
    }

    private static Color darken(Color c, int amount) {
        return new Color(
                Math.max(0, c.getRed() - amount),
                Math.max(0, c.getGreen() - amount),
                Math.max(0, c.getBlue() - amount)
        );
    }
}
