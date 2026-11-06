package bookbridge.ui;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/**
 * A read-only table model holding plain rows of text and numbers.
 * Rows are built on the worker thread as simple values, so the screen never reads
 * live business objects while another thread may be changing them.
 * A row may be longer than the number of visible columns: the extra values are hidden keys
 * (for example the ISBN of a reservation) that the screen can read with rowAt().
 */
final class RowTableModel extends AbstractTableModel {
    private static final long serialVersionUID = 1L;

    private final String[] columns;
    private transient List<Object[]> rows = new ArrayList<>();

    RowTableModel(String... columns) {
        this.columns = columns.clone();
    }

    void setRows(List<Object[]> newRows) {
        rows = new ArrayList<>(newRows);
        fireTableDataChanged();
    }

    Object[] rowAt(int modelIndex) {
        return rows.get(modelIndex);
    }

    @Override public int getRowCount() { return rows.size(); }
    @Override public int getColumnCount() { return columns.length; }
    @Override public String getColumnName(int column) { return columns[column]; }
    @Override public Object getValueAt(int row, int column) { return rows.get(row)[column]; }

    /** Lets the table sort numbers as numbers and text as text. */
    @Override
    public Class<?> getColumnClass(int column) {
        if (rows.isEmpty() || rows.get(0)[column] == null) return Object.class;
        return rows.get(0)[column].getClass();
    }
}
