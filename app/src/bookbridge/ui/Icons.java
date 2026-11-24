package bookbridge.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/** Simple line icons drawn in code, so no image files are needed and they stay sharp at any size. */
final class Icons {
    private Icons() { }

    enum Kind { MENU, SETTINGS, BOOK, MEMBERS, CIRCULATION, REPORT }

    /** Draws the icon inside a square of the given size whose top-left corner is (x, y). */
    static void paint(Graphics2D target, Kind kind, int x, int y, int size, Color color) {
        Graphics2D g = (Graphics2D) target.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.translate(x, y);
        double scale = size / 24.0;
        g.scale(scale, scale);
        g.setColor(color);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (kind) {
            case SETTINGS -> {
                // a gear: a ring, eight teeth and a centre hole
                g.draw(new Ellipse2D.Double(6.2, 6.2, 11.6, 11.6));
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI / 4 * i;
                    g.draw(new Line2D.Double(12 + Math.cos(a) * 5.8, 12 + Math.sin(a) * 5.8,
                            12 + Math.cos(a) * 9.4, 12 + Math.sin(a) * 9.4));
                }
                g.draw(new Ellipse2D.Double(9.4, 9.4, 5.2, 5.2));
            }
            case MENU -> {
                g.draw(new Line2D.Double(4, 6.5, 20, 6.5));
                g.draw(new Line2D.Double(4, 12, 20, 12));
                g.draw(new Line2D.Double(4, 17.5, 20, 17.5));
            }
            case BOOK -> {
                Path2D p = new Path2D.Double();
                p.moveTo(12, 6.5);
                p.curveTo(9.5, 4.8, 6, 4.5, 3.5, 5.5);
                p.lineTo(3.5, 18.5);
                p.curveTo(6, 17.5, 9.5, 17.8, 12, 19.5);
                p.curveTo(14.5, 17.8, 18, 17.5, 20.5, 18.5);
                p.lineTo(20.5, 5.5);
                p.curveTo(18, 4.5, 14.5, 4.8, 12, 6.5);
                p.moveTo(12, 6.5);
                p.lineTo(12, 19.5);
                g.draw(p);
            }
            case MEMBERS -> {
                g.draw(new Ellipse2D.Double(5.6, 4.6, 6.8, 6.8));
                Path2D body = new Path2D.Double();
                body.moveTo(3.2, 19.6);
                body.curveTo(3.2, 15.6, 5.8, 13.6, 9, 13.6);
                body.curveTo(12.2, 13.6, 14.8, 15.6, 14.8, 19.6);
                g.draw(body);
                g.draw(new Ellipse2D.Double(15.4, 6, 4.6, 4.6));
                Path2D second = new Path2D.Double();
                second.moveTo(16.4, 13.9);
                second.curveTo(19.2, 14, 20.8, 16, 20.8, 19.6);
                g.draw(second);
            }
            case CIRCULATION -> {
                g.draw(new Line2D.Double(4, 8, 19.5, 8));
                Path2D headRight = new Path2D.Double();
                headRight.moveTo(15.8, 4.3);
                headRight.lineTo(19.5, 8);
                headRight.lineTo(15.8, 11.7);
                g.draw(headRight);
                g.draw(new Line2D.Double(20, 16, 4.5, 16));
                Path2D headLeft = new Path2D.Double();
                headLeft.moveTo(8.2, 12.3);
                headLeft.lineTo(4.5, 16);
                headLeft.lineTo(8.2, 19.7);
                g.draw(headLeft);
            }
            case REPORT -> {
                g.fill(new RoundRectangle2D.Double(4, 12, 4.4, 8, 2, 2));
                g.fill(new RoundRectangle2D.Double(9.8, 5, 4.4, 15, 2, 2));
                g.fill(new RoundRectangle2D.Double(15.6, 9, 4.4, 11, 2, 2));
            }
            default -> { }
        }
        g.dispose();
    }
}
