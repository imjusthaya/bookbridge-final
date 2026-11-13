package bookbridge.ui;

import bookbridge.service.CirculationReport;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;

/** Report screen: circulation figures as of the Library date. */
final class ReportPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient UiContext ctx;
    private final RowTableModel model = new RowTableModel("Measure", "Value");
    private final JTable table = new JTable(model);
    private final JLabel subtitle = new JLabel("Circulation figures as of the Library date.");

    ReportPanel(UiContext ctx) {
        super(new BorderLayout(0, 18));
        this.ctx = ctx;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(24, 32, 16, 32));
        add(Ui.pageTitle("Reports", subtitle), BorderLayout.NORTH);

        ModernButton refreshButton = new ModernButton("Refresh Report", ModernButton.Kind.PRIMARY);
        refreshButton.addActionListener(e -> reload());
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE));
        toolbar.add(refreshButton);

        Card card = new Card(new BorderLayout());
        card.add(toolbar, BorderLayout.NORTH);
        card.add(Ui.scrollTable(table, 520, 160), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);
    }

    void reload() {
        LocalDate date;
        try {
            date = ctx.libraryDate();
        } catch (bookbridge.exception.ValidationException problem) {
            ctx.showError(problem);
            return;
        }
        ctx.run(() -> {
            CirculationReport r = ctx.service().getReport(date);
            List<Object[]> rows = new ArrayList<>();
            rows.add(new Object[] {"Book titles in the catalog", String.valueOf(r.getTotalTitles())});
            rows.add(new Object[] {"Total copies", String.valueOf(r.getTotalCopies())});
            rows.add(new Object[] {"Copies on the shelf", String.valueOf(r.getAvailableCopies())});
            rows.add(new Object[] {"Active loans", String.valueOf(r.getActiveLoans())});
            rows.add(new Object[] {"Overdue loans (as of " + date + ")", String.valueOf(r.getOverdueLoans())});
            rows.add(new Object[] {"Returned loans", String.valueOf(r.getReturnedLoans())});
            rows.add(new Object[] {"Waiting reservations", String.valueOf(r.getWaitingReservations())});
            rows.add(new Object[] {"Late fees charged on returned loans (PHP)",
                    String.format("%.2f", r.getTotalFeesCharged())});
            for (Map.Entry<String, Integer> entry : r.getActiveLoansByMembershipType().entrySet()) {
                rows.add(new Object[] {"Active loans - " + entry.getKey(), String.valueOf(entry.getValue())});
            }
            return rows;
        }, rows -> {
            model.setRows(rows);
            subtitle.setText("Figures as of " + date);
        });
    }
}
