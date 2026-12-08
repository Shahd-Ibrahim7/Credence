package com.credence.ui.components;

import com.credence.ui.Theme;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

// Rounded text field with a gold outline when focused and an optional hint
public class StyledTextField extends JTextField {
    private final String hint;

    public StyledTextField(String hint) {
        this.hint = hint;
        setOpaque(false);
        setFont(Theme.sans(Font.PLAIN, 14.5f));
        setForeground(Theme.CHARCOAL);
        setCaretColor(Theme.BURGUNDY);
        setBorder(new EmptyBorder(10, 14, 10, 14));
        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { repaint(); }
            @Override public void focusLost(FocusEvent e) { repaint(); }
        });
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(Math.max(d.width, 200), 44);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, 44);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(isEnabled() ? Theme.WHITE : Theme.BEIGE);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
        Color line = isFocusOwner() ? Theme.GOLD : Theme.BEIGE_BORDER;
        g2.setColor(line);
        g2.setStroke(new java.awt.BasicStroke(isFocusOwner() ? 1.8f : 1.3f));
        g2.draw(new RoundRectangle2D.Float(0.8f, 0.8f, getWidth() - 1.6f, getHeight() - 1.6f, 14, 14));
        g2.dispose();
        super.paintComponent(g);
        if (hint != null && getText().isEmpty() && !isFocusOwner()) {
            Graphics2D h = (Graphics2D) g.create();
            h.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            h.setColor(Theme.TEXT_MUTED);
            h.setFont(getFont());
            FontMetrics fm = h.getFontMetrics();
            h.drawString(hint, getInsets().left, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            h.dispose();
        }
    }
}
