package bookbridge.ui;

import bookbridge.exception.LibraryException;
import bookbridge.exception.ValidationException;
import bookbridge.service.LibraryService;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.WindowConstants;

/**
 * The main BookBridge window. It owns the service and the busy state, and gives every panel
 * the same helper methods (UiContext). It contains no library rules and no SQL.
 */
public final class MainFrame extends JFrame implements UiContext {
    private static final long serialVersionUID = 1L;
    private static final Logger LOG = Logger.getLogger(MainFrame.class.getName());

    private final transient LibraryService service;
    private final JTextField dateField = new JTextField(LocalDate.now().toString(), 10);
    private final JLabel statusLabel = new JLabel("Ready.");
    private final JTabbedPane tabs = new JTabbedPane();
    private final JPanel busyGlass = new JPanel();

    private final BooksPanel booksPanel;
    private final MembersPanel membersPanel;
    private final CirculationPanel circulationPanel;
    private final ReportPanel reportPanel;
    private boolean busy;

    public MainFrame(LibraryService service) {
        super("BookBridge - Library Loan and Reservation Management");
        this.service = service;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        booksPanel = new BooksPanel(this);
        membersPanel = new MembersPanel(this);
        circulationPanel = new CirculationPanel(this);
        reportPanel = new ReportPanel(this);
        tabs.addTab("Books", booksPanel);
        tabs.addTab("Members", membersPanel);
        tabs.addTab("Circulation", circulationPanel);
        tabs.addTab("Reports", reportPanel);
        tabs.addChangeListener(e -> reloadSelectedTab());

        // top bar: the library date used for issuing, returning and reports
        JButton todayButton = new JButton("Today");
        todayButton.addActionListener(e -> dateField.setText(LocalDate.now().toString()));
        JPanel topBar = Ui.row(Ui.bold("Library date:"), dateField, todayButton,
                new JLabel("(yyyy-mm-dd) Used for loan, return and report dates. Change it to test late fees."));

        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        statusBar.add(statusLabel, BorderLayout.CENTER);

        add(topBar, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);
        setJMenuBar(buildMenu());

        // While busy, a see-through layer swallows mouse clicks so nothing can be clicked twice.
        busyGlass.setOpaque(false);
        busyGlass.addMouseListener(new MouseAdapter() { });
        setGlassPane(busyGlass);

        setMinimumSize(new Dimension(900, 600));
        setSize(1150, 720);
        setLocationRelativeTo(null);
        refreshAll();
    }

    private JMenuBar buildMenu() {
        JMenuItem sample = new JMenuItem("Load sample data");
        sample.addActionListener(e -> run(() -> SampleData.load(service), message -> {
            setStatus(message);
            refreshAll();
        }));
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(e -> dispose());
        JMenu file = new JMenu("File");
        file.add(sample);
        file.addSeparator();
        file.add(exit);

        JMenuItem rules = new JMenuItem("Rules in effect");
        rules.addActionListener(e -> JOptionPane.showMessageDialog(this, rulesText(), "Rules in effect",
                JOptionPane.INFORMATION_MESSAGE));
        JMenu help = new JMenu("Help");
        help.add(rules);

        JMenuBar bar = new JMenuBar();
        bar.add(file);
        bar.add(help);
        return bar;
    }

    private static String rulesText() {
        return "Borrowing limits (from TSA1/TSA2):\n"
                + "  STUDENT: up to 14 days, PHP 5 per late day\n"
                + "  FACULTY: up to 30 days, PHP 2 per late day\n"
                + "  GUEST:   up to 7 days, PHP 10 per late day\n"
                + "  Requested days must be 1 to 30.\n\n"
                + "How a loan request is decided:\n"
                + "  1. No copy on the shelf (or others already waiting) -> RESERVED\n"
                + "  2. More days than the membership allows -> DENIED\n"
                + "  3. Member already has " + LibraryService.MAX_ACTIVE_LOANS + " active loans -> DENIED (limit not yet confirmed)\n"
                + "  4. Otherwise -> APPROVED and the loan is issued\n\n"
                + "A late fee is worked out when a book is returned: late days x the member's daily fine.\n"
                + "The reservation line is first in, first out. A cancelled reservation is skipped.\n\n"
                + "Data is kept in memory only for now: it is lost when you close the program.";
    }

    // ------------------------------------------------------------------ UiContext

    @Override public LibraryService service() { return service; }

    @Override
    public LocalDate libraryDate() throws ValidationException {
        try {
            return LocalDate.parse(dateField.getText().trim());
        } catch (DateTimeParseException problem) {
            throw new ValidationException("Library date must look like 2026-11-10 (year-month-day).");
        }
    }

    @Override
    public <T> void run(Callable<T> task, Consumer<T> onSuccess) {
        if (busy) {
            setStatus("Please wait: the previous action is still running.");
            return;
        }
        setBusy(true);
        Background.submit(task, result -> {
            setBusy(false);
            onSuccess.accept(result);
        }, problem -> {
            setBusy(false);
            showError(problem);
        });
    }

    @Override
    public void refreshAll() {
        // Each reload is queued behind the one before it (the helper ignores a call while busy),
        // so reload the visible tab now and the others when their tab is selected.
        reloadSelectedTab();
    }

    @Override
    public void setStatus(String message) {
        statusLabel.setText(message);
    }

    @Override
    public void showError(Throwable problem) {
        if (problem instanceof LibraryException) {
            JOptionPane.showMessageDialog(this, problem.getMessage(), "Cannot do that", JOptionPane.WARNING_MESSAGE);
            setStatus(problem.getMessage());
        } else {
            LOG.log(Level.SEVERE, "Unexpected error", problem);
            JOptionPane.showMessageDialog(this, "Something went wrong: " + problem,
                    "Unexpected error", JOptionPane.ERROR_MESSAGE);
            setStatus("Unexpected error. See the Output window.");
        }
    }

    // ------------------------------------------------------------------ helpers

    private void reloadSelectedTab() {
        if (busy) return;
        switch (tabs.getSelectedIndex()) {
            case 0 -> booksPanel.reload();
            case 1 -> membersPanel.reload();
            case 2 -> circulationPanel.reload();
            default -> reportPanel.reload();
        }
    }

    private void setBusy(boolean value) {
        busy = value;
        busyGlass.setVisible(value);
        setCursor(value ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
        if (value) {
            setStatus("Working...");
        } else if ("Working...".equals(statusLabel.getText())) {
            setStatus("Ready.");   // a screen may replace this with a more useful message right after
        }
    }
}
