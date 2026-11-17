package bookbridge.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.ButtonModel;
import javax.swing.JButton;

/** A flat, rounded button that paints itself, so it looks the same on every computer. */
final class ModernButton extends JButton {
    private static final long serialVersionUID = 1L;

    enum Kind { PRIMARY, ACCENT, DANGER, GHOST, QUIET }

    private final Kind kind;
    private final Icons.Kind glyph;

    ModernButton(String text, Kind kind) {
        super(text);
        this.kind = kind;
        this.glyph = null;
        setup();
    }

    /** An icon-only button (used for the hamburger menu). */
    ModernButton(Icons.Kind glyph, String tooltip) {
        super("");
        this.kind = Kind.QUIET;
        this.glyph = glyph;
        setToolTipText(tooltip);
        getAccessibleContext().setAccessibleName(tooltip);
        setup();
    }

    private void setup() {
        setFont(Theme.font(java.awt.Font.BOLD, 13));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setRequestFocusEnabled(false);
        setMargin(new Insets(0, 0, 0, 0));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    public Dimension getPreferredSize() {
        if (glyph != null) return new Dimension(44, 40);
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(Math.max(76, fm.stringWidth(getText()) + 36), 38);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        ButtonModel model = getModel();
        boolean hover = model.isRollover() || model.isArmed();
        int w = getWidth();
        int h = getHeight();

        Color fill;
        Color text;
        Color border = null;
        if (!isEnabled()) {
            fill = Theme.DISABLED_FILL;
            text = Theme.DISABLED_TEXT;
        } else {
            switch (kind) {
                case PRIMARY -> { fill = hover ? Theme.GREEN_DARKER : Theme.GREEN_DARK; text = Color.WHITE; }
                case ACCENT -> { fill = hover ? Theme.GOLD_DARK : Theme.GOLD; text = Theme.INK_ON_GOLD; }
                case DANGER -> { fill = hover ? Theme.RED_DARK : Theme.RED; text = Color.WHITE; }
                case GHOST -> {
                    fill = hover ? Theme.HOVER : Theme.CARD;
                    text = Theme.INK;
                    border = Theme.LINE_STRONG;
                }
                default -> { fill = hover ? Theme.HOVER : null; text = Theme.INK; }
            }
        }
        if (fill != null) {
            g.setColor(fill);
            g.fillRoundRect(0, 0, w - 1, h - 1, 12, 12);
        }
        if (border != null) {
            g.setColor(border);
            g.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);
        }
        if (glyph != null) {
            int size = 24;
            Icons.paint(g, glyph, (w - size) / 2, (h - size) / 2, size, text);
        } else {
            g.setFont(getFont());
            FontMetrics fm = g.getFontMetrics();
            g.setColor(text);
            g.drawString(getText(), (w - fm.stringWidth(getText())) / 2,
                    (h - fm.getHeight()) / 2 + fm.getAscent());
        }
        if (isFocusOwner()) {
            g.setColor(Theme.GOLD_DARK);
            g.setStroke(new java.awt.BasicStroke(2f));
            g.drawRoundRect(1, 1, w - 3, h - 3, 12, 12);
        }
        g.dispose();
    }
}
