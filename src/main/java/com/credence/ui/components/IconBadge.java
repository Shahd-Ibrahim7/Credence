package com.credence.ui.components;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Icon;
import javax.swing.JComponent;

// دايرة ملوّنة وفي نُصّها أيقونة
public class IconBadge extends JComponent {
    private final Icon icon;
    private final Color background;
    private final int diameter;

    public IconBadge(Icon icon, Color background, int diameter) {
        this.icon = icon;
        this.background = background;
        this.diameter = diameter;
        setOpaque(false);
    }

    @Override public Dimension getPreferredSize() { return new Dimension(diameter, diameter); }
    @Override public Dimension getMinimumSize()   { return getPreferredSize(); }
    @Override public Dimension getMaximumSize()   { return getPreferredSize(); }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(background);
        g2.fillOval(0, 0, diameter - 1, diameter - 1);
        icon.paintIcon(this, g2,
                (diameter - icon.getIconWidth()) / 2,
                (diameter - icon.getIconHeight()) / 2);
        g2.dispose();
    }
}
