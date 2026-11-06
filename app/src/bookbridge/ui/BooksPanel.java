package bookbridge.ui;

import bookbridge.model.Book;
import bookbridge.service.BookSort;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

/** Catalog screen: search, filter and sort books, add a book, edit the selected book. */
final class BooksPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient UiContext ctx;
    private final RowTableModel model = new RowTableModel("ISBN", "Title", "Copies", "On shelf", "Status");
    private final JTable table = new JTable(model);

    private final JTextField searchField = new JTextField(18);
    private final JCheckBox shelfOnly = new JCheckBox("On shelf only");
    private final JComboBox<BookSort> sortBox = new JComboBox<>(BookSort.values());

    private final JTextField isbnField = new JTextField(12);
    private final JTextField titleField = new JTextField(24);
    private final JSpinner copiesSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));

    BooksPanel(UiContext ctx) {
        super(new BorderLayout(8, 8));
        this.ctx = ctx;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        sortBox.setRenderer(Ui.prettyEnums());

        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Refresh");
        searchButton.addActionListener(e -> reload());
        searchField.addActionListener(e -> reload());
        refreshButton.addActionListener(e -> {
            searchField.setText("");
            shelfOnly.setSelected(false);
            reload();
        });
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(Ui.row(new JLabel("Search title or ISBN:"), searchField, shelfOnly,
                new JLabel("Sort by:"), sortBox, searchButton, refreshButton));
        add(top, BorderLayout.NORTH);

        add(Ui.scrollTable(table), BorderLayout.CENTER);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) onSelectionChanged();
        });

        JButton addButton = new JButton("Add Book");
        JButton updateButton = new JButton("Update Selected");
        JButton clearButton = new JButton("Clear Form");
        addButton.addActionListener(e -> addBook());
        updateButton.addActionListener(e -> updateBook());
        clearButton.addActionListener(e -> clearForm());
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(Ui.row(new JLabel("ISBN:"), isbnField, new JLabel("Title:"), titleField,
                new JLabel("Copies:"), copiesSpinner));
        form.add(Ui.row(addButton, updateButton, clearButton,
                new JLabel("Select a row to edit its title or number of copies. The ISBN cannot be changed.")));
        add(Ui.titled("Add or edit a book", form), BorderLayout.SOUTH);
        onSelectionChanged();
    }

    void reload() {
        String keyword = searchField.getText();
        boolean onShelfOnly = shelfOnly.isSelected();
        BookSort sort = (BookSort) sortBox.getSelectedItem();
        ctx.run(() -> {
            List<Object[]> rows = new ArrayList<>();
            for (Book b : ctx.service().searchBooks(keyword, onShelfOnly, sort)) {
                rows.add(new Object[] {b.getIsbn(), b.getTitle(), b.getTotalCopies(), b.getAvailableCopies(),
                        b.isAvailable() ? "Available" : "All copies out"});
            }
            return rows;
        }, rows -> {
            model.setRows(rows);
            ctx.setStatus(rows.size() + " book(s) shown.");
        });
    }

    private void onSelectionChanged() {
        Object[] row = Ui.selectedRow(table, model);
        isbnField.setEditable(row == null);
        if (row != null) {
            isbnField.setText((String) row[0]);
            titleField.setText((String) row[1]);
            copiesSpinner.setValue(row[2]);
        }
    }

    private void clearForm() {
        table.clearSelection();
        isbnField.setText("");
        titleField.setText("");
        copiesSpinner.setValue(1);
        isbnField.setEditable(true);
    }

    private void addBook() {
        String isbn = isbnField.getText();
        String title = titleField.getText();
        int copies = (Integer) copiesSpinner.getValue();
        ctx.run(() -> ctx.service().addBook(isbn, title, copies).getTitle(), added -> {
            ctx.setStatus("Added book: " + added);
            clearForm();
            ctx.refreshAll();
        });
    }

    private void updateBook() {
        Object[] row = Ui.selectedRow(table, model);
        if (row == null) {
            ctx.setStatus("Select a book in the table first.");
            return;
        }
        String isbn = (String) row[0];
        String title = titleField.getText();
        int copies = (Integer) copiesSpinner.getValue();
        ctx.run(() -> ctx.service().updateBook(isbn, title, copies).getTitle(), updated -> {
            ctx.setStatus("Updated book: " + updated);
            ctx.refreshAll();
        });
    }
}
