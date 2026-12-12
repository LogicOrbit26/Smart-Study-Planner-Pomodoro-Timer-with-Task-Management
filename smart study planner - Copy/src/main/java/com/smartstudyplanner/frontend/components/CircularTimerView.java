package com.smartstudyplanner.frontend.components;

import com.smartstudyplanner.backend.timer.SessionType;
import com.smartstudyplanner.util.DateTimeUtils;
import com.smartstudyplanner.util.ThemeManager;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;

/**
 * Custom anti-aliased circular progress ring and digital countdown display for PomodoroTimer.
 */
public class CircularTimerView extends JPanel {

    private long remainingSeconds = 25 * 60L;
    private long totalSeconds = 25 * 60L;
    private SessionType sessionType = SessionType.FOCUS;
    private String statusSubtitle = "Ready";

    public CircularTimerView() {
        setOpaque(false);
        setPreferredSize(new Dimension(290, 290));
        setMinimumSize(new Dimension(240, 240));
    }

    public void updateTimerDisplay(long remainingSeconds, long totalSeconds, SessionType sessionType, String statusSubtitle) {
        this.remainingSeconds = Math.max(0, remainingSeconds);
        this.totalSeconds = Math.max(1, totalSeconds);
        this.sessionType = sessionType != null ? sessionType : SessionType.FOCUS;
        this.statusSubtitle = statusSubtitle != null ? statusSubtitle : "";
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int size = Math.min(getWidth(), getHeight()) - 24;
        int x = (getWidth() - size) / 2;
        int y = (getHeight() - size) / 2;
        int strokeWidth = 14;

        // Track ring
        g2.setColor(ThemeManager.getSurfaceAlt());
        g2.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Arc2D.Double(x, y, size, size, 0, 360, Arc2D.OPEN));

        // Progress ring
        double progress = (double) remainingSeconds / (double) totalSeconds;
        double angle = 360.0 * Math.max(0.0, Math.min(1.0, progress));

        Color accent = switch (sessionType) {
            case FOCUS -> ThemeManager.getPrimary();
            case SHORT_BREAK -> ThemeManager.SUCCESS;
            case LONG_BREAK -> ThemeManager.getSecondary();
        };

        g2.setColor(accent);
        g2.draw(new Arc2D.Double(x, y, size, size, 90, -angle, Arc2D.OPEN));

        // Digital countdown text
        String timeText = DateTimeUtils.formatCountdown(remainingSeconds);
        g2.setFont(ThemeManager.FONT_TIMER);
        g2.setColor(ThemeManager.getTextPrimary());
        FontMetrics fmTime = g2.getFontMetrics();
        int timeX = (getWidth() - fmTime.stringWidth(timeText)) / 2;
        int timeY = (getHeight() / 2) + (fmTime.getAscent() / 3);
        g2.drawString(timeText, timeX, timeY);

        // Session type label above
        String typeText = sessionType.getDisplayName().toUpperCase();
        g2.setFont(ThemeManager.FONT_SMALL_BOLD);
        g2.setColor(accent);
        FontMetrics fmType = g2.getFontMetrics();
        int typeX = (getWidth() - fmType.stringWidth(typeText)) / 2;
        g2.drawString(typeText, typeX, timeY - fmTime.getAscent() - 6);

        // Status subtitle below
        g2.setFont(ThemeManager.FONT_BODY);
        g2.setColor(ThemeManager.getTextMuted());
        FontMetrics fmSub = g2.getFontMetrics();
        int subX = (getWidth() - fmSub.stringWidth(statusSubtitle)) / 2;
        g2.drawString(statusSubtitle, subX, timeY + 30);

        g2.dispose();
    }
}
