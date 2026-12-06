package hostel.ui;

import hostel.service.ValidationException;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.regex.Pattern;

/** Shared Swing helpers so the panels do not repeat layout, table, button and validation-feedback code. */
final class UiUtil {
    private UiUtil() {}

    // ---------- tables ----------

    static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
    }

    /** Striped, sortable table that shows a friendly hint when it has no rows. */
    static JTable table(DefaultTableModel model, String emptyText) {
        JTable t = new JTable(model) {
            @Override public Component prepareRenderer(TableCellRenderer renderer, int row, int col) {
                Component c = super.prepareRenderer(renderer, row, col);
                if (!isRowSelected(row)) {
                    Color stripe = (Color) getClientProperty("stripe");
                    c.setBackground(row % 2 == 0 ? Color.WHITE : stripe != null ? stripe : Theme.STRIPE);
                }
                return c;
            }
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getRowCount() > 0) return;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(Theme.MUTED);
                g2.setFont(getFont().deriveFont(Font.ITALIC, 15f));
                int w = g2.getFontMetrics().stringWidth(emptyText);
                g2.drawString(emptyText, Math.max(10, (getWidth() - w) / 2), 70);
                g2.dispose();
            }
        };
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setRowHeight(38);
        t.setAutoCreateRowSorter(true);
        t.setFillsViewportHeight(true);
        t.setShowVerticalLines(false);
        t.setGridColor(new Color(0xEEF1FB));
        t.setIntercellSpacing(new Dimension(0, 1));
        t.getTableHeader().setReorderingAllowed(false);
        tint(t, Theme.PRIMARY);
        return t;
    }

    /** Gives a table a bright gradient header, pastel stripes and a soft selection colour, all in the page colour. */
    static void tint(JTable t, Color accent) {
        t.putClientProperty("stripe", Theme.mix(accent, Color.WHITE, 0.93));
        t.setSelectionBackground(Theme.mix(accent, Color.WHITE, 0.74));
        t.setSelectionForeground(Theme.TEXT);
        t.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                                     boolean focus, int row, int col) {
                super.getTableCellRendererComponent(table, value, false, false, row, col);
                int last = Math.max(1, table.getColumnCount() - 1);
                setOpaque(true);
                setBackground(Theme.mix(accent, Theme.shiftHue(accent, 0.1f), (double) col / last));   // colour sweeps across the header
                setForeground(Color.WHITE);
                setFont(table.getFont().deriveFont(Font.BOLD, 13f));
                setBorder(BorderFactory.createEmptyBorder(12, 6, 12, 0));
                setHorizontalAlignment(SwingConstants.LEFT);
                return this;
            }
        });
    }

    /** Preferred column widths in pixels (the table still shrinks them to fit the window). */
    static void columnWidths(JTable table, int... widths) {
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
    }

    /** Id (column 0) of the selected row; throws a ValidationException if nothing is selected. */
    static int selectedId(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) throw new ValidationException("Select a row in the table first.");
        return (Integer) table.getModel().getValueAt(table.convertRowIndexToModel(row), 0);
    }

    /** Shows a column's text as a coloured pill (e.g. ALLOCATED in green, REJECTED in red). */
    static void badgeColumn(JTable table, String columnName) { badgeColumn(table, columnName, Theme::statusColor); }

    static void badgeColumn(JTable table, String columnName, Function<String, Color> colorOf) {
        table.getColumn(columnName).setCellRenderer(new DefaultTableCellRenderer() {
            private Color pill;

            @Override public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                                     boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                Color color = value == null ? null : colorOf.apply(value.toString());
                pill = color != null && !selected ? color : null;
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(pill != null ? t.getFont().deriveFont(Font.BOLD, 12f) : t.getFont());
                if (pill != null) setForeground(Theme.deep(pill));
                return this;
            }

            @Override protected void paintComponent(Graphics g) {
                if (pill == null) { super.paintComponent(g); return; }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRect(0, 0, getWidth(), getHeight());
                int textWidth = getFontMetrics(getFont()).stringWidth(getText()) + 18;
                int height = getHeight() - 10;
                g2.setColor(Theme.tint(pill, 58));
                g2.fillRoundRect((getWidth() - textWidth) / 2, 5, textWidth, height, height, height);
                g2.setColor(Theme.tint(pill, 150));
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect((getWidth() - textWidth) / 2, 5, textWidth, height, height, height);
                g2.dispose();
                setOpaque(false);
                super.paintComponent(g);
                setOpaque(true);
            }
        });
    }

    /** Rank column: gold, silver and bronze medals for the top three, soft round badges for the rest, a dash if not ranked. */
    static void rankColumn(JTable table, String columnName, Color accent) {
        table.getColumn(columnName).setCellRenderer(new DefaultTableCellRenderer() {
            private int rank;
            private Color row = Color.WHITE;

            @Override public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                                     boolean focus, int r, int c) {
                super.getTableCellRendererComponent(t, value, selected, focus, r, c);
                String text = value == null ? "" : value.toString();
                try { rank = Integer.parseInt(text); } catch (NumberFormatException e) { rank = 0; }
                row = getBackground();
                setHorizontalAlignment(SwingConstants.CENTER);
                setForeground(rank == 0 ? Theme.MUTED : rank <= 3 ? Color.WHITE : new Color(0x2B2250));
                setFont(t.getFont().deriveFont(Font.BOLD, 14f));
                return this;
            }

            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(row);
                g2.fillRect(0, 0, getWidth(), getHeight());
                if (rank > 0) {
                    int d = Math.min(getHeight() - 8, 28), x = (getWidth() - d) / 2, y = (getHeight() - d) / 2;
                    Color medal = rank == 1 ? Theme.FIRST : rank == 2 ? Theme.SECOND : rank == 3 ? Theme.THIRD
                            : Theme.mix(accent, Color.WHITE, 0.35);
                    g2.setColor(Theme.tint(medal, 70));
                    g2.fillOval(x - 2, y, d + 4, d + 4);          // soft shadow
                    g2.setPaint(new GradientPaint(0, y, Theme.mix(medal, Color.WHITE, 0.3), 0, y + d, medal));
                    g2.fillOval(x, y, d, d);
                    g2.setColor(new Color(255, 255, 255, 190));
                    g2.setStroke(new BasicStroke(1.6f));
                    g2.drawOval(x + 1, y + 1, d - 2, d - 2);
                }
                g2.dispose();
                setOpaque(false);
                super.paintComponent(g);
                setOpaque(true);
            }
        });
    }

    /** A white card holding a table (and optionally a live search box that filters rows as you type). */
    static Card tableCard(JTable table, String title, Color accent, boolean withSearch) {
        tint(table, accent);
        Card card = new Card(title).accent(accent);
        card.setLayout(new BorderLayout(0, 8));
        if (withSearch) card.add(searchBar(table), BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.CARD_BORDER));
        scroll.getViewport().setBackground(Color.WHITE);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private static JPanel searchBar(JTable table) {
        HintTextField search = new HintTextField(22, "Type to filter the table");
        @SuppressWarnings("unchecked")
        TableRowSorter<TableModel> sorter = (TableRowSorter<TableModel>) table.getRowSorter();
        search.getDocument().addDocumentListener(onChange(() -> {
            String q = search.getText().trim();
            sorter.setRowFilter(q.isEmpty() ? null : RowFilter.regexFilter("(?i)" + Pattern.quote(q)));
        }));
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(searchLabel.getFont().deriveFont(Font.BOLD));
        searchLabel.setForeground(Theme.MUTED);
        bar.add(searchLabel);
        bar.add(search);
        return bar;
    }

    // ---------- forms ----------

    /** Builds a titled card form from alternating label / field arguments. */
    static Card form(String title, Object... labelsAndFields) {
        Card form = new Card(title);
        form.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(7, 2, 7, 6); c.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < labelsAndFields.length; i += 2) {
            c.gridy = i / 2;
            c.gridx = 0; c.fill = GridBagConstraints.NONE; c.weightx = 0;
            JLabel label = new JLabel((String) labelsAndFields[i]);
            label.setForeground(Theme.TEXT);
            label.setFont(label.getFont().deriveFont(Font.BOLD, 13f));
            form.add(label, c);
            c.gridx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1;
            form.add((JComponent) labelsAndFields[i + 1], c);
        }
        return form;
    }

    /** Form card with its buttons underneath, pinned to the top of the left side of a screen. */
    static JPanel withButtons(JPanel form, JButton... buttons) {
        JPanel box = new JPanel(new BorderLayout());
        box.setOpaque(false);
        box.add(form, BorderLayout.CENTER);
        box.add(buttonBar(buttons), BorderLayout.SOUTH);
        JPanel pinned = new JPanel(new BorderLayout());
        pinned.setOpaque(false);
        pinned.add(box, BorderLayout.NORTH);
        return pinned;
    }

    static JPanel buttonBar(JButton... buttons) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        p.setOpaque(false);
        for (JButton b : buttons) p.add(b);
        return p;
    }

    // ---------- validation feedback ----------

    /** Red outline on a field with a problem; restores the normal border when the problem is fixed. */
    static void mark(JComponent field, boolean error) {
        if (field.getClientProperty("normalBorder") == null) field.putClientProperty("normalBorder", field.getBorder());
        field.setBorder(error ? BorderFactory.createLineBorder(Theme.DANGER, 2)
                              : (Border) field.getClientProperty("normalBorder"));
    }

    /** The red outline disappears as soon as the user starts correcting the field. */
    static void clearMarkOnEdit(JTextComponent... fields) {
        for (JTextComponent f : fields) f.getDocument().addDocumentListener(onChange(() -> mark(f, false)));
    }

    /** Checks every field (not just the first) so all problems are outlined in red at once. */
    static final class FormCheck {
        private final List<String> errors = new ArrayList<>();
        private JComponent firstBad;

        <T> T check(JComponent field, Supplier<T> rule) {
            try {
                T value = rule.get();
                mark(field, false);
                return value;
            } catch (ValidationException ex) {
                mark(field, true);
                if (firstBad == null) firstBad = field;
                errors.add(ex.getMessage());
                return null;
            }
        }

        /** Throws one ValidationException describing the problems, and focuses the first bad field. */
        void finish() {
            if (errors.isEmpty()) return;
            firstBad.requestFocusInWindow();
            String more = errors.size() > 1 ? "  (+" + (errors.size() - 1) + " more field(s) highlighted)" : "";
            throw new ValidationException(errors.get(0) + more);
        }
    }

    static DocumentListener onChange(Runnable action) {
        return new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { action.run(); }
            @Override public void removeUpdate(DocumentEvent e) { action.run(); }
            @Override public void changedUpdate(DocumentEvent e) { action.run(); }
        };
    }

    // ---------- buttons and messages ----------

    /** Secondary (outlined) button. */
    static JButton button(String text, Runnable action) { return make(text, Theme.PRIMARY, true, action); }
    static JButton primary(String text, Runnable action) { return make(text, Theme.PRIMARY, false, action); }
    static JButton success(String text, Runnable action) { return make(text, Theme.EMERALD, false, action); }
    static JButton danger(String text, Runnable action) { return make(text, Theme.BERRY, false, action); }
    /** Solid button in the colour of the current page. */
    static JButton accent(String text, Color color, Runnable action) { return make(text, color, false, action); }

    /** Every button shows validation errors in the status bar, so no panel needs its own try/catch. */
    private static JButton make(String text, Color color, boolean outlined, Runnable action) {
        AppButton b = new AppButton(text, color, outlined);
        b.addActionListener(e -> {
            try { action.run(); }
            catch (ValidationException ex) { status(b, ex.getMessage(), true); }
        });
        return b;
    }

    /** Success / error messages appear in the status bar at the bottom of the window (no pop-up to dismiss). */
    static void status(Component source, String message, boolean error) {
        Container shell = SwingUtilities.getAncestorOfClass(AppShell.class, source);
        if (shell instanceof AppShell appShell) appShell.showStatus(message, error);
        else if (GraphicsEnvironment.isHeadless()) System.out.println((error ? "ERROR: " : "OK: ") + message);
        else JOptionPane.showMessageDialog(source, message, error ? "Problem" : "Done",
                error ? JOptionPane.ERROR_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
    }

    static void info(Component parent, String message) { status(parent, message, false); }

    /** Destructive actions still ask first. */
    static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Please confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    static String money(double amount) { return String.format("%,.0f", amount); }
}
