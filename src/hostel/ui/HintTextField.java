package hostel.ui;

import javax.swing.*;
import java.awt.*;

/** Text field that shows a grey example (e.g. "dd/MM/yyyy") while it is empty, so users know the expected format. */
final class HintTextField extends JTextField {
    private final String hint;

    HintTextField(int columns, String hint) {
        super(columns);
        this.hint = hint;
        setToolTipText(hint);
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (!getText().isEmpty()) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(new Color(0x9AA5B1));
        g2.setFont(getFont().deriveFont(Font.ITALIC));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(hint, getInsets().left + 1, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
