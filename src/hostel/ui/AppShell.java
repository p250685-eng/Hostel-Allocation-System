package hostel.ui;

import hostel.AppContext;
import hostel.ui.Session.Role;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * The whole window content: dark sidebar with coloured navigation, a gradient banner that changes colour per page,
 * the page itself, and a status bar for feedback. Kept separate from the JFrame so it can also be rendered in tests.
 */
final class AppShell extends JPanel {

    /** One page of the application: its look, who may open it, and its navigation button. */
    private static final class Page {
        final String title, subtitle;
        final Color accent;
        final Icons.Kind icon;
        final JPanel panel;
        final Set<Role> roles;
        NavButton nav;

        Page(String title, String subtitle, Color accent, Icons.Kind icon, JPanel panel, Set<Role> roles) {
            this.title = title; this.subtitle = subtitle; this.accent = accent;
            this.icon = icon; this.panel = panel; this.roles = roles;
        }
    }

    private final Session session = new Session();
    private final List<Page> pages = new ArrayList<>();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final JComboBox<Role> roleBox = new JComboBox<>(Role.values());
    private final Banner banner = new Banner();
    private final JPanel statusBar = new JPanel(new BorderLayout());
    private final JLabel statusLabel = new JLabel();
    private final Timer statusTimer = new Timer(7000, e -> resetStatus());
    private int current = -1;

    AppShell(AppContext ctx) {
        super(new BorderLayout());
        pages.add(new Page("Applications", "Apply for a hostel room: students submit details, preferences and documents.",
                Theme.INDIGO, Icons.Kind.APPLY, new ApplicantPanel(ctx.applicants, ctx.allocation, session), EnumSet.of(Role.WARDEN, Role.STUDENT)));
        pages.add(new Page("Allocation", "Set the rules, generate a fair ranking, and let the warden approve it.",
                Theme.VIOLET, Icons.Kind.RANK, new AllocationPanel(ctx.allocation, ctx.eligibility, session), EnumSet.of(Role.WARDEN)));
        pages.add(new Page("Dues & Payment", "Allotted students see their room and pay hostel dues online.",
                Theme.EMERALD, Icons.Kind.COIN, new PaymentPanel(ctx.applicants, ctx.payments), EnumSet.of(Role.WARDEN, Role.STUDENT)));
        pages.add(new Page("Maintenance", "Report problems in your room and track them until they are fixed.",
                Theme.SKY, Icons.Kind.WRENCH, new MaintenancePanel(ctx.maintenance, ctx.rooms, session), EnumSet.of(Role.WARDEN, Role.STUDENT)));
        pages.add(new Page("Visitors", "Guards log visitors, exits and late entries after curfew.",
                Theme.TEAL, Icons.Kind.PERSON, new VisitorPanel(ctx.visitors, ctx.applicants, session), EnumSet.of(Role.WARDEN, Role.GUARD)));
        pages.add(new Page("Reports", "See how full the hostel is and who still owes money.",
                Theme.FUCHSIA, Icons.Kind.CHART, new ReportPanel(ctx.rooms, ctx.applicants), EnumSet.of(Role.WARDEN)));

        for (int i = 0; i < pages.size(); i++) {
            Page page = pages.get(i);
            cards.add(page.panel, page.title);
            int index = i;
            page.nav = new NavButton(page.title, Icons.badge(page.icon, page.accent, 34), page.accent);
            page.nav.addActionListener(e -> showPage(index));
        }
        cards.setBackground(Theme.BACKGROUND);

        roleBox.setToolTipText("Choose who is using the system. The role decides which pages open and whether personal data is masked.");
        roleBox.addActionListener(e -> {
            session.setRole((Role) roleBox.getSelectedItem());
            applyRole();
            showStatus("Logged in as " + session.getRole() + (session.isWarden() ? "" : ". Personal data is masked for this role."), false);
        });

        JPanel content = new JPanel(new BorderLayout());
        content.add(banner, BorderLayout.NORTH);
        content.add(cards, BorderLayout.CENTER);
        content.add(buildStatusBar(), BorderLayout.SOUTH);
        add(buildSidebar(), BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        statusTimer.setRepeats(false);
        showPage(0);
    }

    // ---------- sidebar ----------

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new LinearGradientPaint(0, 0, getWidth() * 0.4f, getHeight(), new float[]{0f, 0.55f, 1f},
                        new Color[]{Theme.SIDEBAR_TOP, Theme.SIDEBAR_MID, Theme.SIDEBAR_BOTTOM}));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 22));      // decorative bubbles
                g2.fillOval(-60, getHeight() - 220, 200, 200);
                g2.fillOval(getWidth() - 90, getHeight() - 330, 150, 150);
                g2.setColor(new Color(120, 220, 255, 45));
                g2.fillOval(getWidth() - 70, 60, 110, 110);
                g2.dispose();
            }
        };
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setOpaque(false);
        sidebar.setPreferredSize(new Dimension(230, 0));

        JLabel logo = new JLabel("Hostel", Icons.badge(Icons.Kind.HOME, Theme.SKY, 48), SwingConstants.LEFT);
        logo.setIconTextGap(12);
        logo.setForeground(Color.WHITE);
        logo.setFont(logo.getFont().deriveFont(Font.BOLD, 24f));
        logo.setBorder(BorderFactory.createEmptyBorder(22, 20, 4, 10));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel tagline = new JLabel("Accommodation Allocation");
        tagline.setForeground(new Color(0xF3E8FF));
        tagline.setBorder(BorderFactory.createEmptyBorder(0, 24, 22, 10));
        tagline.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(logo);
        sidebar.add(tagline);

        for (Page page : pages) {
            page.nav.setAlignmentX(Component.LEFT_ALIGNMENT);
            sidebar.add(page.nav);
            sidebar.add(Box.createVerticalStrut(4));
        }
        sidebar.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("Software Design & Analysis");
        footer.setForeground(new Color(0xE9D5FF));
        footer.setFont(footer.getFont().deriveFont(12f));
        footer.setBorder(BorderFactory.createEmptyBorder(0, 24, 18, 10));
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(footer);
        return sidebar;
    }

    // ---------- banner ----------

    /** Gradient header in the colour of the open page, with the page title and the role selector. */
    private final class Banner extends JPanel {
        private Color accent = Theme.INDIGO;
        private final JLabel title = new JLabel(), subtitle = new JLabel();

        Banner() {
            super(new BorderLayout());
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(20, 28, 24, 22));
            title.setForeground(Color.WHITE);
            title.setFont(title.getFont().deriveFont(Font.BOLD, 32f));
            subtitle.setForeground(new Color(255, 255, 255, 240));
            subtitle.setFont(subtitle.getFont().deriveFont(15f));
            JPanel text = new JPanel(new GridLayout(2, 1, 0, 2));
            text.setOpaque(false);
            text.add(title);
            text.add(subtitle);

            JLabel who = new JLabel("Logged in as");
            who.setForeground(Color.WHITE);
            who.setFont(who.getFont().deriveFont(Font.BOLD));
            JPanel role = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
            role.setOpaque(false);
            role.add(who);
            role.add(roleBox);
            add(text, BorderLayout.WEST);
            add(role, BorderLayout.EAST);
        }

        void show(Page page) {
            accent = page.accent;
            title.setText(page.title);
            subtitle.setText(page.subtitle);
            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new LinearGradientPaint(0, 0, getWidth(), getHeight() * 1.6f, new float[]{0f, 0.5f, 1f},
                    new Color[]{Theme.shiftHue(accent, -0.04f), accent, Theme.shiftHue(accent, 0.12f)}));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(new Color(255, 255, 255, 40));          // decorative circles
            g2.fillOval(getWidth() - 260, -90, 260, 260);
            g2.fillOval(getWidth() - 140, 30, 150, 150);
            g2.fillOval(getWidth() / 2, -70, 120, 120);
            g2.setColor(new Color(150, 230, 255, 70));
            g2.fillOval(getWidth() / 2 + 150, 40, 70, 70);
            Color[] rainbow = {Theme.SKY, Theme.BLUE, Theme.INDIGO, Theme.VIOLET, Theme.FUCHSIA, Theme.TEAL, Theme.EMERALD};
            int seg = Math.max(1, getWidth() / rainbow.length + 1);   // bright stripe along the bottom edge
            for (int i = 0; i < rainbow.length; i++) {
                g2.setColor(rainbow[i]);
                g2.fillRect(i * seg, getHeight() - 5, seg, 5);
            }
            g2.dispose();
        }
    }

    // ---------- status bar ----------

    private JPanel buildStatusBar() {
        statusBar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        statusBar.add(statusLabel, BorderLayout.CENTER);
        resetStatus();
        return statusBar;
    }

    /** Called by the panels (through UiUtil) to give feedback: green for success, red for problems. */
    void showStatus(String message, boolean error) {
        statusLabel.setText(message);
        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.BOLD, 15f));
        statusLabel.setForeground(error ? Color.WHITE : new Color(0x065F46));
        statusBar.setBackground(error ? Theme.BERRY : Theme.SUCCESS_BG);
        statusTimer.restart();
    }

    private void resetStatus() {
        statusLabel.setText("Ready. Fields marked * are required.");
        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.PLAIN));
        statusLabel.setForeground(Theme.MUTED);
        statusBar.setBackground(Color.WHITE);
    }

    // ---------- navigation ----------

    void showPage(int index) {
        current = index;
        Page page = pages.get(index);
        cardLayout.show(cards, page.title);
        banner.show(page);
        for (Page p : pages) p.nav.setCurrent(p == page);
        ((Refreshable) page.panel).refresh();
    }

    /** Pages the current role may not use are greyed out; if the open page is one of them, jump to the first allowed page. */
    private void applyRole() {
        int firstAllowed = -1;
        for (int i = 0; i < pages.size(); i++) {
            Page p = pages.get(i);
            boolean allowed = p.roles.contains(session.getRole());
            p.nav.setEnabled(allowed);
            p.nav.setToolTipText(allowed ? null : "Not available for the " + session.getRole() + " role");
            if (allowed && firstAllowed < 0) firstAllowed = i;
        }
        showPage(pages.get(current).roles.contains(session.getRole()) ? current : firstAllowed);
    }
}
