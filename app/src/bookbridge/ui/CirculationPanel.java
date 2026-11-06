package bookbridge.ui;

import bookbridge.model.Book;
import bookbridge.model.Loan;
import bookbridge.model.LoanOutcome;
import bookbridge.model.LoanStatus;
import bookbridge.model.Member;
import bookbridge.model.Reservation;
import bookbridge.model.ReservationStatus;
import bookbridge.service.BookSort;
import bookbridge.service.LoanResult;
import bookbridge.service.QueueResult;
import java.awt.BorderLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;

/** Circulation screen: request a loan, return a loan, and manage the reservation queue. */
final class CirculationPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final String ALL = "All";

    private final transient UiContext ctx;

    private final JComboBox<Choice> memberBox = new JComboBox<>();
    private final JComboBox<Choice> bookBox = new JComboBox<>();
    private final JSpinner daysSpinner = new JSpinner(new SpinnerNumberModel(7, 1, 30, 1));

    private final RowTableModel loanModel = new RowTableModel("Loan #", "Member", "Book", "Issued", "Due",
            "Returned", "Status", "Late days", "Fee (PHP)");
    private final JTable loanTable = new JTable(loanModel);
    private final JComboBox<Object> loanFilter = new JComboBox<>(filterItems(LoanStatus.values()));

    private final RowTableModel reservationModel = new RowTableModel("Reservation #", "Member", "Book", "Status");
    private final JTable reservationTable = new JTable(reservationModel);
    private final JComboBox<Object> reservationFilter = new JComboBox<>(filterItems(ReservationStatus.values()));

    CirculationPanel(UiContext ctx) {
        super(new BorderLayout(8, 8));
        this.ctx = ctx;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        loanFilter.setRenderer(Ui.prettyEnums());
        reservationFilter.setRenderer(Ui.prettyEnums());
        memberBox.setPrototypeDisplayValue(new Choice("", "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXX"));
        bookBox.setPrototypeDisplayValue(new Choice("", "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX"));

        // ---- request a loan
        JButton requestButton = new JButton("Request Loan");
        requestButton.addActionListener(e -> requestLoan());
        add(Ui.titled("Request a loan", Ui.row(new JLabel("Member:"), memberBox, new JLabel("Book:"), bookBox,
                new JLabel("Days:"), daysSpinner, requestButton)), BorderLayout.NORTH);

        // ---- loans and reservations, one above the other
        JButton returnButton = new JButton("Return Selected Loan");
        returnButton.addActionListener(e -> returnLoan());
        loanFilter.addActionListener(e -> reload());
        JPanel loansPanel = new JPanel(new BorderLayout(4, 4));
        loansPanel.add(Ui.row(new JLabel("Show:"), loanFilter, returnButton,
                new JLabel("Return uses the Library date at the top of the window.")), BorderLayout.NORTH);
        loansPanel.add(Ui.scrollTable(loanTable), BorderLayout.CENTER);

        JButton cancelButton = new JButton("Cancel Selected Reservation");
        JButton serveButton = new JButton("Serve Next in Queue for Selected Book");
        cancelButton.addActionListener(e -> cancelReservation());
        serveButton.addActionListener(e -> serveQueue());
        reservationFilter.addActionListener(e -> reload());
        JPanel reservationsPanel = new JPanel(new BorderLayout(4, 4));
        JPanel reservationTop = new JPanel();
        reservationTop.setLayout(new BoxLayout(reservationTop, BoxLayout.Y_AXIS));
        reservationTop.add(Ui.row(new JLabel("Show:"), reservationFilter, cancelButton, serveButton));
        reservationsPanel.add(reservationTop, BorderLayout.NORTH);
        reservationsPanel.add(Ui.scrollTable(reservationTable), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, Ui.titled("Loans", loansPanel),
                Ui.titled("Reservations (waiting line, oldest first)", reservationsPanel));
        split.setResizeWeight(0.55);
        add(split, BorderLayout.CENTER);
    }

    /** "All" followed by every value of the enum. */
    private static Object[] filterItems(Enum<?>[] values) {
        Object[] items = new Object[values.length + 1];
        items[0] = ALL;
        System.arraycopy(values, 0, items, 1, values.length);
        return items;
    }

    /** Everything the screen shows, built on the worker thread as plain values. */
    private record Snapshot(List<Choice> members, List<Choice> books,
                            List<Object[]> loans, List<Object[]> reservations) { }

    /** Reloads both drop-downs and both tables in ONE background task. */
    void reload() {
        String keepMember = keyOf(memberBox);
        String keepBook = keyOf(bookBox);
        Object chosenLoan = loanFilter.getSelectedItem();
        LoanStatus loanStatus = chosenLoan instanceof LoanStatus s ? s : null;
        Object chosenReservation = reservationFilter.getSelectedItem();
        ReservationStatus reservationStatus = chosenReservation instanceof ReservationStatus s ? s : null;

        ctx.run(() -> {
            List<Choice> members = new ArrayList<>();
            for (Member m : ctx.service().searchMembers("")) {
                members.add(new Choice(m.getMemberId(), m.getMemberName() + " (" + m.getMemberId() + ", "
                        + m.getMembershipType() + ")"));
            }
            List<Choice> books = new ArrayList<>();
            for (Book b : ctx.service().searchBooks("", false, BookSort.TITLE)) {
                books.add(new Choice(b.getIsbn(), b.getTitle() + " (" + b.getIsbn() + ") - "
                        + b.getAvailableCopies() + " on shelf"));
            }
            List<Object[]> loans = new ArrayList<>();
            for (Loan l : ctx.service().listLoans(loanStatus)) {
                loans.add(new Object[] {l.getLoanId(),
                        l.getMember().getMemberName() + " (" + l.getMember().getMemberId() + ")",
                        l.getBook().getTitle(), l.getIssueDate().toString(), l.getDueDate().toString(),
                        l.getReturnDate() == null ? "" : l.getReturnDate().toString(),
                        l.getStatus().name(), l.getLateDays(), String.format("%.2f", l.getFee())});
            }
            List<Object[]> reservations = new ArrayList<>();
            for (Reservation r : ctx.service().listReservations(reservationStatus)) {
                // the last value (ISBN) is a hidden key used by "Serve Next in Queue"
                reservations.add(new Object[] {r.getReservationId(),
                        r.getMember().getMemberName() + " (" + r.getMember().getMemberId() + ")",
                        r.getBook().getTitle(), r.getStatus().name(), r.getBook().getIsbn()});
            }
            return new Snapshot(members, books, loans, reservations);
        }, snapshot -> {
            fill(memberBox, snapshot.members(), keepMember);
            fill(bookBox, snapshot.books(), keepBook);
            loanModel.setRows(snapshot.loans());
            reservationModel.setRows(snapshot.reservations());
        });
    }

    private static String keyOf(JComboBox<Choice> box) {
        Choice selected = (Choice) box.getSelectedItem();
        return selected == null ? null : selected.key();
    }

    private static void fill(JComboBox<Choice> box, List<Choice> choices, String keepKey) {
        box.removeAllItems();
        Choice keep = null;
        for (Choice choice : choices) {
            box.addItem(choice);
            if (choice.key().equals(keepKey)) keep = choice;
        }
        if (keep != null) box.setSelectedItem(keep);
    }

    // ------------------------------------------------------------------ actions

    private void requestLoan() {
        Choice member = (Choice) memberBox.getSelectedItem();
        Choice book = (Choice) bookBox.getSelectedItem();
        if (member == null || book == null) {
            ctx.setStatus("Add at least one member and one book first (or use File > Load sample data).");
            return;
        }
        LocalDate date;
        try {
            date = ctx.libraryDate();
        } catch (bookbridge.exception.ValidationException problem) {
            ctx.showError(problem);
            return;
        }
        int days = (Integer) daysSpinner.getValue();
        ctx.run(() -> ctx.service().requestLoan(member.key(), book.key(), days, date), (LoanResult result) -> {
            int icon = result.getOutcome() == LoanOutcome.DENIED
                    ? JOptionPane.WARNING_MESSAGE : JOptionPane.INFORMATION_MESSAGE;
            JOptionPane.showMessageDialog(this, result.getMessage(), "Loan request: " + result.getOutcome(), icon);
            ctx.setStatus("Loan request: " + result.getOutcome());
            ctx.refreshAll();
        });
    }

    private void returnLoan() {
        Object[] row = Ui.selectedRow(loanTable, loanModel);
        if (row == null) {
            ctx.setStatus("Select a loan in the table first.");
            return;
        }
        LocalDate date;
        try {
            date = ctx.libraryDate();
        } catch (bookbridge.exception.ValidationException problem) {
            ctx.showError(problem);
            return;
        }
        long loanId = (Long) row[0];
        ctx.run(() -> {
            Loan loan = ctx.service().returnBook(loanId, date);
            return "Loan #" + loan.getLoanId() + " returned on " + loan.getReturnDate() + ". Late days: "
                    + loan.getLateDays() + ". Fee: PHP " + String.format("%.2f", loan.getFee()) + ".";
        }, message -> {
            JOptionPane.showMessageDialog(this, message, "Book returned", JOptionPane.INFORMATION_MESSAGE);
            ctx.setStatus(message);
            ctx.refreshAll();
        });
    }

    private void cancelReservation() {
        Object[] row = Ui.selectedRow(reservationTable, reservationModel);
        if (row == null) {
            ctx.setStatus("Select a reservation in the table first.");
            return;
        }
        long id = (Long) row[0];
        int answer = JOptionPane.showConfirmDialog(this, "Cancel reservation #" + id + " for " + row[2] + "?",
                "Confirm cancellation", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;
        ctx.run(() -> {
            ctx.service().cancelReservation(id);
            return "Reservation #" + id + " cancelled.";
        }, message -> {
            ctx.setStatus(message);
            ctx.refreshAll();
        });
    }

    private void serveQueue() {
        Object[] row = Ui.selectedRow(reservationTable, reservationModel);
        if (row == null) {
            ctx.setStatus("Select any reservation of the book you want to serve, then try again.");
            return;
        }
        LocalDate date;
        try {
            date = ctx.libraryDate();
        } catch (bookbridge.exception.ValidationException problem) {
            ctx.showError(problem);
            return;
        }
        String isbn = (String) row[4];
        ctx.run(() -> ctx.service().processQueue(isbn, date), (QueueResult result) -> {
            JOptionPane.showMessageDialog(this, result.getMessage(),
                    result.isProcessed() ? "Queue served" : "Nothing changed",
                    result.isProcessed() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
            ctx.setStatus(result.getMessage());
            ctx.refreshAll();
        });
    }
}
