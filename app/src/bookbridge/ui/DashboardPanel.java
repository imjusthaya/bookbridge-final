package bookbridge.ui;

import bookbridge.exception.ValidationException;
import bookbridge.service.CirculationReport;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Home screen: four key numbers at a glance, a few more facts, a small chart and quick actions. */
final class DashboardPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient UiContext ctx;
    private final JLabel subtitle = new JLabel("Library activity at a glance.");

    private final StatCard shelfCard = new StatCard("Copies on the Shelf", Theme.GREEN, Color.WHITE);
    private final StatCard activeCard = new StatCard("Active Loans", Theme.DEEP_GREEN, Color.WHITE);
    private final StatCard overdueCard = new StatCard("Overdue Loans", Theme.RED, Color.WHITE);
    private final StatCard waitingCard = new StatCard("Waiting Reservations", Theme.GOLD, Theme.INK_ON_GOLD);

    private final JLabel titlesValue = valueLabel();
    private final JLabel copiesValue = valueLabel();
    private final JLabel returnedValue = valueLabel();
    private final JLabel feesValue = valueLabel();
    private final BarChart chart = new BarChart();
    private final JComponent emptyHint = Ui.hint("The library is empty. Choose <b>Load sample data</b> to try the screens.", 280);

    DashboardPanel(UiContext ctx) {
        super(new BorderLayout(0, 20));
        this.ctx = ctx;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(24, 32, 16, 32));
        add(Ui.pageTitle("Dashboard", subtitle), BorderLayout.NORTH);

        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));

        JPanel cards = new JPanel(new GridLayout(1, 4, 24, 0));
        cards.setOpaque(false);
        shelfCard.addActionListener(e -> ctx.showPage(Page.BOOKS));
        activeCard.addActionListener(e -> ctx.showPage(Page.CIRCULATION));
        overdueCard.addActionListener(e -> ctx.showPage(Page.CIRCULATION));
        waitingCard.addActionListener(e -> ctx.showPage(Page.CIRCULATION));
        cards.add(shelfCard);
        cards.add(activeCard);
        cards.add(overdueCard);
        cards.add(waitingCard);
        cards.setAlignmentX(LEFT_ALIGNMENT);
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
        stack.add(cards);
        stack.add(Box.createVerticalStrut(24));

        JPanel lower = new JPanel(new GridLayout(1, 3, 24, 0));
        lower.setOpaque(false);
        lower.add(quickActionsCard());
        lower.add(glanceCard());
        lower.add(chartCard());
        lower.setAlignmentX(LEFT_ALIGNMENT);
        lower.setMaximumSize(new Dimension(Integer.MAX_VALUE, 330));
        stack.add(lower);
        stack.add(Box.createVerticalGlue());
        add(stack, BorderLayout.CENTER);
    }

    private static JLabel valueLabel() {
        JLabel label = new JLabel("-");
        label.setFont(Theme.font(Font.BOLD, 15));
        label.setForeground(Theme.INK);
        return label;
    }

    private JPanel quickActionsCard() {
        Card card = new Card(new BorderLayout(0, 14));
        card.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        card.add(Ui.sectionTitle("Quick actions"), BorderLayout.NORTH);
        JPanel buttons = new JPanel(new GridLayout(0, 1, 0, 10));
        buttons.setOpaque(false);
        ModernButton loan = new ModernButton("Request a loan", ModernButton.Kind.PRIMARY);
        ModernButton book = new ModernButton("Add a book", ModernButton.Kind.GHOST);
        ModernButton member = new ModernButton("Add a member", ModernButton.Kind.GHOST);
        ModernButton sample = new ModernButton("Load sample data", ModernButton.Kind.GHOST);
        loan.addActionListener(e -> ctx.showPage(Page.CIRCULATION));
        book.addActionListener(e -> ctx.showPage(Page.BOOKS));
        member.addActionListener(e -> ctx.showPage(Page.MEMBERS));
        sample.addActionListener(e -> ctx.loadSampleData());
        buttons.add(loan);
        buttons.add(book);
        buttons.add(member);
        buttons.add(sample);
        card.add(buttons, BorderLayout.CENTER);
        emptyHint.setVisible(false);
        card.add(emptyHint, BorderLayout.SOUTH);
        return card;
    }

    private JPanel glanceCard() {
        Card card = new Card(new BorderLayout(0, 14));
        card.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        card.add(Ui.sectionTitle("Library at a glance"), BorderLayout.NORTH);
        JPanel rows = new JPanel(new GridBagLayout());
        rows.setOpaque(false);
        addRow(rows, 0, "Book titles", titlesValue);
        addRow(rows, 1, "Total copies", copiesValue);
        addRow(rows, 2, "Returned loans", returnedValue);
        addRow(rows, 3, "Late fees charged (PHP)", feesValue);
        card.add(rows, BorderLayout.CENTER);
        return card;
    }

    private static void addRow(JPanel rows, int index, String caption, JLabel value) {
        JLabel label = new JLabel(caption);
        label.setFont(Theme.font(Font.PLAIN, 14));
        label.setForeground(Theme.MUTED);
        GridBagConstraints left = new GridBagConstraints();
        left.gridx = 0;
        left.gridy = index;
        left.weightx = 1;
        left.weighty = 1;
        left.anchor = GridBagConstraints.WEST;
        rows.add(label, left);
        GridBagConstraints right = new GridBagConstraints();
        right.gridx = 1;
        right.gridy = index;
        right.anchor = GridBagConstraints.EAST;
        rows.add(value, right);
    }

    private JPanel chartCard() {
        Card card = new Card(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        card.add(Ui.sectionTitle("Active loans by membership"), BorderLayout.NORTH);
        card.add(chart, BorderLayout.CENTER);
        return card;
    }

    /** Fills the cards and the chart from the library's current numbers. */
    void reload() {
        LocalDate date;
        try {
            date = ctx.libraryDate();
        } catch (ValidationException problem) {
            ctx.setStatus(problem.getMessage());
            return;
        }
        ctx.run(() -> ctx.service().getReport(date), (CirculationReport r) -> {
            shelfCard.setValue(r.getAvailableCopies());
            activeCard.setValue(r.getActiveLoans());
            overdueCard.setValue(r.getOverdueLoans());
            waitingCard.setValue(r.getWaitingReservations());
            titlesValue.setText(String.valueOf(r.getTotalTitles()));
            copiesValue.setText(String.valueOf(r.getTotalCopies()));
            returnedValue.setText(String.valueOf(r.getReturnedLoans()));
            feesValue.setText(String.format("%.2f", r.getTotalFeesCharged()));
            Map<String, Integer> byType = new LinkedHashMap<>();
            for (String type : new String[] {"STUDENT", "FACULTY", "GUEST"}) {
                byType.put(type, r.getActiveLoansByMembershipType().getOrDefault(type, 0));
            }
            chart.setValues(byType);
            emptyHint.setVisible(r.getTotalTitles() == 0);
            subtitle.setText("Library activity as of " + date + ". Overdue is counted against this date.");
        });
    }
}
