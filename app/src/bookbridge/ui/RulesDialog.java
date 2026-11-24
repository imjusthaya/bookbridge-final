package bookbridge.ui;

import bookbridge.service.LibraryService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;

/**
 * The "Rules in effect" window. The rules sit in cards: tables for the numbers, numbered steps with coloured
 * outcome pills, and short notes. It contains no rules logic of its own; it only shows the rules in plain words.
 */
final class RulesDialog extends JDialog {
    private static final long serialVersionUID = 1L;
    private static final int TEXT_WIDTH = 400;

    private RulesDialog(Frame owner, String intro, JComponent... cards) {
        super(owner, "Rules in effect", true);
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(Theme.BG);
        body.setBorder(BorderFactory.createEmptyBorder(22, 26, 12, 26));
        JLabel heading = new JLabel("Rules in effect");
        heading.setFont(Theme.font(Font.BOLD, 22));
        heading.setForeground(Theme.INK);
        heading.setAlignmentX(LEFT_ALIGNMENT);
        body.add(heading);
        body.add(javax.swing.Box.createVerticalStrut(4));
        JLabel sub = text(intro, Theme.MUTED, 13, Font.PLAIN);
        sub.setAlignmentX(LEFT_ALIGNMENT);
        body.add(sub);
        body.add(javax.swing.Box.createVerticalStrut(16));
        for (JComponent card : cards) {
            body.add(card);
            body.add(javax.swing.Box.createVerticalStrut(14));
        }
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(Theme.BG);
        wrap.add(body, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(wrap, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setPreferredSize(new Dimension(620, 640));

        ModernButton close = new ModernButton("Close", ModernButton.Kind.PRIMARY);
        close.addActionListener(e -> dispose());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 10));
        bottom.setBackground(Theme.CARD);
        bottom.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.LINE));
        bottom.add(close);

        getContentPane().setBackground(Theme.BG);
        setLayout(new BorderLayout());
        add(scroll, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        pack();
        setLocationRelativeTo(owner);
    }

    /** Opens the window over the given component's window. */
    static void show(Component parent) {
        Frame owner = parent == null ? null : (Frame) SwingUtilities.getAncestorOfClass(Frame.class, parent);
        if (owner == null && parent instanceof Frame frame) owner = frame;
        new RulesDialog(owner, INTRO, cards()).setVisible(true);
    }

    // ------------------------------------------------------------------ the rules themselves

    private static final String INTRO =
            "How BookBridge decides loans, fees and reservations. These are the rules the program applies.";

    private static JComponent[] cards() {
        return new JComponent[] {
            section("Borrowing limits", box(
                grid(new String[] {"Membership", "Longest loan", "Late fee per day"},
                        new String[] {"Student", "14 days", "PHP 5.00"},
                        new String[] {"Faculty", "30 days", "PHP 2.00"},
                        new String[] {"Guest", "7 days", "PHP 10.00"}),
                notes("Requested days must be 1 to 30."))),
            section("How a loan request is decided", box(
                steps(new String[] {"No copy on the shelf, or others already waiting", "RESERVED", "info"},
                      new String[] {"More days than the membership allows", "DENIED", "bad"},
                      new String[] {"The member already has " + LibraryService.MAX_ACTIVE_LOANS + " active loans", "DENIED", "bad"},
                      new String[] {"None of the above", "APPROVED", "good"}),
                notes("The limit of " + LibraryService.MAX_ACTIVE_LOANS + " active loans is not yet confirmed by the course."))),
            section("Returns and reservations", notes(
                "A late fee is worked out when a book is returned: late days x the member's daily fee.",
                "The reservation line is first in, first out. A cancelled reservation is skipped.")),
            section("Where your data is saved", notes(
                "In the MariaDB database named in the window title.",
                "In TEMPORARY memory mode (shown in the title) nothing is saved, and everything is lost when you close the program."))
        };
    }

    /** Puts several blocks under each other inside one card. */
    private static JComponent box(JComponent... parts) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        for (int i = 0; i < parts.length; i++) {
            parts[i].setAlignmentX(LEFT_ALIGNMENT);
            panel.add(parts[i]);
            if (i < parts.length - 1) panel.add(javax.swing.Box.createVerticalStrut(10));
        }
        return panel;
    }

    // ------------------------------------------------------------------ small building blocks

    static JComponent section(String heading, JComponent content) {
        Card card = new Card(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        JLabel title = new JLabel(heading);
        title.setFont(Theme.font(Font.BOLD, 15));
        title.setForeground(Theme.INK);
        card.add(title, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        card.setAlignmentX(LEFT_ALIGNMENT);
        return card;
    }

    static JLabel text(String value, Color color, int size, int style) {
        String safe = value.replace("&", "&amp;").replace("<", "&lt;");
        JLabel label = new JLabel("<html><body style='width:" + TEXT_WIDTH + "px'>" + safe + "</body></html>");
        label.setFont(Theme.font(style, size));
        label.setForeground(color);
        return label;
    }

    /** A small table: a muted header row, then one line per row with a thin rule under it. */
    static JComponent grid(String[] head, String[]... rows) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        for (int col = 0; col < head.length; col++) {
            c.gridx = col;
            c.gridy = 0;
            c.weightx = col == 0 ? 1.2 : 1;
            panel.add(cell(head[col], true, false), c);
        }
        for (int row = 0; row < rows.length; row++) {
            for (int col = 0; col < head.length; col++) {
                c.gridx = col;
                c.gridy = row + 1;
                panel.add(cell(rows[row][col], false, col == 0), c);
            }
        }
        return panel;
    }

    private static JLabel cell(String value, boolean header, boolean bold) {
        JLabel label = new JLabel(value);
        label.setFont(Theme.font(header || bold ? Font.BOLD : Font.PLAIN, header ? 12 : 14));
        label.setForeground(header ? Theme.MUTED : Theme.INK);
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, header ? Theme.LINE_STRONG : Theme.LINE),
                BorderFactory.createEmptyBorder(7, 0, 7, 12)));
        return label;
    }

    /** Numbered steps; each has a sentence and a coloured pill showing the outcome. */
    private static JComponent steps(String[]... items) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        for (int i = 0; i < items.length; i++) {
            GridBagConstraints c = new GridBagConstraints();
            c.gridy = i;
            c.insets = new java.awt.Insets(5, 0, 5, 10);
            c.anchor = GridBagConstraints.WEST;
            c.gridx = 0;
            panel.add(new Pill(String.valueOf(i + 1), "other"), c);
            c.gridx = 1;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            JLabel sentence = new JLabel("<html><body style='width:270px'>" + items[i][0].replace("&", "&amp;")
                    .replace("<", "&lt;") + "</body></html>");
            sentence.setFont(Theme.font(Font.PLAIN, 14));
            sentence.setForeground(Theme.INK);
            panel.add(sentence, c);
            c.gridx = 2;
            c.weightx = 0;
            c.fill = GridBagConstraints.NONE;
            c.insets = new java.awt.Insets(5, 0, 5, 0);
            panel.add(new Pill(items[i][1], items[i][2]), c);
        }
        return panel;
    }

    /** Short bullet points. */
    static JComponent notes(String... lines) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        for (String line : lines) {
            JPanel row = new JPanel(new BorderLayout(8, 0));
            row.setOpaque(false);
            JLabel dot = new JLabel("•");
            dot.setForeground(Theme.GREEN);
            dot.setFont(Theme.font(Font.BOLD, 16));
            dot.setVerticalAlignment(JLabel.TOP);
            row.add(dot, BorderLayout.WEST);
            row.add(text(line, Theme.INK, 14, Font.PLAIN), BorderLayout.CENTER);
            row.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
            row.setAlignmentX(LEFT_ALIGNMENT);
            panel.add(row);
        }
        return panel;
    }

    /** A rounded coloured label such as RESERVED or APPROVED; the colours follow Theme.pill and the current mode. */
    static final class Pill extends JComponent {
        private static final long serialVersionUID = 1L;
        private final String label;
        private final String kind;

        Pill(String label, String kind) {
            this.label = label;
            this.kind = kind;
            setFont(Theme.font(Font.BOLD, 11));
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            return new Dimension(fm.stringWidth(label) + 22, fm.getHeight() + 8);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Color[] colours = Theme.pill(kind);
            g.setColor(colours[0]);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g.setColor(colours[1]);
            g.setFont(getFont());
            FontMetrics fm = g.getFontMetrics();
            g.drawString(label, (getWidth() - fm.stringWidth(label)) / 2,
                    (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g.dispose();
        }
    }
}
