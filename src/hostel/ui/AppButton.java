package hostel.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/** Rounded pill button painted by hand: glossy gradient with a coloured shadow that lifts on hover, or an outlined style. */
final class AppButton extends JButton {
    private final Color base;
    private final boolean outlined;

    AppButton(String text, Color base, boolean outlined) {
        super(text);
        this.base = base;
        this.outlined = outlined;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setFont(getFont().deriveFont(Font.BOLD, 14.5f));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(fm.stringWidth(getText()) + 44, fm.getHeight() + 24);   // extra room for the shadow
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        boolean hover = getModel().isRollover() && isEnabled(), pressed = getModel().isPressed() && isEnabled();
        int w = getWidth(), bh = getHeight() - 6, arc = bh;
        int y = pressed ? 3 : hover ? 0 : 2;                    // the button lifts when hovered
        Color textColor;

        if (!isEnabled()) {
            g2.setColor(new Color(0xE6EAF2));
            g2.fillRoundRect(0, 2, w, bh, arc, arc);
            textColor = new Color(0x9AA5B6);
        } else if (outlined) {
            g2.setColor(Theme.tint(base, hover ? 50 : 22));
            g2.fillRoundRect(2, y + 3, w - 4, bh, arc, arc);
            g2.setColor(hover ? Theme.pale(base) : Color.WHITE);
            g2.fillRoundRect(0, y, w - 1, bh - 1, arc, arc);
            g2.setColor(base);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(1, y + 1, w - 3, bh - 3, arc, arc);
            textColor = Theme.mix(base, Color.BLACK, 0.1);
        } else {
            g2.setColor(Theme.tint(base, hover ? 90 : 60));      // coloured shadow
            g2.fillRoundRect(3, y + 4, w - 6, bh, arc, arc);
            Color left = pressed ? Theme.mix(base, Color.BLACK, 0.15) : hover ? Theme.mix(base, Color.WHITE, 0.1) : base;
            Color right = Theme.shiftHue(left, 0.05f);
            g2.setPaint(new GradientPaint(0, y, left, w, y, right));
            g2.fillRoundRect(0, y, w, bh, arc, arc);
            Shape old = g2.getClip();                            // glossy highlight on the top half
            g2.clip(new RoundRectangle2D.Float(0, y, w, bh, arc, arc));
            g2.setColor(new Color(255, 255, 255, 46));
            g2.fillRect(0, y, w, bh / 2);
            g2.setClip(old);
            textColor = Color.WHITE;
        }
        if (isFocusOwner() && isEnabled()) {
            g2.setColor(Theme.tint(base, 120));
            g2.setStroke(new BasicStroke(3f));
            g2.drawRoundRect(1, y + 1, w - 3, bh - 3, arc, arc);
        }

        g2.setColor(textColor);
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(getText(), (w - fm.stringWidth(getText())) / 2, y + (bh - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
