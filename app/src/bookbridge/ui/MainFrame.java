package bookbridge.ui;

import bookbridge.exception.LibraryException;
import bookbridge.exception.StorageException;
import bookbridge.exception.ValidationException;
import bookbridge.service.LibraryService;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.WindowConstants;

/**
 * The main BookBridge window: a sidebar on the left, a top bar, the screens in the middle and a
 * footer. It owns the service and the busy state, and gives every screen the same helper methods
 * (UiContext). It contains no library rules and no SQL.
 */
public final class MainFrame extends JFrame implements UiContext {
    private static final long serialVersionUID = 1L;
    private static final Logger LOG = Logger.getLogger(MainFrame.class.getName());

    private final transient LibraryService service;
    private final JTextField dateField = Ui.style(new JTextField(LocalDate.now().toString(), 9));
    private final JLabel statusLabel = new JLabel("Ready.");
    private final JPanel busyGlass = new JPanel();

    private final Sidebar sidebar;
    private final JPanel pages = new JPanel(new CardLayout());
    private final DashboardPanel dashboardPanel;
    private final BooksPanel booksPanel;
    private final MembersPanel membersPanel;
    private final CirculationPanel circulationPanel;
    private final ReportPanel reportPanel;
    private Page current = Page.DASHBOARD;
    private boolean busy;

    public MainFrame(LibraryService service) {
        super("BookBridge - Library Loan and Reservation Management");
        this.service = service;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setBackground(Theme.BG);
        setIconImages(Theme.windowIcons());

        dashboardPanel = new DashboardPanel(this);
        booksPanel = new BooksPanel(this);
        membersPanel = new MembersPanel(this);
        circulationPanel = new CirculationPanel(this);
        reportPanel = new ReportPanel(this);
        pages.setOpaque(false);
        pages.add(dashboardPanel, Page.DASHBOARD.name());
        pages.add(booksPanel, Page.BOOKS.name());
        pages.add(membersPanel, Page.MEMBERS.name());
        pages.add(circulationPanel, Page.CIRCULATION.name());
        pages.add(reportPanel, Page.REPORTS.name());

        sidebar = new Sidebar(this::showPage);
        sidebar.setSelected(Page.DASHBOARD);

        JPanel right = new JPanel(new BorderLayout());
        right.setOpaque(false);
        right.add(buildTopBar(), BorderLayout.NORTH);
        right.add(pages, BorderLayout.CENTER);
        right.add(buildFooter(), BorderLayout.SOUTH);
        add(sidebar, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);

        // While busy, a see-through layer swallows mouse clicks so nothing can be clicked twice.
        busyGlass.setOpaque(false);
        busyGlass.addMouseListener(new MouseAdapter() { });
        setGlassPane(busyGlass);

        setMinimumSize(new Dimension(1024, 640));
        setSize(1366, 768);
        setLocationRelativeTo(null);
        setExtendedState(MAXIMIZED_BOTH);   // fill the screen
        pages.setFocusable(true);           // so no button starts with a focus ring
        refreshAll();
        javax.swing.SwingUtilities.invokeLater(pages::requestFocusInWindow);
    }

    // ------------------------------------------------------------------ light / dark mode

    /**
     * Changes the look by opening a new window with the other palette (the service and all its data are kept)
     * and closing this one. The page, the date and the window size are carried over.
     */
    private void switchMode() {
        if (busy) {
            setStatus("Please wait for the current action to finish before changing the look.");
            return;
        }
        Theme.setDark(!Theme.isDark());
        MainFrame next = new MainFrame(service);
        next.setTitle(getTitle());
        next.dateField.setText(dateField.getText());   // keep the library date you typed
        next.refreshAll();
        next.showPage(current);
        if ((getExtendedState() & MAXIMIZED_BOTH) == 0) {
            next.setExtendedState(NORMAL);
            next.setBounds(getBounds());
        }
        next.setVisible(true);
        dispose();
    }

    // ------------------------------------------------------------------ top bar and footer

    private JPanel buildTopBar() {
        ModernButton hamburger = new ModernButton(Icons.Kind.MENU, "Open or close the menu");
        hamburger.addActionListener(e -> sidebar.toggle());

        ModernButton fileButton = new ModernButton("File", ModernButton.Kind.QUIET);
        ModernButton helpButton = new ModernButton("Help", ModernButton.Kind.QUIET);
        JPopupMenu fileMenu = new JPopupMenu();
        JMenuItem sample = new JMenuItem("Load sample data");
        sample.addActionListener(e -> loadSampleData());
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(e -> dispose());
        fileMenu.add(sample);
        fileMenu.addSeparator();
        fileMenu.add(exit);
        fileButton.addActionListener(e -> fileMenu.show(fileButton, 0, fileButton.getHeight()));
        JPopupMenu helpMenu = new JPopupMenu();
        JMenuItem rules = new JMenuItem("Rules in effect");
        rules.addActionListener(e -> JOptionPane.showMessageDialog(this, rulesText(), "Rules in effect",
                JOptionPane.INFORMATION_MESSAGE));
        helpMenu.add(rules);
        helpButton.addActionListener(e -> helpMenu.show(helpButton, 0, helpButton.getHeight()));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 8));
        left.setOpaque(false);
        left.add(hamburger);
        left.add(fileButton);
        left.add(helpButton);
        ModernButton themeButton = new ModernButton(Theme.isDark() ? "Light mode" : "Dark mode", ModernButton.Kind.QUIET);
        themeButton.setToolTipText("Switch between the light and dark look. Your choice is remembered.");
        themeButton.addActionListener(e -> switchMode());
        left.add(themeButton);

        // the library date used for issuing, returning and reports
        ModernButton todayButton = new ModernButton("Today", ModernButton.Kind.GHOST);
        todayButton.addActionListener(e -> {
            dateField.setText(LocalDate.now().toString());
            refreshAll();
        });
        dateField.setToolTipText("Used for loan, return and report dates (yyyy-mm-dd). Change it to test late fees.");
        dateField.addActionListener(e -> refreshAll());
        JLabel dateLabel = new JLabel("Library date");
        dateLabel.setFont(Theme.font(Font.BOLD, 13));
        dateLabel.setForeground(Theme.MUTED);
        JPanel dateBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        dateBox.setOpaque(false);
        dateBox.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 16));
        dateBox.add(dateLabel);
        dateBox.add(dateField);
        dateBox.add(todayButton);

        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.CARD);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE));
        bar.add(left, BorderLayout.WEST);
        bar.add(dateBox, BorderLayout.EAST);
        bar.setPreferredSize(new Dimension(100, 58));
        return bar;
    }

    private JPanel buildFooter() {
        statusLabel.setFont(Theme.font(Font.PLAIN, 13));
        statusLabel.setForeground(Theme.INK);
        JLabel version = new JLabel(Theme.APP_VERSION + "   ·   " + Theme.RIGHTS);
        version.setFont(Theme.font(Font.PLAIN, 12));
        version.setForeground(Theme.MUTED);
        JPanel footer = new JPanel(new BorderLayout(16, 0));
        footer.setBackground(Theme.FOOTER);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.LINE),
                BorderFactory.createEmptyBorder(8, 24, 8, 24)));
        footer.add(statusLabel, BorderLayout.CENTER);
        footer.add(version, BorderLayout.EAST);
        return footer;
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
                + "Data is saved in the MariaDB database named in the window title. In TEMPORARY memory mode\n"
                + "(shown in the title) nothing is saved and everything is lost when you close the program.";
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
        // The screen being shown is reloaded now; the others reload when they are opened.
        reloadCurrentPage();
    }

    @Override
    public void showPage(Page page) {
        if (busy) return;
        current = page;
        ((CardLayout) pages.getLayout()).show(pages, page.name());
        sidebar.setSelected(page);
        reloadCurrentPage();
    }

    @Override
    public void loadSampleData() {
        run(() -> SampleData.load(service), message -> {
            JOptionPane.showMessageDialog(this, message, "Sample data", JOptionPane.INFORMATION_MESSAGE);
            setStatus(message);
            refreshAll();
        });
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
        } else if (problem instanceof StorageException) {
            LOG.log(Level.WARNING, "Database problem", problem);
            JOptionPane.showMessageDialog(this, problem.getMessage(), "Database problem", JOptionPane.ERROR_MESSAGE);
            setStatus("Database problem. The data on screen may be out of date; try again.");
        } else {
            LOG.log(Level.SEVERE, "Unexpected error", problem);
            JOptionPane.showMessageDialog(this, "Something went wrong: " + problem,
                    "Unexpected error", JOptionPane.ERROR_MESSAGE);
            setStatus("Unexpected error. See the Output window.");
        }
    }

    // ------------------------------------------------------------------ helpers

    private void reloadCurrentPage() {
        if (busy) return;
        switch (current) {
            case DASHBOARD -> dashboardPanel.reload();
            case BOOKS -> booksPanel.reload();
            case MEMBERS -> membersPanel.reload();
            case CIRCULATION -> circulationPanel.reload();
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
