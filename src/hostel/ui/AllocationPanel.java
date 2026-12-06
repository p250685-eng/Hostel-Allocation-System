package hostel.ui;

import hostel.service.AllocationService;
import hostel.service.AllocationService.Proposal;
import hostel.service.CgpaDistanceRule;
import hostel.service.ValidationException;
import hostel.service.Validator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Allocation tab: office sets criteria, system drafts a ranking, warden reviews and approves. */
class AllocationPanel extends JPanel implements Refreshable {
    private final AllocationService allocation;
    private final CgpaDistanceRule criteria;
    private final Session session;
    private final HintTextField minCgpa = new HintTextField(5, "0-4"), minDistance = new HintTextField(5, "km");
    private final DefaultTableModel model = UiUtil.readOnlyModel(
            "Rank", "ID", "Name", "CGPA", "Distance (km)", "Merit score", "Preference", "Proposed room", "Remark");
    private final JTable table = UiUtil.table(model, "Press \"Generate ranking\" to see the draft allocation.");
    private final JLabel summary = new JLabel(" ");
    private final JButton approve = UiUtil.success("Approve & publish allocation", this::approveDraft);
    private List<Proposal> draft = new ArrayList<>();

    AllocationPanel(AllocationService allocation, CgpaDistanceRule criteria, Session session) {
        this.allocation = allocation; this.criteria = criteria; this.session = session;
        minCgpa.setText("2.0");
        minDistance.setText("10");

        JComponent steps = new StepsBar();
        Card top = new Card("Eligibility criteria and merit rule").accent(Theme.VIOLET);
        top.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 2));
        top.add(new JLabel("Minimum CGPA:")); top.add(minCgpa);
        top.add(new JLabel("Minimum distance (km):")); top.add(minDistance);
        top.add(UiUtil.button("Apply criteria", this::applyCriteria));
        JLabel rule = new JLabel("   Merit rule: " + allocation.describeMeritRule());
        rule.setForeground(Theme.MUTED);
        top.add(rule);
        UiUtil.clearMarkOnEdit(minCgpa, minDistance);

        JPanel north = new JPanel(new BorderLayout(0, 4));
        north.add(steps, BorderLayout.NORTH);
        north.add(top, BorderLayout.CENTER);

        UiUtil.badgeColumn(table, "Remark");
        UiUtil.rankColumn(table, "Rank", Theme.VIOLET);
        UiUtil.columnWidths(table, 45, 35, 120, 50, 90, 80, 85, 100, 190);
        summary.setFont(summary.getFont().deriveFont(Font.BOLD, 15f));
        summary.setForeground(Theme.VIOLET);
        JPanel south = new JPanel(new BorderLayout());
        south.add(UiUtil.buttonBar(UiUtil.accent("Generate ranking", Theme.VIOLET, this::generateDraft), approve), BorderLayout.WEST);
        south.add(summary, BorderLayout.CENTER);

        setBorder(Theme.PAD);
        setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout(10, 10));
        add(north, BorderLayout.NORTH);
        add(UiUtil.tableCard(table, "Ranked draft", Theme.VIOLET, false), BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
        updateApproveButton();
    }

    /** The three-step flow drawn as numbered coloured chips joined by arrows. */
    private static final class StepsBar extends JComponent {
        private static final String[] LABELS = {"Set the criteria", "Generate the ranking", "Warden approves"};
        private static final Color[] COLORS = {Theme.BLUE, Theme.VIOLET, Theme.EMERALD};

        StepsBar() { setPreferredSize(new Dimension(100, 46)); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(getFont().deriveFont(Font.BOLD, 14.5f));
            FontMetrics fm = g2.getFontMetrics();
            int h = 38, y = 2, x = 2;
            for (int i = 0; i < LABELS.length; i++) {
                int w = fm.stringWidth(LABELS[i]) + 66;
                g2.setColor(Theme.tint(COLORS[i], 50));
                g2.fillRoundRect(x + 1, y + 3, w, h, h, h);
                g2.setPaint(new GradientPaint(x, y, COLORS[i], x + w, y, Theme.shiftHue(COLORS[i], 0.08f)));
                g2.fillRoundRect(x, y, w, h, h, h);
                g2.setColor(Color.WHITE);
                g2.fillOval(x + 6, y + 6, h - 12, h - 12);
                g2.setColor(COLORS[i]);
                String n = String.valueOf(i + 1);
                g2.drawString(n, x + 6 + (h - 12 - fm.stringWidth(n)) / 2, y + (h - fm.getHeight()) / 2 + fm.getAscent());
                g2.setColor(Color.WHITE);
                g2.drawString(LABELS[i], x + h + 6, y + (h - fm.getHeight()) / 2 + fm.getAscent());
                x += w;
                if (i < LABELS.length - 1) {
                    g2.setColor(Theme.MUTED);
                    g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(x + 10, y + h / 2, x + 28, y + h / 2);
                    g2.drawLine(x + 22, y + h / 2 - 6, x + 28, y + h / 2);
                    g2.drawLine(x + 22, y + h / 2 + 6, x + 28, y + h / 2);
                    x += 38;
                }
            }
            g2.dispose();
        }
    }

    private void applyCriteria() {
        UiUtil.FormCheck check = new UiUtil.FormCheck();
        Double cgpa = check.check(minCgpa, () -> Validator.number("Minimum CGPA", minCgpa.getText(), 0, 4));
        Double km = check.check(minDistance, () -> Validator.number("Minimum distance", minDistance.getText(), 0, 2000));
        check.finish();
        criteria.set(cgpa, km);
        UiUtil.info(this, "Criteria saved. Generate the ranking again to use them.");
    }

    private void generateDraft() {
        draft = allocation.draftAllocation();
        model.setRowCount(0);
        int rank = 1, placed = 0, waitlisted = 0, rejected = 0;
        for (Proposal p : draft) {
            model.addRow(new Object[]{p.eligible ? rank++ : "-", p.applicant.getId(), p.applicant.getName(),
                    p.applicant.getCgpa(), p.applicant.getDistanceKm(), p.score, p.applicant.getRoomPreference(),
                    p.room == null ? "-" : p.room.getRoomNo(), p.remark});
            if (!p.eligible) rejected++;
            else if (p.room == null) waitlisted++;
            else placed++;
        }
        summary.setText("   Draft: " + placed + " will be allotted, " + waitlisted + " waitlisted, " + rejected + " not eligible.");
        updateApproveButton();
        if (draft.isEmpty()) UiUtil.info(this, "No pending applicants to rank.");
    }

    private void approveDraft() {
        if (draft.isEmpty()) throw new ValidationException("Generate a ranking first.");
        if (!UiUtil.confirm(this, "Approve this allocation for " + draft.size() + " applicants?")) return;
        allocation.approve(draft);
        draft = new ArrayList<>();
        model.setRowCount(0);
        summary.setText(" ");
        updateApproveButton();
        UiUtil.info(this, "Allocation approved. Allotted students can now see their room and pay dues.");
    }

    /** Only the warden may approve, and only when there is a draft to approve. */
    private void updateApproveButton() { approve.setEnabled(session.isWarden() && !draft.isEmpty()); }

    @Override public void refresh() { updateApproveButton(); }
}
