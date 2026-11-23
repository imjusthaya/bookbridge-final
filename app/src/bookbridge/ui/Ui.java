package bookbridge.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.border.AbstractBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;

/** Small helpers so every screen looks and behaves the same way. */
final class Ui {
    private Ui() { }

    // ------------------------------------------------------------------ headings and text

    /** The big page heading with a short grey line under it. */
    static JPanel pageTitle(String title, JLabel subtitle) {
        JLabel heading = new JLabel(title.toUpperCase(Locale.ROOT));
        heading.setFont(Theme.font(Font.BOLD, 30));
        heading.setForeground(Theme.INK);
        subtitle.setFont(Theme.font(Font.PLAIN, 14));
        subtitle.setForeground(Theme.MUTED);
        JPanel panel = new JPanel(new BorderLayout(0, 2));
        panel.setOpaque(false);
        panel.add(heading, BorderLayout.NORTH);
        panel.add(subtitle, BorderLayout.CENTER);
        return panel;
    }

    static JPanel pageTitle(String title, String subtitle) {
        return pageTitle(title, new JLabel(subtitle));
    }

    /** A bold heading for a block inside a card. */
    static JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.font(Font.BOLD, 17));
        label.setForeground(Theme.INK);
        return label;
    }

    /** Small grey explanation text that wraps at the given width in pixels. */
    static JComponent hint(String text, int widthPx) {
        return new WrappedText(text.replaceAll("<[^>]*>", ""), widthPx);
    }

    /** Text that wraps by itself at a fixed width (more predictable than HTML labels). */
    private static final class WrappedText extends JComponent {
        private static final long serialVersionUID = 1L;
        private final String text;
        private final int widthPx;
        private final Font font = Theme.font(Font.PLAIN, 12);

        WrappedText(String text, int widthPx) {
            this.text = text;
            this.widthPx = widthPx;
        }

        private java.util.List<String> lines(FontMetrics fm, int width) {
            java.util.List<String> result = new java.util.ArrayList<>();
            StringBuilder line = new StringBuilder();
            for (String word : text.split(" ")) {
                String candidate = line.length() == 0 ? word : line + " " + word;
                if (line.length() > 0 && fm.stringWidth(candidate) > width) {
                    result.add(line.toString());
                    line = new StringBuilder(word);
                } else {
                    line = new StringBuilder(candidate);
                }
            }
            if (line.length() > 0) result.add(line.toString());
            return result;
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(font);
            return new Dimension(widthPx, lines(fm, widthPx).size() * (fm.getHeight() + 2));
        }

        @Override
        public Dimension getMinimumSize() {
            return getPreferredSize();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setFont(font);
            g.setColor(Theme.MUTED);
            FontMetrics fm = g.getFontMetrics();
            int y = fm.getAscent();
            for (String line : lines(fm, Math.min(widthPx, getWidth()))) {
                g.drawString(line, 0, y);
                y += fm.getHeight() + 2;
            }
            g.dispose();
        }
    }

    /** A small bold caption above a form control. */
    static JPanel field(String caption, JComponent input) {
        JLabel label = new JLabel(caption);
        label.setFont(Theme.font(Font.BOLD, 12));
        label.setForeground(Theme.MUTED);
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);
        panel.add(label, BorderLayout.NORTH);
        panel.add(input, BorderLayout.CENTER);
        return panel;
    }

    // ------------------------------------------------------------------ form controls

    static JTextField style(JTextField field) {
        field.setFont(Theme.font(Font.PLAIN, 14));
        field.setForeground(Theme.INK);
        field.setBackground(Theme.CARD);
        field.setBorder(fieldBorder(Theme.LINE_STRONG));
        field.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { field.setBorder(fieldBorder(Theme.GREEN)); }
            @Override public void focusLost(FocusEvent e) { field.setBorder(fieldBorder(Theme.LINE_STRONG)); }
        });
        Dimension size = field.getPreferredSize();
        field.setPreferredSize(new Dimension(size.width, 38));
        return field;
    }

    static <T> JComboBox<T> style(JComboBox<T> box) {
        box.setUI(new FlatControls.ComboUI());
        box.setFont(Theme.font(Font.PLAIN, 14));
        box.setBackground(Theme.CARD);
        box.setForeground(Theme.INK);
        box.setBorder(BorderFactory.createCompoundBorder(new RoundBorder(Theme.LINE_STRONG, 10),
                BorderFactory.createEmptyBorder(0, 6, 0, 0)));
        Dimension size = box.getPreferredSize();
        box.setPreferredSize(new Dimension(size.width, 38));
        return box;
    }

    /**
     * Reads the number that is actually typed in a spinner's box. A spinner quietly puts back its old value when the
     * typed text is not valid, so reading getValue() would save a request the person never entered. Returns null,
     * after telling the person what is wrong, when the text is not a whole number from min to max.
     */
    static Integer readWholeNumber(java.awt.Component parent, JSpinner spinner, String label, int min, int max) {
        String typed = spinner.getEditor() instanceof JSpinner.DefaultEditor editor
                ? editor.getTextField().getText().trim() : String.valueOf(spinner.getValue());
        try {
            int value = Integer.parseInt(typed);
            if (value >= min && value <= max) return value;
        } catch (NumberFormatException notANumber) {
            // falls through to the message below
        }
        javax.swing.JOptionPane.showMessageDialog(parent,
                label + " must be a whole number from " + min + " to " + max + ".\nNothing was saved.",
                "Check the " + label.toLowerCase(java.util.Locale.ROOT), javax.swing.JOptionPane.WARNING_MESSAGE);
        return null;
    }

    static JSpinner style(JSpinner spinner) {
        spinner.setUI(new FlatControls.SpinnerUI());
        spinner.setBorder(new RoundBorder(Theme.LINE_STRONG, 10));
        spinner.setBackground(Theme.CARD);
        spinner.setFont(Theme.font(Font.PLAIN, 14));
        if (spinner.getEditor() instanceof JSpinner.DefaultEditor editor) {
            editor.getTextField().setFont(Theme.font(Font.PLAIN, 14));
        }
        Dimension size = spinner.getPreferredSize();
        spinner.setPreferredSize(new Dimension(Math.max(size.width, 80), 38));
        return spinner;
    }

    static javax.swing.border.Border fieldBorder(Color line) {
        return BorderFactory.createCompoundBorder(new RoundBorder(line, 10),
                BorderFactory.createEmptyBorder(6, 10, 6, 10));
    }

    /** A one-pixel rounded outline. */
    private static final class RoundBorder extends AbstractBorder {
        private static final long serialVersionUID = 1L;
        private final transient Color color;
        private final int radius;

        RoundBorder(Color color, int radius) {
            this.color = color;
            this.radius = radius;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }

        @Override
        public java.awt.Insets getBorderInsets(Component c) {
            return new java.awt.Insets(1, 1, 1, 1);
        }
    }

    /** Shows enum names such as MOST_AVAILABLE as "most available" in a drop-down list. */
    static <E extends Enum<E>> ListCellRenderer<Object> prettyEnums() {
        return new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                Object shown = value;
                if (value instanceof Enum<?> e) shown = e.name().replace('_', ' ').toLowerCase(Locale.ROOT);
                return super.getListCellRendererComponent(list, shown, index, selected, focus);
            }
        };
    }

    // ------------------------------------------------------------------ tables

    /**
     * Turns a table into the modern flat style: tall rows, light stripes, a quiet header,
     * click-a-header-to-sort, and wraps it in a scroll pane without a border.
     * Optional widths give each column a relative share of the space.
     */
    static JScrollPane scrollTable(JTable table, int... widths) {
        table.setDefaultRenderer(Object.class, new CellRenderer(false));
        table.setDefaultRenderer(Number.class, new CellRenderer(true));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setFont(Theme.font(Font.PLAIN, 14));
        table.setForeground(Theme.INK);
        table.setRowHeight(36);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setBackground(Theme.CARD);
        table.setSelectionBackground(Theme.SELECTION);
        table.setSelectionForeground(Theme.INK);
        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new HeaderRenderer());
        header.setPreferredSize(new Dimension(100, 40));
        for (int i = 0; i < widths.length && i < table.getColumnCount(); i++) {
            TableColumn column = table.getColumnModel().getColumn(i);
            column.setPreferredWidth(widths[i]);
        }
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Theme.CARD);
        scroll.getVerticalScrollBar().setUI(new FlatControls.ScrollUI());
        scroll.getHorizontalScrollBar().setUI(new FlatControls.ScrollUI());
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        return scroll;
    }

    /** Shows the given columns as coloured status "pills" (Available, Active, Returned ...). */
    static void pillColumns(JTable table, int... columns) {
        PillRenderer renderer = new PillRenderer();
        for (int column : columns) table.getColumnModel().getColumn(column).setCellRenderer(renderer);
    }

    /** The selected row's data, or null if nothing is selected (handles the sorted view correctly). */
    static Object[] selectedRow(JTable table, RowTableModel model) {
        int viewRow = table.getSelectedRow();
        return viewRow < 0 ? null : model.rowAt(table.convertRowIndexToModel(viewRow));
    }

    private static Color rowColor(JTable table, boolean selected, int row) {
        if (selected) return table.getSelectionBackground();
        return row % 2 == 0 ? Theme.CARD : Theme.ZEBRA;
    }

    /** Table cells with space on each side and light stripes; numbers are centered. */
    private static final class CellRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        private final boolean centered;

        CellRenderer(boolean centered) {
            this.centered = centered;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, false, row, column);
            setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
            setHorizontalAlignment(centered ? CENTER : LEFT);
            setBackground(rowColor(table, selected, row));
            setForeground(Theme.INK);
            return this;
        }
    }

    /** A quiet header: pale green, bold small text, with a small arrow on the sorted column. */
    private static final class HeaderRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            String text = String.valueOf(value);
            RowSorter<?> sorter = table.getRowSorter();
            if (sorter != null && !sorter.getSortKeys().isEmpty()) {
                RowSorter.SortKey key = sorter.getSortKeys().get(0);
                if (key.getColumn() == table.convertColumnIndexToModel(column)) {
                    if (key.getSortOrder() == SortOrder.ASCENDING) text += "  ▲";
                    else if (key.getSortOrder() == SortOrder.DESCENDING) text += "  ▼";
                }
            }
            setText(text);
            setFont(Theme.font(Font.BOLD, 13));
            setForeground(Theme.MUTED);
            setBackground(Theme.HEADER_BG);
            setOpaque(true);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE),
                    BorderFactory.createEmptyBorder(0, 14, 0, 14)));
            Class<?> type = table.getColumnClass(column);
            setHorizontalAlignment(Number.class.isAssignableFrom(type) ? CENTER : LEFT);
            return this;
        }
    }

    /** Draws a coloured rounded label in the cell; the colour follows the meaning of the word. */
    private static final class PillRenderer extends JPanel implements TableCellRenderer {
        private static final long serialVersionUID = 1L;
        private String text = "";
        private Color rowBackground = Theme.CARD;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            text = pretty(String.valueOf(value));
            rowBackground = rowColor(table, selected, row);
            return this;
        }

        /** ACTIVE becomes Active; text that is already mixed case is left alone. */
        private static String pretty(String raw) {
            if (!raw.isEmpty() && raw.equals(raw.toUpperCase(Locale.ROOT))) {
                return raw.charAt(0) + raw.substring(1).toLowerCase(Locale.ROOT).replace('_', ' ');
            }
            return raw;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setColor(rowBackground);
            g.fillRect(0, 0, getWidth(), getHeight());
            Color[] colors = colorsFor(text);
            g.setFont(Theme.font(Font.BOLD, 12));
            FontMetrics fm = g.getFontMetrics();
            int pillWidth = fm.stringWidth(text) + 22;
            int pillHeight = 24;
            int x = 14;
            int y = (getHeight() - pillHeight) / 2;
            g.setColor(colors[0]);
            g.fillRoundRect(x, y, pillWidth, pillHeight, pillHeight, pillHeight);
            g.setColor(colors[1]);
            g.drawString(text, x + 11, y + (pillHeight - fm.getHeight()) / 2 + fm.getAscent());
            g.dispose();
        }

        /** {background, text} colours. */
        private static Color[] colorsFor(String word) {
            String key = word.toLowerCase(Locale.ROOT);
            return switch (key) {
                case "available", "returned", "fulfilled" -> Theme.pill("good");
                case "active", "waiting" -> Theme.pill("warn");
                case "all copies out", "overdue" -> Theme.pill("bad");
                default -> Theme.pill("neutral");
            };
        }
    }
}
