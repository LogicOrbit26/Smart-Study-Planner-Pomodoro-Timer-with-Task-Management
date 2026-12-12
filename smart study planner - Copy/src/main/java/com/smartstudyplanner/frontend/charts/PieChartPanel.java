package com.smartstudyplanner.frontend.charts;

import com.smartstudyplanner.util.ThemeManager;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Custom Swing Donut/Pie Chart for subject-wise study distribution.
 */
public class PieChartPanel extends JPanel {

    private static final Color[] PALETTE = {
            new Color(0x6366F1),
            new Color(0x8B5CF6),
            new Color(0x22C55E),
            new Color(0xF59E0B),
            new Color(0x06B6D4),
            new Color(0xEC4899),
            new Color(0xEF4444)
    };

    private Map<String, Double> data = new LinkedHashMap<>();
    private String emptyMessage = "No subject study data yet.";

    public PieChartPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(360, 220));
    }

    public void setData(Map<String, Double> data) {
        this.data = data != null ? new LinkedHashMap<>(data) : new LinkedHashMap<>();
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
        double total = data.values().stream().mapToDouble(Double::doubleValue).sum();

        if (data.isEmpty() || total <= 0) {
            g2.setFont(ThemeManager.FONT_BODY);
            g2.setColor(ThemeManager.getTextMuted());
            FontMetrics fm = g2.getFontMetrics();
            int tx = (w - fm.stringWidth(emptyMessage)) / 2;
            g2.drawString(emptyMessage, Math.max(10, tx), h / 2);
            g2.dispose();
            return;
        }

        int diameter = Math.min(w / 2 - 20, h - 30);
        diameter = Math.max(100, diameter);
        int pieX = 18;
        int pieY = (h - diameter) / 2;

        Color[] palette = {
                ThemeManager.getPrimary(),
                ThemeManager.getSecondary(),
                ThemeManager.SUCCESS,
                ThemeManager.WARNING,
                new Color(0x06B6D4),
                new Color(0xEC4899),
                ThemeManager.DANGER
        };

        double startAngle = 90.0;
        int idx = 0;
        for (Map.Entry<String, Double> entry : data.entrySet()) {
            double val = Math.max(0.0, entry.getValue());
            double extent = -(val / total) * 360.0;
            g2.setColor(palette[idx % palette.length]);
            g2.fill(new Arc2D.Double(pieX, pieY, diameter, diameter, startAngle, extent, Arc2D.PIE));
            startAngle += extent;
            idx++;
        }

        // Inner donut hole
        int holeSize = (int) (diameter * 0.52);
        int holeX = pieX + (diameter - holeSize) / 2;
        int holeY = pieY + (diameter - holeSize) / 2;
        g2.setColor(ThemeManager.getCardBackground());
        g2.fillOval(holeX, holeY, holeSize, holeSize);

        // Legend on the right
        int legendX = pieX + diameter + 24;
        int legendY = Math.max(24, pieY + 10);
        g2.setFont(ThemeManager.FONT_SMALL);
        idx = 0;
        for (Map.Entry<String, Double> entry : data.entrySet()) {
            if (legendY > h - 16) {
                break;
            }
            Color c = palette[idx % palette.length];
            g2.setColor(c);
            g2.fillRoundRect(legendX, legendY - 10, 12, 12, 4, 4);

            double pct = (entry.getValue() * 100.0) / total;
            String label = String.format("%s (%.0f%%)", truncate(entry.getKey(), 16), pct);
            g2.setColor(ThemeManager.getTextPrimary());
            g2.drawString(label, legendX + 18, legendY);

            legendY += 22;
            idx++;
        }

        g2.dispose();
    }

    private String truncate(String s, int maxLen) {
        if (s == null) return "";
        return s.length() <= maxLen ? s : s.substring(0, maxLen - 2) + "..";
    }
}
