package hostel.ui;

import javax.swing.*;
import java.awt.*;

/** Small icons drawn with Java2D (no image files needed): a colourful rounded badge with a white symbol. */
final class Icons {
    enum Kind { HOME, APPLY, RANK, COIN, WRENCH, PERSON, CHART }

    private Icons() {}

    static Icon badge(Kind kind, Color color, int size) {
        return new Icon() {
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.translate(x, y);
                g2.setPaint(new GradientPaint(0, 0, Theme.shiftHue(color, 0.06f), size, size, color));
                g2.fillRoundRect(0, 0, size, size, size / 3, size / 3);
                g2.scale(size / 100.0, size / 100.0);
                glyph(g2, kind, color);
                g2.dispose();
            }
        };
    }

    /** White symbol drawn on a 100 x 100 grid; "cut" is the badge colour, used for cut-outs. */
    private static void glyph(Graphics2D g, Kind kind, Color cut) {
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (kind) {
            case HOME -> {
                g.fillPolygon(new int[]{50, 18, 82}, new int[]{20, 48, 48}, 3);
                g.fillRect(28, 48, 44, 32);
                g.setColor(cut);
                g.fillRoundRect(44, 58, 12, 22, 4, 4);
            }
            case APPLY -> {
                g.fillRoundRect(27, 18, 46, 64, 10, 10);
                g.setColor(cut);
                g.fillRoundRect(36, 33, 28, 6, 3, 3);
                g.fillRoundRect(36, 47, 28, 6, 3, 3);
                g.fillRoundRect(36, 61, 18, 6, 3, 3);
            }
            case RANK -> {
                g.fillRoundRect(22, 24, 56, 13, 7, 7);
                g.fillRoundRect(22, 44, 40, 13, 7, 7);
                g.fillRoundRect(22, 64, 24, 13, 7, 7);
            }
            case COIN -> {
                g.fillOval(18, 18, 64, 64);
                g.setColor(cut);
                g.setStroke(new BasicStroke(6f));
                g.drawOval(30, 30, 40, 40);
                g.fillRect(47, 38, 6, 24);
            }
            case WRENCH -> {
                g.drawLine(28, 74, 58, 44);
                g.fillOval(50, 18, 36, 36);
                g.setColor(cut);
                g.fillOval(62, 20, 18, 18);
            }
            case PERSON -> {
                g.fillOval(34, 18, 32, 32);
                g.fillArc(20, 54, 60, 60, 0, 180);
            }
            case CHART -> {
                g.fillRoundRect(20, 52, 17, 28, 5, 5);
                g.fillRoundRect(42, 34, 17, 46, 5, 5);
                g.fillRoundRect(64, 18, 17, 62, 5, 5);
            }
        }
    }
}
