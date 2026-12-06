package hostel.ui;

import hostel.model.Applicant;
import hostel.model.Applicant.Status;
import hostel.model.Room;
import hostel.repo.ReadOnlyRepository;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Reports tab for the warden: colourful summary cards, occupancy bar, and occupancy / dues tables (read-only data). */
class ReportPanel extends JPanel implements Refreshable {
    private final List<Room> rooms;
    private final ReadOnlyRepository<Applicant> applicants;
    private final JLabel totalValue = valueLabel(), allottedValue = valueLabel(), waitlistedValue = valueLabel(),
            freeBedsValue = valueLabel(), duesValue = valueLabel();
    private final OccupancyBar occupancyBar = new OccupancyBar();
    private final DefaultTableModel occupancy = UiUtil.readOnlyModel("Room", "Type", "Capacity", "Occupied", "Free");
    private final DefaultTableModel dues = UiUtil.readOnlyModel("ID", "Name", "Room", "Outstanding dues");

    ReportPanel(List<Room> rooms, ReadOnlyRepository<Applicant> applicants) {
        this.rooms = rooms; this.applicants = applicants;

        JPanel cards = new JPanel(new GridLayout(1, 5, 16, 16));
        cards.setOpaque(false);
        cards.add(new StatCard("Applicants", totalValue, Theme.INDIGO));
        cards.add(new StatCard("Allotted", allottedValue, Theme.EMERALD));
        cards.add(new StatCard("Waitlisted", waitlistedValue, Theme.BLUE));
        cards.add(new StatCard("Free beds", freeBedsValue, Theme.SKY));
        cards.add(new StatCard("Outstanding dues", duesValue, Theme.BERRY));
        JPanel north = new JPanel(new BorderLayout(0, 14));
        north.setOpaque(false);
        north.add(cards, BorderLayout.NORTH);
        north.add(occupancyBar, BorderLayout.SOUTH);

        JPanel center = new JPanel(new GridLayout(1, 2, 14, 14));
        center.setOpaque(false);
        center.add(UiUtil.tableCard(UiUtil.table(occupancy, "No rooms."), "Occupancy by room", Theme.FUCHSIA, false));
        center.add(UiUtil.tableCard(UiUtil.table(dues, "No outstanding dues."), "Students with outstanding dues", Theme.BERRY, false));

        setBorder(Theme.PAD);
        setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout(0, 14));
        add(north, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }

    private static JLabel valueLabel() {
        JLabel l = new JLabel("0", SwingConstants.CENTER);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 40f));
        l.setForeground(Color.WHITE);
        return l;
    }

    /** Rounded progress bar: green-to-pink gradient fill on a soft track, with the text readable on both parts. */
    private static final class OccupancyBar extends JComponent {
        private int percent;
        private String text = " ";

        OccupancyBar() { setPreferredSize(new Dimension(100, 40)); }

        void set(int percent, String text) { this.percent = percent; this.text = text; repaint(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth() - 2, h = getHeight() - 4;
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, w, h, h, h);
            g2.setColor(Theme.CARD_BORDER);
            g2.drawRoundRect(0, 0, w, h, h, h);
            int fill = Math.max(h, w * percent / 100);
            g2.setPaint(new LinearGradientPaint(0, 0, w, 0, new float[]{0f, 0.35f, 0.7f, 1f},
                    new Color[]{Theme.TEAL, Theme.BLUE, Theme.VIOLET, Theme.FUCHSIA}));
            g2.fillRoundRect(0, 0, fill, h, h, h);
            g2.setFont(getFont().deriveFont(Font.BOLD, 14.5f));
            FontMetrics fm = g2.getFontMetrics();
            int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
            Shape old = g2.getClip();
            g2.clipRect(0, 0, fill, h);                                 // white text over the coloured fill
            g2.setColor(Color.WHITE);
            g2.drawString(text, 18, ty);
            g2.setClip(old);
            g2.clipRect(fill, 0, w - fill + 1, h);                      // dark text over the empty track
            g2.setColor(Theme.TEXT);
            g2.drawString(text, 18, ty);
            g2.dispose();
        }
    }

    /** Gradient tile with a big white number and a caption. */
    private static final class StatCard extends JPanel {
        private final Color color;

        StatCard(String caption, JLabel value, Color color) {
            super(new BorderLayout());
            this.color = color;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(24, 10, 20, 10));
            JLabel label = new JLabel(caption, SwingConstants.CENTER);
            label.setForeground(new Color(255, 255, 255, 230));
            label.setFont(label.getFont().deriveFont(Font.BOLD, 15f));
            add(value, BorderLayout.CENTER);
            add(label, BorderLayout.SOUTH);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth() - 4, h = getHeight() - 4;
            g2.setColor(Theme.tint(color, 50));                        // coloured shadow
            g2.fillRoundRect(3, 6, w - 4, h - 2, 28, 28);
            g2.setPaint(new GradientPaint(0, 0, Theme.shiftHue(color, -0.03f), w, h, Theme.shiftHue(color, 0.1f)));
            g2.fillRoundRect(0, 0, w, h, 28, 28);
            Shape old = g2.getClip();
            g2.clip(new java.awt.geom.RoundRectangle2D.Float(0, 0, w, h, 28, 28));
            g2.setColor(new Color(255, 255, 255, 46));
            g2.fillOval(w - 80, -40, 130, 130);
            g2.fillOval(-30, h - 40, 90, 90);
            g2.setClip(old);
            g2.dispose();
        }
    }

    @Override public void refresh() {
        occupancy.setRowCount(0);
        int beds = 0, used = 0;
        for (Room r : rooms) {
            beds += r.getCapacity(); used += r.getOccupied();
            occupancy.addRow(new Object[]{r.getRoomNo(), r.getType(), r.getCapacity(), r.getOccupied(), r.freeBeds()});
        }
        double totalOutstanding = 0;
        int total = 0, allotted = 0, waitlisted = 0;
        dues.setRowCount(0);
        for (Applicant a : applicants.findAll()) {
            total++;
            if (a.getStatus() == Status.WAITLISTED) waitlisted++;
            if (a.getStatus() != Status.ALLOCATED) continue;
            allotted++;
            if (a.getOutstandingDues() <= 0) continue;
            totalOutstanding += a.getOutstandingDues();
            dues.addRow(new Object[]{a.getId(), a.getName(), a.getRoomNo(), UiUtil.money(a.getOutstandingDues())});
        }
        int percent = beds == 0 ? 0 : (int) Math.round(used * 100.0 / beds);
        totalValue.setText(String.valueOf(total));
        allottedValue.setText(String.valueOf(allotted));
        waitlistedValue.setText(String.valueOf(waitlisted));
        freeBedsValue.setText(String.valueOf(beds - used));
        duesValue.setText(UiUtil.money(totalOutstanding));
        occupancyBar.set(percent, "Occupancy: " + used + " of " + beds + " beds (" + percent + "%)");
    }
}
