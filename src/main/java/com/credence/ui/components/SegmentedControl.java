package com.credence.ui.components;

import com.credence.ui.Theme;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;

// Pill-shaped choice between a few options (e.g. Deposit / Withdraw)
public class SegmentedControl extends JComponent {
    private final String[] options;
    private int selected = 0;
    private Runnable onChange = () -> { };

    public SegmentedControl(String... options) {
        this.options = options;
        setOpaque(false);
        setFont(Theme.sans(Font.BOLD, 13.5f));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                int w = Math.max(1, getWidth());
                select(Math.min(SegmentedControl.this.options.length - 1, e.getX() * SegmentedControl.this.options.length / w));
            }
        });
    }

    public int getSelectedIndex() { return selected; }

    public void select(int index) {
        if (index == selected) return;
        selected = index;
        repaint();
        onChange.run();
    }

    public void setOnChange(Runnable r) { this.onChange = r; }

    @Override public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int widest = 0;
        for (String o : options) widest = Math.max(widest, fm.stringWidth(o));
        return new Dimension((widest + 44) * options.length + 8, 44);
    }

    @Override public Dimension getMaximumSize() { return getPreferredSize(); }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        g2.setColor(Theme.BEIGE);
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 14, 14));
        g2.setColor(Theme.BEIGE_BORDER);
        g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, 14, 14));
        float seg = (w - 8) / (float) options.length;
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i < options.length; i++) {
            float x = 4 + i * seg;
            if (i == selected) {
                g2.setColor(Theme.BURGUNDY);
                g2.fill(new RoundRectangle2D.Float(x, 4, seg, h - 8, 11, 11));
            }
            g2.setColor(i == selected ? Theme.WHITE : Theme.CHARCOAL);
            g2.drawString(options[i], x + (seg - fm.stringWidth(options[i])) / 2f,
                    (h + fm.getAscent() - fm.getDescent()) / 2f);
        }
        g2.dispose();
    }
}
