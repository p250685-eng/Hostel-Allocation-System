package hostel.ui;

import hostel.AppContext;

import javax.swing.*;
import java.awt.*;

/** The application window; all the content lives in AppShell. */
public class MainFrame extends JFrame {

    /** Applies the theme first (it must run before any component exists), then opens the window. */
    public static void launch(AppContext ctx) {
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            new MainFrame(ctx).setVisible(true);
        });
    }

    private MainFrame(AppContext ctx) {
        super("Hostel Accommodation Allocation System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(new AppShell(ctx));
        setSize(1340, 800);
        setMinimumSize(new Dimension(1120, 680));
        setLocationRelativeTo(null);
    }
}
