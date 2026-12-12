package com.smartstudyplanner.frontend.charts;

import com.smartstudyplanner.util.ThemeManager;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Custom Swing Line Chart for weekly productivity trends.
 */
public class LineChartPanel extends JPanel {

    private Map<String, Double> data = new LinkedHashMap<>();
    private String emptyMessage = "Complete a focus session to see weekly trends.";
    private String unitSuffix = "m";

    public LineChartPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(360, 220));
    }

    public void setData(Map<String, Double> data, String unitSuffix) {
        this.data = data != null ? new LinkedHashMap<>(data) : new LinkedHashMap<>();
        this.unitSuffix = unitSuffix != null ? unitSuffix : "";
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

        boolean allZero = data.isEmpty() || data.values().stream().allMatch(v -> v <= 0.0);
        if (allZero) {
            g2.setFont(ThemeManager.FONT_BODY);
            g2.setColor(ThemeManager.getTextMuted());
            FontMetrics fm = g2.getFontMetrics();
            int tx = (w - fm.stringWidth(emptyMessage)) / 2;
            g2.drawString(emptyMessage, Math.max(10, tx), h / 2);
            g2.dispose();
            return;
        }

        int leftPad = 42;
        int rightPad = 20;
        int topPad = 24;
        int bottomPad = 34;
        int chartW = Math.max(40, w - leftPad - rightPad);
        int chartH = Math.max(40, h - topPad - bottomPad);

        double maxVal = data.values().stream().mapToDouble(Double::doubleValue).max().orElse(1.0);
        if (maxVal <= 0) {
            maxVal = 1.0;
        }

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

        List<Point> points = new ArrayList<>();
        List<String> labels = new ArrayList<>(data.keySet());
        int n = labels.size();
        for (int i = 0; i < n; i++) {
            double val = Math.max(0.0, data.get(labels.get(i)));
            int px = n == 1 ? leftPad + chartW / 2 : leftPad + (chartW * i) / (n - 1);
            int py = topPad + chartH - (int) Math.round((val / maxVal) * chartH);
            points.add(new Point(px, py));
        }

        // Soft area fill under line
        if (points.size() > 1) {
            Path2D area = new Path2D.Double();
            area.moveTo(points.get(0).x, topPad + chartH);
            for (Point p : points) {
                area.lineTo(p.x, p.y);
            }
            area.lineTo(points.get(points.size() - 1).x, topPad + chartH);
            area.closePath();
            Color sec = ThemeManager.getSecondary();
            g2.setColor(new Color(sec.getRed(), sec.getGreen(), sec.getBlue(), 45));
            g2.fill(area);

            g2.setColor(sec);
            g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 1; i < points.size(); i++) {
                Point p1 = points.get(i - 1);
                Point p2 = points.get(i);
                g2.drawLine(p1.x, p1.y, p2.x, p2.y);
            }
        }

        // Points and X labels
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i < points.size(); i++) {
            Point p = points.get(i);
            g2.setColor(ThemeManager.getCardBackground());
            g2.fillOval(p.x - 5, p.y - 5, 10, 10);
            g2.setColor(ThemeManager.getSecondary());
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(p.x - 5, p.y - 5, 10, 10);

            String label = labels.get(i);
            g2.setColor(ThemeManager.getTextMuted());
            g2.drawString(label, p.x - fm.stringWidth(label) / 2, topPad + chartH + 20);
        }

        g2.dispose();
    }
}
