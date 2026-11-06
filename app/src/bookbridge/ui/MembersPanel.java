package bookbridge.ui;

import bookbridge.model.Member;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;

/** Member screen: search members, add a member, rename the selected member. */
final class MembersPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient UiContext ctx;
    private final RowTableModel model = new RowTableModel("Member ID", "Name", "Type", "Max loan days", "Late fine / day (PHP)");
    private final JTable table = new JTable(model);

    private final JTextField searchField = new JTextField(18);
    private final JTextField idField = new JTextField(12);
    private final JTextField nameField = new JTextField(24);
    private final JComboBox<String> typeBox = new JComboBox<>(new String[] {"STUDENT", "FACULTY", "GUEST"});

    MembersPanel(UiContext ctx) {
        super(new BorderLayout(8, 8));
        this.ctx = ctx;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Refresh");
        searchButton.addActionListener(e -> reload());
        searchField.addActionListener(e -> reload());
        refreshButton.addActionListener(e -> {
            searchField.setText("");
            reload();
        });
        add(Ui.row(new JLabel("Search ID or name:"), searchField, searchButton, refreshButton), BorderLayout.NORTH);

        add(Ui.scrollTable(table), BorderLayout.CENTER);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) onSelectionChanged();
        });

        JButton addButton = new JButton("Add Member");
        JButton renameButton = new JButton("Rename Selected");
        JButton clearButton = new JButton("Clear Form");
        addButton.addActionListener(e -> addMember());
        renameButton.addActionListener(e -> renameMember());
        clearButton.addActionListener(e -> clearForm());
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(Ui.row(new JLabel("Member ID:"), idField, new JLabel("Name:"), nameField,
                new JLabel("Type:"), typeBox));
        form.add(Ui.row(addButton, renameButton, clearButton,
                new JLabel("Select a row to rename a member. The ID and type cannot be changed.")));
        add(Ui.titled("Add or edit a member", form), BorderLayout.SOUTH);
        onSelectionChanged();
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
