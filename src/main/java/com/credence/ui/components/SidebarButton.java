package com.credence.ui.components;

import com.credence.ui.Theme;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class SidebarButton extends JButton {
    private static final Color NORMAL_TEXT = new Color(0xF2E6EA);

    private final HoverAnimator hover = new HoverAnimator(this);
    private final Icon normalIcon;
    private final Icon activeIcon;
    private boolean active;

    public SidebarButton(String text, Icons.Type icon) {
        super(text);
        this.normalIcon = Icons.create(icon, 20, NORMAL_TEXT);
        this.activeIcon = Icons.create(icon, 20, Theme.GOLD_LIGHT);

        setIcon(normalIcon);
        setIconTextGap(14);
        setHorizontalAlignment(SwingConstants.LEFT);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(0, 32, 0, 12));
        setFont(Theme.sans(Font.PLAIN, 14f));
        setForeground(NORMAL_TEXT);
        setPreferredSize(new Dimension(260, 46));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
    }

    public void setActive(boolean active) {
        this.active = active;
        setIcon(active ? activeIcon : normalIcon);
        setForeground(active ? Theme.GOLD_LIGHT : NORMAL_TEXT);
        setFont(Theme.sans(active ? Font.BOLD : Font.PLAIN, 14f));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int alpha = active ? 34 : Math.round(18 * hover.value());
        if (alpha > 0) {
            g2.setColor(new Color(255, 255, 255, alpha));
            g2.fill(new RoundRectangle2D.Float(14, 3, getWidth() - 28, getHeight() - 6, 14, 14));
        }
        if (active) {
            g2.setColor(Theme.GOLD);
            g2.fill(new RoundRectangle2D.Float(0, 11, 5, getHeight() - 22, 5, 5));
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
