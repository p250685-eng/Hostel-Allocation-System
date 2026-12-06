package hostel.ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.FontUIResource;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** One place for the colour palette, fonts and look-and-feel, so every screen looks lively and consistent. */
final class Theme {
    // Bright, saturated palette: every page has its own colour.
    static final Color INDIGO = new Color(0x5B5BFF);
    static final Color VIOLET = new Color(0x9B4DFF);
    static final Color TEAL = new Color(0x00B8A9);
    static final Color EMERALD = new Color(0x0FB36B);
    static final Color SKY = new Color(0x0EA5E9);
    static final Color FUCHSIA = new Color(0xD946EF);
    static final Color BLUE = new Color(0x2D8CFF);
    static final Color BERRY = new Color(0xC4259D);        // used for errors and delete: berry magenta

    static final Color PRIMARY = INDIGO;
    static final Color PRIMARY_LIGHT = new Color(0x7C7CFF);
    static final Color SUCCESS = EMERALD;
    static final Color SUCCESS_BG = new Color(0xCFF7E3);
    static final Color WARNING = new Color(0x8E6BFF);   // pending / open: soft violet
    static final Color INFO = BLUE;
    static final Color DANGER = BERRY;

    static final Color BACKGROUND = new Color(0xF7F9FF);   // clean near-white
    static final Color STRIPE = new Color(0xF4F6FF);
    static final Color CARD_BORDER = new Color(0xE3E8F7);
    static final Color TEXT = new Color(0x1E293B);
    static final Color MUTED = new Color(0x64748B);
    static final Color SIDEBAR_TOP = new Color(0x3730E0);
    static final Color SIDEBAR_MID = new Color(0x7C3AED);
    static final Color SIDEBAR_BOTTOM = new Color(0xD02BC4);

    static final Color FIRST = new Color(0x7C4DFF);       // top-three rank badges
    static final Color SECOND = new Color(0x00B8A9);
    static final Color THIRD = new Color(0x2D8CFF);

    static final Border PAD = BorderFactory.createEmptyBorder(14, 16, 14, 16);

    private Theme() {}

    /** Must run before any component is created. Uses Nimbus (ships with the JDK) with our colours and a clean font. */
    static void install() {
        UIManager.put("nimbusBase", PRIMARY);
        UIManager.put("nimbusSelectionBackground", PRIMARY_LIGHT);
        UIManager.put("nimbusOrange", PRIMARY_LIGHT);   // progress bars
        UIManager.put("nimbusFocus", PRIMARY_LIGHT);
        UIManager.put("nimbusRed", BERRY);
        UIManager.put("nimbusAlertYellow", WARNING);
        UIManager.put("control", BACKGROUND);
        UIManager.put("Table.alternateRowColor", STRIPE);
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) { UIManager.setLookAndFeel(info.getClassName()); break; }
            }
        } catch (Exception ignored) { /* fall back to the default look and feel */ }

        String family = hasFont("Segoe UI") ? "Segoe UI" : Font.SANS_SERIF;
        List<Object> keys = new ArrayList<>(UIManager.getDefaults().keySet());
        for (Object key : keys) {
            Object value = UIManager.get(key);
            if (value instanceof FontUIResource font) UIManager.put(key, new FontUIResource(family, font.getStyle(), 14));
        }
    }

    private static boolean hasFont(String name) {
        for (String f : GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames())
            if (f.equals(name)) return true;
        return false;
    }

    // ---------- colour helpers ----------

    /** Blend of two colours: t = 0 gives a, t = 1 gives b. */
    static Color mix(Color a, Color b, double t) {
        return new Color((int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    /** Very light wash of a colour, used for soft tinted backgrounds. */
    static Color pale(Color c) { return mix(c, Color.WHITE, 0.9); }

    /** Darker version of a colour so coloured text stays readable on a light tint. */
    static Color deep(Color c) { return mix(c, Color.BLACK, 0.32); }

    static Color tint(Color c, int alpha) { return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha); }

    /** Same colour with the hue rotated a little: used for pleasant two-colour gradients. Hues are kept out of the red/orange/yellow range. */
    static Color shiftHue(Color c, float delta) {
        float[] hsb = Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(), null);
        float h = hsb[0] + delta;
        h = h - (float) Math.floor(h);
        if (h > 0.915f || h < 0.17f) h = 0.915f;
        return Color.getHSBColor(h, Math.min(1f, hsb[1] * 0.95f), Math.min(1f, hsb[2] * 1.08f));
    }

    /** Colour for status words in tables (green = good, amber = waiting, blue = info, red = problem). */
    static Color statusColor(String text) {
        if (text == null) return null;
        if (text.startsWith("CGPA below") || text.startsWith("Lives within")) return DANGER;
        if (text.startsWith("Waitlisted")) return INFO;
        return switch (text) {
            case "ALLOCATED", "RESOLVED", "No", "Preference met" -> SUCCESS;
            case "PENDING", "OPEN", "Inside", "Preference unavailable" -> WARNING;
            case "WAITLISTED", "IN_PROGRESS" -> INFO;
            case "REJECTED", "LATE" -> DANGER;
            default -> null;
        };
    }
}
