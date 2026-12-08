package com.credence.ui.components;

import com.credence.ui.Theme;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;

// كبسولة صغيرة: نقطة ملوّنة + نص (مثلًا حالة الاتصال بالـ Database)
public class StatusChip extends JComponent {
    private final String text;
    private final Color dot;

    public StatusChip(String text, Color dot) {
        this.text = text;
        this.dot = dot;
        setFont(Theme.sans(Font.BOLD, 12f));
        setOpaque(false);
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(fm.stringWidth(text) + 46, 32);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2.setColor(Theme.BEIGE);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), getHeight(), getHeight()));
        g2.setColor(dot);
        g2.fillOval(14, getHeight() / 2 - 4, 8, 8);

        g2.setFont(getFont());
        g2.setColor(Theme.CHARCOAL);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, 30, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
        g2.dispose();
    }
}
