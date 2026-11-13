package bookbridge.ui;

import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JComponent;

/** A small horizontal bar chart: one row per label, the bar length shows the number. */
final class BarChart extends JComponent {
    private static final long serialVersionUID = 1L;

    private transient Map<String, Integer> values = new LinkedHashMap<>();

    void setValues(Map<String, Integer> newValues) {
        values = new LinkedHashMap<>(newValues);
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(260, Math.max(1, values.size()) * 44);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int max = 1;
        for (int v : values.values()) max = Math.max(max, v);
        int labelWidth = 92;
        int numberWidth = 36;
        int y = 4;
        for (Map.Entry<String, Integer> entry : values.entrySet()) {
            g.setFont(Theme.font(java.awt.Font.PLAIN, 14));
            FontMetrics fm = g.getFontMetrics();
            g.setColor(Theme.INK);
            g.drawString(prettyLabel(entry.getKey()), 0, y + 16 + fm.getAscent() / 2 - 4);
            int trackX = labelWidth;
            int trackWidth = Math.max(40, getWidth() - labelWidth - numberWidth);
            g.setColor(Theme.HEADER_BG);
            g.fillRoundRect(trackX, y + 8, trackWidth, 16, 16, 16);
            int barWidth = entry.getValue() == 0 ? 0 : Math.max(16, trackWidth * entry.getValue() / max);
            g.setColor(Theme.GREEN);
            if (barWidth > 0) g.fillRoundRect(trackX, y + 8, barWidth, 16, 16, 16);
            g.setFont(Theme.font(java.awt.Font.BOLD, 14));
            g.setColor(Theme.INK);
            g.drawString(String.valueOf(entry.getValue()), trackX + trackWidth + 10, y + 16 + fm.getAscent() / 2 - 4);
            y += 44;
        }
        g.dispose();
    }

    private static String prettyLabel(String raw) {
        return raw.isEmpty() ? raw : raw.charAt(0) + raw.substring(1).toLowerCase(java.util.Locale.ROOT);
    }
}
