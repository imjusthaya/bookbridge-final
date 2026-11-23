package bookbridge.ui;

import bookbridge.model.Book;
import bookbridge.service.BookSort;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

/** Catalog screen: search, filter and sort books on the left; add or edit a book on the right. */
final class BooksPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient UiContext ctx;
    private final RowTableModel model = new RowTableModel("ISBN", "Title", "Copies", "On shelf", "Status");
    private final JTable table = new JTable(model);

    private final JTextField searchField = Ui.style(new JTextField(18));
    private final JCheckBox shelfOnly = new JCheckBox("On shelf only");
    private final JComboBox<BookSort> sortBox = Ui.style(new JComboBox<>(BookSort.values()));

    private final JTextField isbnField = Ui.style(new JTextField(12));
    private final JTextField titleField = Ui.style(new JTextField(24));
    private final JSpinner copiesSpinner = Ui.style(new JSpinner(new SpinnerNumberModel(1, 1, 999, 1)));

    BooksPanel(UiContext ctx) {
        super(new BorderLayout(0, 18));
        this.ctx = ctx;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(24, 32, 16, 32));
        sortBox.setRenderer(Ui.prettyEnums());
        add(Ui.pageTitle("Books", "Search the catalog, add a book, or edit the selected one."), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(20, 0));
        body.setOpaque(false);
        body.add(buildTableCard(), BorderLayout.CENTER);
        body.add(buildFormCard(), BorderLayout.EAST);
        add(body, BorderLayout.CENTER);
        onSelectionChanged();
    }

    private JPanel buildTableCard() {
        ModernButton searchButton = new ModernButton("Search", ModernButton.Kind.PRIMARY);
        ModernButton refreshButton = new ModernButton("Refresh", ModernButton.Kind.GHOST);
        searchButton.addActionListener(e -> reload());
        searchField.addActionListener(e -> reload());
        refreshButton.addActionListener(e -> {
            searchField.setText("");
            shelfOnly.setSelected(false);
            reload();
        });
        searchField.setPreferredSize(new Dimension(240, 38));
        shelfOnly.setOpaque(false);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE));
        toolbar.add(Ui.field("Search title or ISBN", searchField));
        toolbar.add(Ui.field("Sort by", sortBox));
        toolbar.add(Ui.field(" ", shelfOnly));
        toolbar.add(Ui.field(" ", searchButton));
        toolbar.add(Ui.field(" ", refreshButton));

        Card card = new Card(new BorderLayout());
        card.add(toolbar, BorderLayout.NORTH);
        card.add(Ui.scrollTable(table, 130, 330, 70, 80, 130), BorderLayout.CENTER);
        Ui.pillColumns(table, 4);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) onSelectionChanged();
        });
        return card;
    }

    private JPanel buildFormCard() {
        ModernButton addButton = new ModernButton("Add Book", ModernButton.Kind.PRIMARY);
        ModernButton updateButton = new ModernButton("Update Selected", ModernButton.Kind.ACCENT);
        ModernButton clearButton = new ModernButton("Clear Form", ModernButton.Kind.GHOST);
        addButton.addActionListener(e -> addBook());
        updateButton.addActionListener(e -> updateBook());
        clearButton.addActionListener(e -> clearForm());

        JPanel pair = new JPanel(new GridLayout(1, 2, 10, 0));
        pair.setOpaque(false);
        pair.add(addButton);
        pair.add(updateButton);
        JPanel clearRow = new JPanel(new GridLayout(1, 1));
        clearRow.setOpaque(false);
        clearRow.add(clearButton);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));
        form.add(Ui.sectionTitle("Add or edit a book"));
        form.add(Box.createVerticalStrut(16));
        form.add(stretch(Ui.field("ISBN", isbnField)));
        form.add(Box.createVerticalStrut(12));
        form.add(stretch(Ui.field("Title", titleField)));
        form.add(Box.createVerticalStrut(12));
        form.add(stretch(Ui.field("Copies", copiesSpinner)));
        form.add(Box.createVerticalStrut(20));
        form.add(stretch(pair));
        form.add(Box.createVerticalStrut(10));
        form.add(stretch(clearRow));
        form.add(Box.createVerticalStrut(16));
        form.add(stretch(Ui.hint("Select a row to edit its title or number of copies. The ISBN cannot be changed.", 316)));
        form.add(Box.createVerticalGlue());

        Card card = new Card(new BorderLayout());
        card.setPreferredSize(new Dimension(360, 100));
        card.add(form, BorderLayout.CENTER);
        return card;
    }

    /** Lets a form row use the full width of the card. */
    static <C extends javax.swing.JComponent> C stretch(C component) {
        component.setAlignmentX(LEFT_ALIGNMENT);
        component.setMaximumSize(new Dimension(Integer.MAX_VALUE, component.getPreferredSize().height));
        return component;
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
        Integer typedCopies = Ui.readWholeNumber(this, copiesSpinner, "Copies", 1, 999);
        if (typedCopies == null) return;
        int copies = typedCopies;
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
        Integer typedCopies = Ui.readWholeNumber(this, copiesSpinner, "Copies", 1, 999);
        if (typedCopies == null) return;
        int copies = typedCopies;
        ctx.run(() -> ctx.service().updateBook(isbn, title, copies).getTitle(), updated -> {
            ctx.setStatus("Updated book: " + updated);
            ctx.refreshAll();
        });
    }
}
