package bookbridge.ui;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;

/** A white rounded panel with a thin border: the "card" every block of the screens sits on. */
final class Card extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int RADIUS = 16;

    Card(LayoutManager layout) {
        super(layout);
        setOpaque(false);
    }

    /** Paints the white card, then the contents clipped to its rounded corners, then the border. */
    @Override
    public void paint(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        g.setColor(Theme.CARD);
        g.fill(new RoundRectangle2D.Double(0, 0, w, h, RADIUS, RADIUS));
        Graphics2D inner = (Graphics2D) graphics.create();
        inner.clip(new RoundRectangle2D.Double(0, 0, w, h, RADIUS, RADIUS));
        super.paint(inner);
        inner.dispose();
        g.setColor(Theme.LINE);
        g.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 1.5, h - 1.5, RADIUS, RADIUS));
        g.dispose();
    }
}
