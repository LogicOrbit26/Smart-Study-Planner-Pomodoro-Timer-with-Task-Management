package com.smartstudyplanner.frontend.components;

import com.smartstudyplanner.util.ThemeManager;

import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Modern rounded button with semantic variants and hover feedback.
 */
public class StyledButton extends JButton {

    public enum Variant {
        PRIMARY,
        SECONDARY,
        SUCCESS,
        DANGER,
        OUTLINE
    }

    private Variant variant;
    private boolean hovered = false;

    public StyledButton(String text, Variant variant) {
        super(text);
        this.variant = variant;
        setFont(ThemeManager.FONT_BODY_BOLD);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(9, 16, 9, 16));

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

    public void setVariant(Variant variant) {
        this.variant = variant;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color fill;
        Color textColor;
        boolean drawBorder = false;

        if (!isEnabled()) {
            fill = ThemeManager.getSurfaceAlt();
            textColor = ThemeManager.getTextMuted();
        } else {
            switch (variant) {
                case PRIMARY -> {
                    fill = hovered ? ThemeManager.getPrimaryHover() : ThemeManager.getPrimary();
                    textColor = Color.WHITE;
                }
                case SECONDARY -> {
                    fill = hovered ? ThemeManager.getSecondaryHover() : ThemeManager.getSecondary();
                    textColor = Color.WHITE;
                }
                case SUCCESS -> {
                    fill = hovered ? new Color(0x16A34A) : ThemeManager.SUCCESS;
                    textColor = Color.WHITE;
                }
                case DANGER -> {
                    fill = hovered ? new Color(0xDC2626) : ThemeManager.DANGER;
                    textColor = Color.WHITE;
                }
                case OUTLINE -> {
                    fill = hovered ? ThemeManager.getSurfaceAlt() : ThemeManager.getCardBackground();
                    textColor = ThemeManager.getTextPrimary();
                    drawBorder = true;
                }
                default -> {
                    fill = ThemeManager.getPrimary();
                    textColor = Color.WHITE;
                }
            }
        }

        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

        if (drawBorder) {
            g2.setColor(ThemeManager.getBorder());
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
        }

        setForeground(textColor);
        g2.dispose();
        super.paintComponent(g);
    }
}
