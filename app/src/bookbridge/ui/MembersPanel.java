package bookbridge.ui;

import bookbridge.model.Member;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;

/** Member screen: search members on the left; add a member or rename the selected one on the right. */
final class MembersPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient UiContext ctx;
    private final RowTableModel model = new RowTableModel("Member ID", "Name", "Type", "Max loan days", "Late fine / day (PHP)");
    private final JTable table = new JTable(model);

    private final JTextField searchField = Ui.style(new JTextField(18));
    private final JTextField idField = Ui.style(new JTextField(12));
    private final JTextField nameField = Ui.style(new JTextField(24));
    private final JComboBox<String> typeBox = Ui.style(new JComboBox<>(new String[] {"STUDENT", "FACULTY", "GUEST"}));

    MembersPanel(UiContext ctx) {
        super(new BorderLayout(0, 18));
        this.ctx = ctx;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(24, 32, 16, 32));
        add(Ui.pageTitle("Members", "Search members, add a member, or rename the selected one."), BorderLayout.NORTH);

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
            reload();
        });
        searchField.setPreferredSize(new Dimension(260, 38));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE));
        toolbar.add(Ui.field("Search ID or name", searchField));
        toolbar.add(Ui.field(" ", searchButton));
        toolbar.add(Ui.field(" ", refreshButton));

        Card card = new Card(new BorderLayout());
        card.add(toolbar, BorderLayout.NORTH);
        card.add(Ui.scrollTable(table, 110, 260, 100, 110, 160), BorderLayout.CENTER);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) onSelectionChanged();
        });
        return card;
    }

    private JPanel buildFormCard() {
        ModernButton addButton = new ModernButton("Add Member", ModernButton.Kind.PRIMARY);
        ModernButton renameButton = new ModernButton("Rename Selected", ModernButton.Kind.ACCENT);
        ModernButton clearButton = new ModernButton("Clear Form", ModernButton.Kind.GHOST);
        addButton.addActionListener(e -> addMember());
        renameButton.addActionListener(e -> renameMember());
        clearButton.addActionListener(e -> clearForm());

        JPanel pair = new JPanel(new GridLayout(1, 2, 10, 0));
        pair.setOpaque(false);
        pair.add(addButton);
        pair.add(renameButton);
        JPanel clearRow = new JPanel(new GridLayout(1, 1));
        clearRow.setOpaque(false);
        clearRow.add(clearButton);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));
        form.add(Ui.sectionTitle("Add or edit a member"));
        form.add(Box.createVerticalStrut(16));
        form.add(BooksPanel.stretch(Ui.field("Member ID", idField)));
        form.add(Box.createVerticalStrut(12));
        form.add(BooksPanel.stretch(Ui.field("Name", nameField)));
        form.add(Box.createVerticalStrut(12));
        form.add(BooksPanel.stretch(Ui.field("Type", typeBox)));
        form.add(Box.createVerticalStrut(20));
        form.add(BooksPanel.stretch(pair));
        form.add(Box.createVerticalStrut(10));
        form.add(BooksPanel.stretch(clearRow));
        form.add(Box.createVerticalStrut(16));
        form.add(BooksPanel.stretch(Ui.hint("Select a row to rename a member. The ID and type cannot be changed.", 316)));
        form.add(Box.createVerticalGlue());

        Card card = new Card(new BorderLayout());
        card.setPreferredSize(new Dimension(360, 100));
        card.add(form, BorderLayout.CENTER);
        return card;
    }

    void reload() {
        String keyword = searchField.getText();
        ctx.run(() -> {
            List<Object[]> rows = new ArrayList<>();
            for (Member m : ctx.service().searchMembers(keyword)) {
                rows.add(new Object[] {m.getMemberId(), m.getMemberName(), m.getMembershipType(),
                        m.getMaximumLoanDays(), String.format("%.2f", m.getDailyFine())});
            }
            return rows;
        }, rows -> {
            model.setRows(rows);
            ctx.setStatus(rows.size() + " member(s) shown.");
        });
    }

    private void onSelectionChanged() {
        Object[] row = Ui.selectedRow(table, model);
        idField.setEditable(row == null);
        typeBox.setEnabled(row == null);
        if (row != null) {
            idField.setText((String) row[0]);
            nameField.setText((String) row[1]);
            typeBox.setSelectedItem(row[2]);
        }
    }

    private void clearForm() {
        table.clearSelection();
        idField.setText("");
        nameField.setText("");
        typeBox.setSelectedIndex(0);
        idField.setEditable(true);
        typeBox.setEnabled(true);
    }

    private void addMember() {
        String type = (String) typeBox.getSelectedItem();
        String id = idField.getText();
        String name = nameField.getText();
        ctx.run(() -> ctx.service().addMember(type, id, name).getMemberName(), added -> {
            ctx.setStatus("Added member: " + added);
            clearForm();
            ctx.refreshAll();
        });
    }

    private void renameMember() {
        Object[] row = Ui.selectedRow(table, model);
        if (row == null) {
            ctx.setStatus("Select a member in the table first.");
            return;
        }
        String id = (String) row[0];
        String name = nameField.getText();
        ctx.run(() -> ctx.service().renameMember(id, name).getMemberName(), renamed -> {
            ctx.setStatus("Renamed member to: " + renamed);
            ctx.refreshAll();
        });
    }
}
