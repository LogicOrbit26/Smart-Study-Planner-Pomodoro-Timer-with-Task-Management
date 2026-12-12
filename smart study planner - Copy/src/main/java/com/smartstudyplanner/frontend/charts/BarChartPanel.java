package com.smartstudyplanner.frontend.charts;

import com.smartstudyplanner.util.ThemeManager;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Custom Swing Bar Chart for daily study minutes/hours.
 */
public class BarChartPanel extends JPanel {

    private Map<String, Double> data = new LinkedHashMap<>();
    private String emptyMessage = "No study sessions recorded yet.";
    private String unitSuffix = "m";

    public BarChartPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(360, 220));
    }

    public void setData(Map<String, Double> data, String unitSuffix) {
        this.data = data != null ? new LinkedHashMap<>(data) : new LinkedHashMap<>();
        this.unitSuffix = unitSuffix != null ? unitSuffix : "";
        repaint();
    }

    public void setEmptyMessage(String emptyMessage) {
        this.emptyMessage = emptyMessage;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        boolean allZero = data.isEmpty() || data.values().stream().allMatch(v -> v <= 0.0);
        if (allZero) {
            g2.setFont(ThemeManager.FONT_BODY);
            g2.setColor(ThemeManager.getTextMuted());
            FontMetrics fm = g2.getFontMetrics();
            int tx = (w - fm.stringWidth(emptyMessage)) / 2;
            int ty = h / 2;
            g2.drawString(emptyMessage, Math.max(10, tx), ty);
            g2.dispose();
            return;
        }

        int leftPad = 42;
        int rightPad = 16;
        int topPad = 24;
        int bottomPad = 34;
        int chartW = Math.max(40, w - leftPad - rightPad);
        int chartH = Math.max(40, h - topPad - bottomPad);

        double maxVal = data.values().stream().mapToDouble(Double::doubleValue).max().orElse(1.0);
        if (maxVal <= 0) {
            maxVal = 1.0;
        }

        // Gridlines
        g2.setFont(ThemeManager.FONT_SMALL);
        for (int i = 0; i <= 4; i++) {
            int gy = topPad + (chartH * i) / 4;
            g2.setColor(ThemeManager.getBorder());
            g2.drawLine(leftPad, gy, leftPad + chartW, gy);

            double labelVal = maxVal * (4 - i) / 4.0;
            String yLabel = String.format("%.0f%s", labelVal, unitSuffix);
            g2.setColor(ThemeManager.getTextMuted());
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(yLabel, leftPad - fm.stringWidth(yLabel) - 6, gy + 4);
        }

        int count = data.size();
        int slotW = chartW / Math.max(1, count);
        int barW = Math.max(14, Math.min(44, (int) (slotW * 0.56)));

        int idx = 0;
        for (Map.Entry<String, Double> entry : data.entrySet()) {
            double val = Math.max(0.0, entry.getValue());
            int barH = (int) Math.round((val / maxVal) * chartH);
            int bx = leftPad + idx * slotW + (slotW - barW) / 2;
            int by = topPad + chartH - barH;

            Color barColor = val > 0 ? ThemeManager.getPrimary() : ThemeManager.getSurfaceAlt();
            g2.setColor(barColor);
            if (barH > 0) {
                g2.fillRoundRect(bx, by, barW, barH, 8, 8);
            }

            if (val > 0) {
                String valLabel = String.format("%.0f%s", val, unitSuffix);
                g2.setColor(ThemeManager.getTextPrimary());
                FontMetrics fm = g2.getFontMetrics();
                int lx = bx + (barW - fm.stringWidth(valLabel)) / 2;
                g2.drawString(valLabel, lx, Math.max(14, by - 5));
            }

            // X label
            g2.setColor(ThemeManager.getTextMuted());
            FontMetrics fm = g2.getFontMetrics();
            String xLabel = entry.getKey();
            int xTextX = bx + (barW - fm.stringWidth(xLabel)) / 2;
            g2.drawString(xLabel, xTextX, topPad + chartH + 20);

            idx++;
        }

        g2.dispose();
    }
}
