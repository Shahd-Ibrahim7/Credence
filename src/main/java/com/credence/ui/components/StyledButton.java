package com.credence.ui.components;

import com.credence.ui.Theme;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;

public class StyledButton extends JButton {

    public enum Kind { PRIMARY, SECONDARY, DANGER }

    private static final int ARC = 14;

    private final Kind kind;
    private final HoverAnimator hover = new HoverAnimator(this);

    public StyledButton(String text, Kind kind) {
        super(text);
        this.kind = kind;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(Theme.sans(Font.BOLD, 13f));
        setBorder(new EmptyBorder(11, 26, 11, 26));
        setForeground(kind == Kind.SECONDARY ? Theme.BURGUNDY : Theme.WHITE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        float h = hover.value();

        Color fill;
        Color outline = null;
        if (kind == Kind.PRIMARY) {
            fill = Theme.lerp(Theme.GOLD, Theme.GOLD_DARK, h);
        } else if (kind == Kind.DANGER) {
            fill = Theme.lerp(Theme.DANGER, Theme.DANGER_DARK, h);
        } else {
            fill = Theme.lerp(Theme.WHITE, Theme.BEIGE, h);
            outline = Theme.lerp(Theme.BEIGE_BORDER, Theme.GOLD, h);
        }
        if (!isEnabled()) fill = Theme.lerp(fill, Theme.LIGHT_GRAY, 0.75f);

        g2.setColor(fill);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), ARC, ARC));
        if (outline != null) {
            g2.setColor(outline);
            g2.setStroke(new BasicStroke(1.4f));
            g2.draw(new RoundRectangle2D.Float(0.7f, 0.7f, getWidth() - 1.4f, getHeight() - 1.4f, ARC, ARC));
        }
        g2.dispose();
        super.paintComponent(g);   // بيرسم النص
    }
}
