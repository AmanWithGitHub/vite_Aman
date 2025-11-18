package dashboard;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.awt.event.*;
import java.awt.geom.*;

public class ChartPanelCustom extends JPanel {
    private java.util.List<String> labels = new ArrayList<>();
    private java.util.List<Integer> values = new ArrayList<>();

    public ChartPanelCustom() {
        setToolTipText(""); // enable tooltips
        addMouseMotionListener(new MouseAdapter() {
            public void mouseMoved(MouseEvent e) {
                String tt = computeTooltip(e.getX(), e.getY());
                setToolTipText(tt);
            }
        });
    }

    public void setData(Map<String, Integer> monthly) {
        labels.clear();
        values.clear();
        // ensure sorted by month order if keys are Jan..Dec; assume input keys in order Jan..Jun
        for (Map.Entry<String, Integer> entry : monthly.entrySet()) {
            labels.add(entry.getKey());
            values.add(entry.getValue());
        }
        repaint();
    }

    private String computeTooltip(int mx, int my) {
        if (labels.isEmpty()) return null;
        int w = getWidth(), h = getHeight();
        int left = 50, right = 20, top = 20, bottom = 50;
        int chartW = w - left - right;
        int chartH = h - top - bottom;
        int n = labels.size();
        if (n == 0) return null;
        int barW = chartW / Math.max(1, n);
        int maxVal = values.stream().mapToInt(v -> v).max().orElse(1);
        for (int i = 0; i < n; i++) {
            int bx = left + i * barW;
            int val = values.get(i);
            int bh = (int) ((val / (double) maxVal) * (chartH));
            int by = top + (chartH - bh);
            Rectangle r = new Rectangle(bx, by, Math.max(1, barW-6), bh);
            if (r.contains(mx, my)) {
                return labels.get(i) + " : ₹" + val;
            }
        }
        return null;
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // background box
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, w, h);
        g.setColor(Color.LIGHT_GRAY);
        g.drawRect(0, 0, w-1, h-1);

        if (labels.isEmpty()) {
            g.setColor(Color.DARK_GRAY);
            g.drawString("No chart data", w/2 - 30, h/2);
            return;
        }

        int left = 50, right = 20, top = 20, bottom = 50;
        int chartW = w - left - right;
        int chartH = h - top - bottom;

        // axes
        g.setColor(Color.BLACK);
        g.drawLine(left, top + chartH, left + chartW, top + chartH); // x axis
        g.drawLine(left, top, left, top + chartH); // y axis

        int n = labels.size();
        int barW = chartW / Math.max(1, n);
        int maxVal = values.stream().mapToInt(v -> v).max().orElse(1);

        // draw bars
        for (int i = 0; i < n; i++) {
            int val = values.get(i);
            int bh = (int) ((val / (double) maxVal) * (chartH));
            int bx = left + i * barW + 4;
            int by = top + (chartH - bh);
            g.setColor(new Color(0x2E86AB));
            g.fillRect(bx, by, Math.max(1, barW-8), bh);
            g.setColor(Color.BLACK);
            // label
            FontMetrics fm = g.getFontMetrics();
            String lab = labels.get(i);
            int lx = bx + (barW-8 - fm.stringWidth(lab))/2;
            g.drawString(lab, lx, top + chartH + 20);
        }

        // y ticks
        g.setColor(Color.DARK_GRAY);
        for (int i = 0; i <= 4; i++) {
            int y = top + chartH - (i * chartH / 4);
            int valTick = (int) (i * (maxVal / 4.0));
            g.drawLine(left-5, y, left, y);
            g.drawString(String.valueOf(valTick), 6, y+5);
        }
    }
}
