package bookbridge.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JButton;

/** A big coloured number with a label and a "View details" strip; clicking it opens a page. */
final class StatCard extends JButton {
    private static final long serialVersionUID = 1L;
    private static final int RADIUS = 18;
    private static final int FOOTER = 50;

    private final String label;
    private final Color background;
    private final Color foreground;
    private String value = "-";

    StatCard(String label, Color background, Color foreground) {
        this.label = label;
        this.background = background;
        this.foreground = foreground;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setRequestFocusEnabled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setToolTipText("Open the details");
        getAccessibleContext().setAccessibleName(label);
    }

    void setValue(int number) {
        value = String.valueOf(number);
        getAccessibleContext().setAccessibleDescription(label + ": " + value);
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(260, 240);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        boolean hover = getModel().isRollover();

        Graphics2D clipped = (Graphics2D) g.create();
        clipped.clip(new RoundRectangle2D.Double(0, 0, w, h, RADIUS, RADIUS));
        clipped.setColor(background);
        clipped.fillRect(0, 0, w, h);
        clipped.setColor(new Color(0, 0, 0, hover ? 70 : 52));
        clipped.fillRect(0, h - FOOTER, w, FOOTER);
        clipped.dispose();

        g.setColor(foreground);
        g.setFont(Theme.font(java.awt.Font.BOLD, 68));
        FontMetrics big = g.getFontMetrics();
        g.drawString(value, 28, 24 + big.getAscent());

        g.setFont(Theme.font(java.awt.Font.BOLD, 19));
        FontMetrics label20 = g.getFontMetrics();
        g.drawString(label, 28, h - FOOTER - 22 + label20.getAscent() - label20.getHeight() / 2);

        g.setFont(Theme.font(java.awt.Font.BOLD, 13));
        FontMetrics small = g.getFontMetrics();
        int baseline = h - FOOTER + (FOOTER - small.getHeight()) / 2 + small.getAscent();
        g.drawString("View details", 28, baseline);
        String arrow = "→";
        g.drawString(arrow, w - 28 - small.stringWidth(arrow), baseline);

        if (isFocusOwner()) {
            g.setColor(Theme.GOLD_DARK);
            g.setStroke(new java.awt.BasicStroke(3f));
            g.draw(new RoundRectangle2D.Double(2, 2, w - 4, h - 4, RADIUS, RADIUS));
        }
        g.dispose();
    }
}
