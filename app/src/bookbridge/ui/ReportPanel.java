package bookbridge.ui;

import bookbridge.service.CirculationReport;
import java.awt.BorderLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;

/** Report screen: circulation figures as of the Library date. */
final class ReportPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient UiContext ctx;
    private final RowTableModel model = new RowTableModel("Measure", "Value");
    private final JTable table = new JTable(model);
    private final JLabel heading = new JLabel(" ");

    ReportPanel(UiContext ctx) {
        super(new BorderLayout(8, 8));
        this.ctx = ctx;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JButton refreshButton = new JButton("Refresh Report");
        refreshButton.addActionListener(e -> reload());
        add(Ui.row(refreshButton, heading), BorderLayout.NORTH);
        add(Ui.scrollTable(table), BorderLayout.CENTER);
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
            heading.setText("Figures as of " + date);
        });
    }
}
