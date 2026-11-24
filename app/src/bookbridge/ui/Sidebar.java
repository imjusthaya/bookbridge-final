package bookbridge.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import javax.swing.BoxLayout;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * The dark menu on the left. Collapsed it shows only icons; the hamburger button in the top bar
 * opens it to show the names too. The logo at the top goes back to the dashboard.
 * To use your own logo, put a square PNG named logo.png in this package folder.
 */
final class Sidebar extends JPanel {
    private static final long serialVersionUID = 1L;
    static final int COLLAPSED = 76;
    static final int EXPANDED = 250;

    private int width = COLLAPSED;
    private boolean expanded;
    private final transient Timer animation;
    private final transient Map<Page, NavButton> buttons = new EnumMap<>(Page.class);
    private final transient Image logo = loadLogo();

    Sidebar(Consumer<Page> onNavigate, Consumer<java.awt.Component> onSettings) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Theme.SIDEBAR);
        setOpaque(true);

        add(new NavButton(Page.DASHBOARD, null, onNavigate));
        add(Box.createVerticalStrut(18));
        addItem(Page.BOOKS, Icons.Kind.BOOK, onNavigate);
        addItem(Page.MEMBERS, Icons.Kind.MEMBERS, onNavigate);
        addItem(Page.CIRCULATION, Icons.Kind.CIRCULATION, onNavigate);
        addItem(Page.REPORTS, Icons.Kind.REPORT, onNavigate);
        add(Box.createVerticalGlue());
        add(new NavButton("Settings", Icons.Kind.SETTINGS, onSettings));
        add(Box.createVerticalStrut(12));

        animation = new Timer(12, e -> step());
    }

    private void addItem(Page page, Icons.Kind icon, Consumer<Page> onNavigate) {
        add(new NavButton(page, icon, onNavigate));
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(width, 100);
    }

    @Override
    public Dimension getMinimumSize() {
        return new Dimension(COLLAPSED, 100);
    }

    boolean isExpanded() {
        return expanded;
    }

    void toggle() {
        expanded = !expanded;
        animation.start();
    }

    /** Moves the width a little closer to its goal on every tick, so opening and closing slide. */
    private void step() {
        int target = expanded ? EXPANDED : COLLAPSED;
        int difference = target - width;
        if (Math.abs(difference) <= 4) {
            width = target;
            animation.stop();
        } else {
            width += (int) Math.signum(difference) * Math.max(4, Math.abs(difference) * 35 / 100);
        }
        revalidate();
        repaint();
    }

    void setSelected(Page page) {
        for (Map.Entry<Page, NavButton> entry : buttons.entrySet()) {
            entry.getValue().setSelectedPage(entry.getKey() == page);
        }
    }

    private static Image loadLogo() {
        BufferedImage icon = Theme.appIcon();       // the light or dark icon that matches the current mode
        if (icon != null) return icon.getScaledInstance(52, 52, Image.SCALE_SMOOTH);
        try (InputStream stream = Sidebar.class.getResourceAsStream("logo.png")) {
            if (stream == null) return null;
            BufferedImage image = ImageIO.read(stream);
            return image == null ? null : image.getScaledInstance(52, 52, Image.SCALE_SMOOTH);
        } catch (IOException problem) {
            return null;
        }
    }

    /** One row of the sidebar: an icon, and the page name when the sidebar is open. */
    private final class NavButton extends JButton {
        private static final long serialVersionUID = 1L;
        private final Page page;
        private final Icons.Kind icon;
        private boolean selected;

        private final String label;

        NavButton(Page page, Icons.Kind icon, Consumer<Page> onNavigate) {
            this.page = page;
            this.icon = icon;
            this.label = page.label();
            buttons.put(page, this);
            init();
            addActionListener(e -> onNavigate.accept(page));
        }

        /** A button that is not a page (the Settings button at the bottom): it hands itself to the action. */
        NavButton(String label, Icons.Kind icon, Consumer<java.awt.Component> action) {
            this.page = null;
            this.icon = icon;
            this.label = label;
            init();
            addActionListener(e -> action.accept(this));
        }

        private void init() {
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setRequestFocusEnabled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(label);
            getAccessibleContext().setAccessibleName(label);
            setAlignmentX(LEFT_ALIGNMENT);
        }

        void setSelectedPage(boolean value) {
            selected = value;
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(width, icon == null ? 84 : 54);
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, icon == null ? 84 : 54);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            boolean hover = getModel().isRollover();
            if (icon == null) {
                paintLogo(g, w, h);
            } else {
                paintItem(g, w, h, hover);
            }
            if (isFocusOwner()) {
                g.setColor(Theme.GOLD);
                g.setStroke(new java.awt.BasicStroke(2f));
                g.drawRoundRect(9, 3, w - 19, h - 7, 14, 14);
            }
            g.dispose();
        }

        private void paintItem(Graphics2D g, int w, int h, boolean hover) {
            if (selected) {
                g.setColor(Theme.SIDEBAR_ACTIVE);
                g.fillRoundRect(10, 3, w - 20, h - 6, 14, 14);
                g.setColor(Theme.GOLD);
                g.fillRoundRect(0, 13, 4, h - 26, 4, 4);
            } else if (hover) {
                g.setColor(Theme.SIDEBAR_HOVER);
                g.fillRoundRect(10, 3, w - 20, h - 6, 14, 14);
            }
            int size = 26;
            Icons.paint(g, icon, (COLLAPSED - size) / 2, (h - size) / 2, size, selected ? Theme.GOLD : Theme.SIDEBAR_TEXT);
            if (w > COLLAPSED + 70) {
                g.setFont(Theme.font(java.awt.Font.BOLD, 15));
                FontMetrics fm = g.getFontMetrics();
                g.setColor(selected ? Color.WHITE : Theme.SIDEBAR_TEXT);
                g.drawString(label, COLLAPSED - 4, (h - fm.getHeight()) / 2 + fm.getAscent());
            }
        }

        /** The logo square (your own logo.png if present, otherwise a gold placeholder), and the name when open. */
        private void paintLogo(Graphics2D g, int w, int h) {
            if (selected) {
                g.setColor(Theme.GOLD);
                g.fillRoundRect(0, 18, 4, h - 36, 4, 4);
            }
            int x = (COLLAPSED - 52) / 2;
            int y = (h - 52) / 2;
            if (logo != null) {
                g.drawImage(logo, x, y, null);
            } else {
                g.setColor(Theme.GOLD);
                g.fillRoundRect(x, y, 52, 52, 16, 16);
                Icons.paint(g, Icons.Kind.BOOK, x + 9, y + 9, 34, Theme.SIDEBAR);
            }
            if (w > COLLAPSED + 70) {
                g.setFont(Theme.font(java.awt.Font.BOLD, 20));
                FontMetrics fm = g.getFontMetrics();
                g.setColor(Color.WHITE);
                g.drawString("BookBridge", COLLAPSED - 4, h / 2 - 2);
                g.setFont(Theme.font(java.awt.Font.PLAIN, 12));
                g.setColor(Theme.SIDEBAR_TEXT);
                g.drawString("Library Loans", COLLAPSED - 4, h / 2 + fm.getHeight() - 8);
            }
        }
    }
}
