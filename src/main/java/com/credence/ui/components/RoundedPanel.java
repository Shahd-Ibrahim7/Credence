package com.credence.ui.components;

import com.credence.ui.Theme;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.BasicStroke;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

// Panel بحواف دايرية وحد خفيف وظل اختياري
public class RoundedPanel extends JPanel {
    public static final int SHADOW = 8;

    private Color fill;
    private Color line;
    private final int arc;
    private final boolean shadow;

    public RoundedPanel(LayoutManager layout, Color fill, Color line, int arc, boolean shadow) {
        super(layout);
        this.fill = fill;
        this.line = line;
        this.arc = arc;
        this.shadow = shadow;
        setOpaque(false);
        setPadding(0, 0, 0, 0);
    }

    // المسافة الداخلية. بنزوّد مساحة الظل تلقائيًا
    public final void setPadding(int top, int left, int bottom, int right) {
        int s = shadow ? SHADOW : 0;
        setBorder(new EmptyBorder(top + s, left + s, bottom + s, right + s));
    }

    public void setFill(Color fill) { this.fill = fill; repaint(); }
    public void setLine(Color line) { this.line = line; }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int s = shadow ? SHADOW : 0;
        int x = s, y = s, w = getWidth() - 2 * s, h = getHeight() - 2 * s;

        if (shadow) {
            for (int i = SHADOW; i > 0; i--) {
                g2.setColor(Theme.alpha(Theme.BURGUNDY_DARK, 4));
                g2.fill(new RoundRectangle2D.Float(x - i, y - i + 3, w + 2 * i, h + 2 * i, arc + i * 2f, arc + i * 2f));
            }
        }

        g2.setColor(fill);
        g2.fill(new RoundRectangle2D.Float(x, y, w, h, arc, arc));
        if (line != null) {
            g2.setColor(line);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, w - 1f, h - 1f, arc, arc));
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
