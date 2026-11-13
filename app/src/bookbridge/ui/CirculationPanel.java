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
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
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
        super(new BorderLayout(0, 18));
        this.ctx = ctx;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(24, 32, 16, 32));
        loanFilter.setRenderer(Ui.prettyEnums());
        reservationFilter.setRenderer(Ui.prettyEnums());
        memberBox.setPrototypeDisplayValue(new Choice("", "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXX"));
        bookBox.setPrototypeDisplayValue(new Choice("", "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX"));
        Ui.style(memberBox);
        Ui.style(bookBox);
        Ui.style(loanFilter);
        Ui.style(reservationFilter);
        Ui.style(daysSpinner);
        add(Ui.pageTitle("Circulation", "Request a loan, return a book, and manage the reservation line."),
                BorderLayout.NORTH);

        JPanel stack = new JPanel(new GridBagLayout());
        stack.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.BOTH;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 14, 0);

        c.gridy = 0;
        c.weighty = 0;
        stack.add(buildRequestCard(), c);
        c.gridy = 1;
        c.weighty = 0.6;
        stack.add(buildLoansCard(), c);
        c.gridy = 2;
        c.weighty = 0.4;
        c.insets = new Insets(0, 0, 0, 0);
        stack.add(buildReservationsCard(), c);
        add(stack, BorderLayout.CENTER);
    }

    private JPanel buildRequestCard() {
        ModernButton requestButton = new ModernButton("Request Loan", ModernButton.Kind.PRIMARY);
        requestButton.addActionListener(e -> requestLoan());
        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(6, 20, 14, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 0, 14);
        c.gridx = 0;
        c.weightx = 0.45;
        row.add(Ui.field("Member", memberBox), c);
        c.gridx = 1;
        c.weightx = 0.55;
        row.add(Ui.field("Book", bookBox), c);
        c.gridx = 2;
        c.weightx = 0;
        row.add(Ui.field("Days", daysSpinner), c);
        c.gridx = 3;
        c.insets = new Insets(0, 0, 0, 0);
        c.anchor = GridBagConstraints.SOUTH;
        row.add(Ui.field(" ", requestButton), c);

        Card card = new Card(new BorderLayout());
        JLabel title = Ui.sectionTitle("Request a loan");
        title.setBorder(BorderFactory.createEmptyBorder(12, 20, 0, 20));
        card.add(title, BorderLayout.NORTH);
        card.add(row, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildLoansCard() {
        ModernButton returnButton = new ModernButton("Return Selected Loan", ModernButton.Kind.ACCENT);
        returnButton.addActionListener(e -> returnLoan());
        loanFilter.addActionListener(e -> reload());
        JPanel toolbar = toolbar("Loans", Ui.field("Show", loanFilter), Ui.field(" ", returnButton),
                Ui.hint("Return uses the Library date at the top of the window.", 360));
        Card card = new Card(new BorderLayout());
        card.add(toolbar, BorderLayout.NORTH);
        card.add(Ui.scrollTable(loanTable, 60, 200, 220, 90, 90, 90, 90, 70, 80), BorderLayout.CENTER);
        Ui.pillColumns(loanTable, 6);
        return card;
    }

    private JPanel buildReservationsCard() {
        ModernButton cancelButton = new ModernButton("Cancel Selected Reservation", ModernButton.Kind.GHOST);
        ModernButton serveButton = new ModernButton("Serve Next in Queue for Selected Book", ModernButton.Kind.PRIMARY);
        cancelButton.addActionListener(e -> cancelReservation());
        serveButton.addActionListener(e -> serveQueue());
        reservationFilter.addActionListener(e -> reload());
        JPanel toolbar = toolbar("Reservations (waiting line, oldest first)", Ui.field("Show", reservationFilter),
                Ui.field(" ", cancelButton), Ui.field(" ", serveButton));
        Card card = new Card(new BorderLayout());
        card.add(toolbar, BorderLayout.NORTH);
        card.add(Ui.scrollTable(reservationTable, 110, 260, 260, 100), BorderLayout.CENTER);
        Ui.pillColumns(reservationTable, 3);
        return card;
    }

    /** A card header: a title on the left, then the filter and the buttons. */
    private static JPanel toolbar(String title, JComponent... parts) {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        bar.setOpaque(false);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE));
        JLabel heading = Ui.sectionTitle(title);
        heading.setBorder(BorderFactory.createEmptyBorder(14, 6, 0, 18));
        bar.add(heading);
        for (JComponent part : parts) bar.add(part);
        return bar;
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
