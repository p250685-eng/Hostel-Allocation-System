package hostel.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/** White rounded "card": coloured glow shadow, tinted title band, bright gradient strip on top. Used for every form and table. */
final class Card extends JPanel {
    private final String title;
    private Color accent = Theme.PRIMARY;

    Card(String title) {
        this.title = title;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(title == null ? 18 : 54, 16, 20, 18));
    }

    Card accent(Color accent) {
        this.accent = accent;
        repaint();
        return this;
    }

    /** Panels placed inside a card are made transparent so the white card shows through. */
    @Override protected void addImpl(Component comp, Object constraints, int index) {
        if (comp instanceof JPanel p) p.setOpaque(false);
        super.addImpl(comp, constraints, index);
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth() - 5, h = getHeight() - 5, arc = 24;

        for (int i = 4; i >= 1; i--) {                          // layered glow in the page colour
            g2.setColor(Theme.tint(accent, 9));
            g2.fillRoundRect(2 - i, 3 - i + 2, w + 2 * i, h + 2 * i, arc + i * 2, arc + i * 2);
        }
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, w, h, arc, arc);

        Shape oldClip = g2.getClip();
        g2.clip(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));
        if (title != null) {                                     // tinted band behind the title
            g2.setPaint(new GradientPaint(0, 0, Theme.tint(accent, 34), w, 0, Theme.tint(Theme.shiftHue(accent, 0.08f), 8)));
            g2.fillRect(0, 0, w, 50);
        }
        g2.setPaint(new GradientPaint(0, 0, accent, w, 0, Theme.shiftHue(accent, 0.1f)));
        g2.fillRect(0, 0, w, 8);                                 // bright strip along the top edge
        g2.setClip(oldClip);

        g2.setColor(Theme.tint(accent, 50));
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(0, 0, w, h, arc, arc);

        if (title != null) {
            g2.setColor(Theme.mix(accent, Color.BLACK, 0.12));
            g2.setFont(getFont().deriveFont(Font.BOLD, 18f));
            g2.drawString(title, 20, 36);
        }
        g2.dispose();
    }
}
