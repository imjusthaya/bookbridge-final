package bookbridge.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JSpinner;
import javax.swing.SwingConstants;
import javax.swing.JScrollBar;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicSpinnerUI;
import javax.swing.plaf.basic.BasicTextFieldUI;
import javax.swing.plaf.basic.ComboPopup;

/** Flat, white versions of the drop-down list and the number spinner, to match the rest of the screens. */
final class FlatControls {
    private FlatControls() { }

    /** A small chevron or triangle button used inside the drop-down and the spinner. */
    private static JButton arrowButton(int direction, boolean chevron) {
        JButton button = new JButton() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                if (getModel().isRollover()) {
                    g.setColor(Theme.HOVER);
                    g.fillRect(0, 0, w, h);
                }
                g.setColor(Theme.MUTED);
                int cx = w / 2;
                int cy = h / 2;
                if (chevron) {
                    g.setStroke(new java.awt.BasicStroke(1.8f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
                    g.drawLine(cx - 4, cy - 2, cx, cy + 2);
                    g.drawLine(cx, cy + 2, cx + 4, cy - 2);
                } else {
                    int half = 3;
                    int[] xs = {cx - half, cx + half, cx};
                    int[] ys = direction == SwingConstants.NORTH
                            ? new int[] {cy + 2, cy + 2, cy - 2} : new int[] {cy - 2, cy - 2, cy + 2};
                    g.fillPolygon(xs, ys, 3);
                }
                g.dispose();
            }
        };
        button.setBorder(BorderFactory.createEmptyBorder());
        button.setContentAreaFilled(false);
        button.setFocusable(false);
        button.setRolloverEnabled(true);
        button.setPreferredSize(new Dimension(26, 18));
        return button;
    }

    /** White drop-down with a thin border and a chevron. */
    static final class ComboUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            return arrowButton(SwingConstants.SOUTH, true);
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            g.setColor(Color.WHITE);
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup popup = new BasicComboPopup(comboBox);
            popup.setBorder(BorderFactory.createLineBorder(Theme.LINE_STRONG));
            return popup;
        }
    }

    /** White number box with small up and down triangles. */
    static final class SpinnerUI extends BasicSpinnerUI {
        @Override
        protected Component createNextButton() {
            JButton button = arrowButton(SwingConstants.NORTH, false);
            button.setName("Spinner.nextButton");
            installNextButtonListeners(button);
            return button;
        }

        @Override
        protected Component createPreviousButton() {
            JButton button = arrowButton(SwingConstants.SOUTH, false);
            button.setName("Spinner.previousButton");
            installPreviousButtonListeners(button);
            return button;
        }

        @Override
        protected JComponent createEditor() {
            JComponent editor = super.createEditor();
            if (editor instanceof JSpinner.DefaultEditor def) {
                def.setBorder(BorderFactory.createEmptyBorder());
                def.getTextField().setUI(new BasicTextFieldUI());   // plain: no extra inner box
                def.getTextField().setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 4));
                def.getTextField().setBackground(Color.WHITE);
            }
            return editor;
        }
    }

    /** A slim scroll bar with a rounded thumb and no arrow buttons. */
    static final class ScrollUI extends BasicScrollBarUI {
        private static JButton nothing() {
            JButton button = new JButton();
            Dimension zero = new Dimension(0, 0);
            button.setPreferredSize(zero);
            button.setMinimumSize(zero);
            button.setMaximumSize(zero);
            button.setFocusable(false);
            return button;
        }

        @Override protected JButton createDecreaseButton(int orientation) { return nothing(); }
        @Override protected JButton createIncreaseButton(int orientation) { return nothing(); }

        @Override
        public Dimension getPreferredSize(JComponent c) {
            return scrollbar.getOrientation() == JScrollBar.VERTICAL ? new Dimension(14, 48) : new Dimension(48, 14);
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle bounds) {
            g.setColor(Color.WHITE);
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }

        @Override
        protected void paintThumb(Graphics graphics, JComponent c, Rectangle bounds) {
            if (bounds.isEmpty() || !scrollbar.isEnabled()) return;
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(isThumbRollover() ? Theme.MUTED : Theme.LINE_STRONG);
            g.fillRoundRect(bounds.x + 3, bounds.y + 3, bounds.width - 6, bounds.height - 6, 8, 8);
            g.dispose();
        }
    }
}
