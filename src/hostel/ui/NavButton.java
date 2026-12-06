package hostel.ui;

import javax.swing.*;
import java.awt.*;

/** One entry in the dark sidebar: coloured icon badge + label; highlighted when its page is open. */
final class NavButton extends JButton {
    private final Icon icon;
    private final Color accent;
    private boolean current;

    NavButton(String text, Icon icon, Color accent) {
        super(text);
        this.icon = icon;
        this.accent = accent;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setFont(getFont().deriveFont(Font.BOLD, 15f));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Dimension size = new Dimension(230, 56);
        setPreferredSize(size);
        setMinimumSize(size);
        setMaximumSize(size);
    }

    void setCurrent(boolean current) { this.current = current; repaint(); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();

        if (current) {
            g2.setPaint(new GradientPaint(0, 0, new Color(255, 255, 255, 85), w, 0, new Color(255, 255, 255, 40)));
            g2.fillRoundRect(10, 3, w - 20, h - 6, 20, 20);
            g2.setColor(Color.WHITE);                               // bright marker on the left edge
            g2.fillRoundRect(0, 12, 5, h - 24, 5, 5);
        } else if (getModel().isRollover() && isEnabled()) {
            g2.setColor(new Color(255, 255, 255, 38));
            g2.fillRoundRect(10, 3, w - 20, h - 6, 20, 20);
        }

        if (!isEnabled()) g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35f));
        int iy = (h - icon.getIconHeight()) / 2, s = icon.getIconWidth();
        icon.paintIcon(this, g2, 22, iy);
        g2.setColor(new Color(255, 255, 255, current ? 230 : 150));   // white ring keeps the badge crisp on the gradient
        g2.setStroke(new BasicStroke(1.6f));
        g2.drawRoundRect(22, iy, s - 1, s - 1, s / 3, s / 3);
        g2.setColor(current ? Color.WHITE : new Color(0xF3EEFF));
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(getText(), 22 + s + 14, (h - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
