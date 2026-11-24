package bookbridge.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.KeyEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;

/**
 * The user guide: a list of topics on the left and the selected topic on the right. It only shows text; it contains
 * no program logic. It stays open while the person uses the program, so they can read and try at the same time.
 */
final class HelpDialog extends JDialog {
    private static final long serialVersionUID = 1L;
    private static HelpDialog open;

    private final JScrollPane scroll = new JScrollPane(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
    private final transient Map<String, Supplier<JComponent[]>> topics = topics();

    private HelpDialog(Frame owner) {
        super(owner, "User guide", false);
        JList<String> list = new JList<>(topics.keySet().toArray(new String[0]));
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setFixedCellHeight(40);
        list.setBackground(Theme.CARD);
        list.setBorder(BorderFactory.createEmptyBorder(10, 8, 10, 8));
        list.setCellRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> l, Object value, int index, boolean selected,
                    boolean focus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(l, value, index, false, false);
                Color[] on = Theme.pill("good");
                label.setFont(Theme.font(selected ? Font.BOLD : Font.PLAIN, 14));
                label.setBackground(selected ? on[0] : Theme.CARD);
                label.setForeground(selected ? on[1] : Theme.INK);
                label.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 10));
                label.setOpaque(true);
                return label;
            }
        });
        list.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && list.getSelectedValue() != null) showTopic(list.getSelectedValue());
        });
        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(Theme.CARD);
        side.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.LINE));
        JLabel head = new JLabel("User guide");
        head.setFont(Theme.font(Font.BOLD, 16));
        head.setForeground(Theme.INK);
        head.setBorder(BorderFactory.createEmptyBorder(18, 22, 6, 10));
        side.add(head, BorderLayout.NORTH);
        side.add(list, BorderLayout.CENTER);
        side.setPreferredSize(new Dimension(210, 600));

        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setPreferredSize(new Dimension(680, 600));

        ModernButton close = new ModernButton("Close", ModernButton.Kind.PRIMARY);
        close.addActionListener(e -> dispose());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 10));
        bottom.setBackground(Theme.CARD);
        bottom.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.LINE));
        bottom.add(close);

        getContentPane().setBackground(Theme.BG);
        setLayout(new BorderLayout());
        add(side, BorderLayout.WEST);
        add(scroll, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        list.setSelectedIndex(0);
        pack();
        setLocationRelativeTo(owner);
    }

    /** Opens the guide, or brings it to the front if it is already open. */
    static void show(Component parent) {
        if (open != null && open.isDisplayable()) {
            open.toFront();
            return;
        }
        Frame owner = parent == null ? null : (Frame) SwingUtilities.getAncestorOfClass(Frame.class, parent);
        if (owner == null && parent instanceof Frame frame) owner = frame;
        open = new HelpDialog(owner);
        open.setVisible(true);
    }

    private void showTopic(String name) {
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(Theme.BG);
        body.setBorder(BorderFactory.createEmptyBorder(22, 26, 12, 26));
        JLabel heading = new JLabel(name);
        heading.setFont(Theme.font(Font.BOLD, 22));
        heading.setForeground(Theme.INK);
        heading.setAlignmentX(LEFT_ALIGNMENT);
        body.add(heading);
        body.add(javax.swing.Box.createVerticalStrut(14));
        for (JComponent card : topics.get(name).get()) {
            body.add(card);
            body.add(javax.swing.Box.createVerticalStrut(14));
        }
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(Theme.BG);
        wrap.add(body, BorderLayout.NORTH);
        scroll.setViewportView(wrap);
        SwingUtilities.invokeLater(() -> scroll.getVerticalScrollBar().setValue(0));
    }

    // ------------------------------------------------------------------ the guide text

    private static Map<String, Supplier<JComponent[]>> topics() {
        Map<String, Supplier<JComponent[]>> t = new LinkedHashMap<>();
        t.put("Getting started", () -> cards(
            card("The five screens", grid(new String[] {"Screen", "Use it to"},
                    new String[] {"Dashboard", "See the numbers at a glance and jump to common jobs"},
                    new String[] {"Books", "Search the catalog, add a book, change a title or copies"},
                    new String[] {"Members", "Search, add or rename library members"},
                    new String[] {"Circulation", "Request a loan, return a book, manage reservations"},
                    new String[] {"Reports", "See the library figures for the Library date"}),
                notes("Click a name in the sidebar on the left. The three-line button at the top opens and closes the sidebar.")),
            card("Try it in two minutes", howTo(
                    "Choose File > Load sample data. This adds example books, members and loans.",
                    "Open Circulation. Pick a member and a book, then click Request Loan.",
                    "Select that loan in the Loans table and click Return Selected Loan.",
                    "Open Reports and click Refresh Report to see the numbers change.")),
            card("Good to know", notes(
                    "The line at the bottom of the window tells you what happened with your last action.",
                    "Help > Rules in effect shows the limits and fees. Settings (the gear at the bottom of the sidebar) switches between light and dark mode."))));
        t.put("Books", () -> cards(
            card("Add a book", howTo(
                    "Type the ISBN, the title and the number of copies on the right.",
                    "Click Add Book. The new book appears in the table."),
                    notes("Copies must be a whole number from 1 to 999. Anything else shows a message and nothing is saved.")),
            card("Change a book", howTo(
                    "Click the book in the table.",
                    "Change the title or the copies, then click Update Selected."),
                    notes("The ISBN cannot be changed. Click Clear Form to start a new entry.")),
            card("Find a book", notes(
                    "Type part of a title or ISBN and click Search.",
                    "Use Sort by to change the order, and tick On shelf only to hide books with no copy available.",
                    "Refresh reloads the table."))));
        t.put("Members", () -> cards(
            card("Add a member", howTo(
                    "Type the Member ID and the Name, and choose the Type (Student, Faculty or Guest).",
                    "Click Add Member."),
                    notes("The type decides how long a loan can be and the late fee. See Rules in effect.")),
            card("Rename or find a member", notes(
                    "Click a member in the table, change the name, then click Rename Selected.",
                    "The ID and the type cannot be changed.",
                    "Search accepts part of an ID or a name."))));
        t.put("Circulation", () -> cards(
            card("Request a loan", howTo(
                    "Choose the Member and the Book, and enter the number of Days.",
                    "Click Request Loan.",
                    "A message tells you the result: APPROVED, RESERVED (you joined the waiting line) or DENIED with the reason.")),
            card("Return a book", howTo(
                    "In the Loans table, click the loan.",
                    "Click Return Selected Loan. If it is late, the late days and the fee are shown."),
                    notes("Use Show above the table to see all, active or returned loans.")),
            card("Reservations", notes(
                    "The table lists the waiting line for each book, oldest first.",
                    "Cancel Selected Reservation removes the selected person from the line after you confirm.",
                    "Serve Next in Queue for Selected Book gives an available copy to the next person waiting. If nothing can be served, the message says Nothing changed."))));
        t.put("Reports and the date", () -> cards(
            card("Reports", notes(
                    "Shows titles, total copies, copies on the shelf, active and returned loans and waiting reservations.",
                    "Click Refresh Report after you make changes.")),
            card("Library date", notes(
                    "The date at the top right is the date used for loans, returns and reports.",
                    "Click Today to use the real date, or type a date as yyyy-mm-dd and press Enter.",
                    "Change it to a later date to see how late fees are worked out."))));
        t.put("Saving and problems", () -> cards(
            card("Where your data is kept", notes(
                    "With the database connected, everything is saved in MariaDB and is there the next time you open the program.",
                    "In TEMPORARY memory mode, shown in the window title, nothing is saved. Everything is lost when you close the program.")),
            card("If something looks wrong", grid(new String[] {"What you see", "What to do"},
                    new String[] {"A message says nothing was saved", "Read it, fix the value it mentions, and try again"},
                    new String[] {"The loan was RESERVED", "No copy was free. Serve the queue after a return"},
                    new String[] {"Database problem", "Start MySQL in XAMPP, then click Refresh"},
                    new String[] {"Data is gone", "You were in temporary mode. Check the window title"}))));
        return t;
    }

    // ------------------------------------------------------------------ small building blocks

    private static JComponent[] cards(JComponent... cards) {
        return cards;
    }

    private static JComponent card(String heading, JComponent... parts) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        for (int i = 0; i < parts.length; i++) {
            parts[i].setAlignmentX(LEFT_ALIGNMENT);
            panel.add(parts[i]);
            if (i < parts.length - 1) panel.add(javax.swing.Box.createVerticalStrut(10));
        }
        return RulesDialog.section(heading, panel);
    }

    private static JComponent notes(String... lines) {
        return RulesDialog.notes(lines);
    }

    private static JComponent grid(String[] head, String[]... rows) {
        return RulesDialog.grid(head, rows);
    }

    /** Numbered steps to follow in order. */
    private static JComponent howTo(String... steps) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        for (int i = 0; i < steps.length; i++) {
            GridBagConstraints c = new GridBagConstraints();
            c.gridy = i;
            c.anchor = GridBagConstraints.NORTHWEST;
            c.insets = new java.awt.Insets(4, 0, 4, 10);
            panel.add(new RulesDialog.Pill(String.valueOf(i + 1), "other"), c);
            c.gridx = 1;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            c.insets = new java.awt.Insets(4, 0, 4, 0);
            panel.add(RulesDialog.text(steps[i], Theme.INK, 14, Font.PLAIN), c);
        }
        return panel;
    }
}
