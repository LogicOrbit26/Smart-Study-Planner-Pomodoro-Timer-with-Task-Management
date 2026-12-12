package com.smartstudyplanner.frontend.charts;

import com.smartstudyplanner.util.ThemeManager;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Custom Swing horizontal stacked progress chart for Task Completion breakdown.
 */
public class TaskProgressChartPanel extends JPanel {

    private int completedCount;
    private int inProgressCount;
    private int pendingCount;

    public TaskProgressChartPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(360, 180));
    }

    public void setTaskCounts(int completed, int inProgress, int pending) {
        this.completedCount = Math.max(0, completed);
        this.inProgressCount = Math.max(0, inProgress);
        this.pendingCount = Math.max(0, pending);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int total = completedCount + inProgressCount + pendingCount;

        if (total == 0) {
            String msg = "No tasks created yet.";
            g2.setFont(ThemeManager.FONT_BODY);
            g2.setColor(ThemeManager.getTextMuted());
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(msg, (w - fm.stringWidth(msg)) / 2, h / 2);
            g2.dispose();
            return;
        }

        double completionPct = (completedCount * 100.0) / total;
        g2.setFont(ThemeManager.FONT_KPI);
        g2.setColor(ThemeManager.getTextPrimary());
        g2.drawString(String.format("%.0f%% Completed", completionPct), 12, 34);

        g2.setFont(ThemeManager.FONT_SMALL);
        g2.setColor(ThemeManager.getTextMuted());
        g2.drawString(completedCount + " of " + total + " tasks finished", 12, 54);

        int barX = 12;
        int barY = 74;
        int barW = Math.max(40, w - 24);
        int barH = 22;

        g2.setColor(ThemeManager.getSurfaceAlt());
        g2.fillRoundRect(barX, barY, barW, barH, 10, 10);

        int completedW = (int) Math.round((completedCount / (double) total) * barW);
        int inProgressW = (int) Math.round((inProgressCount / (double) total) * barW);

        int curX = barX;
        if (completedW > 0) {
            g2.setColor(ThemeManager.SUCCESS);
            g2.fillRoundRect(curX, barY, completedW, barH, 10, 10);
            curX += completedW;
        }
        if (inProgressW > 0) {
            g2.setColor(ThemeManager.getPrimary());
            g2.fillRect(curX, barY, inProgressW, barH);
            curX += inProgressW;
        }
        int remainingW = (barX + barW) - curX;
        if (remainingW > 0 && pendingCount > 0) {
            g2.setColor(ThemeManager.WARNING);
            g2.fillRoundRect(curX, barY, remainingW, barH, 8, 8);
        }

        // Legend
        int ly = barY + 50;
        drawLegendItem(g2, 12, ly, ThemeManager.SUCCESS, "Completed: " + completedCount);
        drawLegendItem(g2, 140, ly, ThemeManager.getPrimary(), "In Progress: " + inProgressCount);
        drawLegendItem(g2, 275, ly, ThemeManager.WARNING, "Pending: " + pendingCount);

        g2.dispose();
    }

    private void drawLegendItem(Graphics2D g2, int x, int y, Color color, String text) {
        g2.setColor(color);
        g2.fillRoundRect(x, y - 10, 11, 11, 4, 4);
        g2.setColor(ThemeManager.getTextPrimary());
        g2.setFont(ThemeManager.FONT_SMALL);
        g2.drawString(text, x + 16, y);
    }
}
