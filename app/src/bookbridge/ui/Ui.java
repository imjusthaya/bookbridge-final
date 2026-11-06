package bookbridge.ui;

import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;

/** Small helpers so every screen looks and behaves the same way. */
final class Ui {
    private Ui() { }

    /** A left-aligned row of components, such as "Label: [field] [button]". */
    static JPanel row(Component... parts) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        for (Component part : parts) panel.add(part);
        return panel;
    }

    /** Wraps a component in a titled border. */
    static JPanel titled(String title, JComponent content) {
        JPanel panel = new JPanel(new java.awt.BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(content, java.awt.BorderLayout.CENTER);
        return panel;
    }

    /** One-row-at-a-time, click-to-sort-by-header table that scrolls. */
    static JScrollPane scrollTable(JTable table) {
        table.setDefaultRenderer(Object.class, new PaddedRenderer(false));
        table.setDefaultRenderer(Number.class, new PaddedRenderer(true));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(24);
        table.getTableHeader().setReorderingAllowed(false);
        table.setFillsViewportHeight(true);
        return new JScrollPane(table);
    }

    /** The selected row's data, or null if nothing is selected (handles the sorted view correctly). */
    static Object[] selectedRow(JTable table, RowTableModel model) {
        int viewRow = table.getSelectedRow();
        return viewRow < 0 ? null : model.rowAt(table.convertRowIndexToModel(viewRow));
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

    /** Table cells with a little space on each side; numbers are centered. */
    private static final class PaddedRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        private final boolean centered;

        PaddedRenderer(boolean centered) {
            this.centered = centered;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, focus, row, column);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            setHorizontalAlignment(centered ? CENTER : LEFT);
            return this;
        }
    }

    static JLabel bold(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD));
        return label;
    }
}
