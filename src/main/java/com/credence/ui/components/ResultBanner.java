package com.credence.ui.components;

import com.credence.ui.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

// Shows the outcome of an action: green for success, red for a rejection,
// gold for neutral information. Idle state shows a muted hint.
public class ResultBanner extends RoundedPanel {
    public enum Kind { SUCCESS, ERROR, INFO }

    private final String idleMessage;
    private final JPanel lines = new JPanel();
    private Color bar = Theme.BEIGE_BORDER;
    private String headline = "";
    private String[] detailLines = new String[0];
    private Kind kind;

    public ResultBanner(String idleMessage) {
        super(new BorderLayout(), Theme.BEIGE, Theme.BEIGE_BORDER, 16, false);
        this.idleMessage = idleMessage;
        setPadding(16, 24, 16, 20);
        lines.setOpaque(false);
        lines.setLayout(new BoxLayout(lines, BoxLayout.Y_AXIS));
        add(lines, BorderLayout.CENTER);
        clear();
    }

    public void clear() {
        kind = null;
        headline = "";
        detailLines = new String[0];
        bar = Theme.BEIGE_BORDER;
        setFill(Theme.BEIGE);
        setLine(Theme.BEIGE_BORDER);
        lines.removeAll();
        JLabel l = new JLabel(idleMessage);
        l.setFont(Theme.sans(Font.ITALIC, 13.5f));
        l.setForeground(Theme.TEXT_MUTED);
        lines.add(l);
        revalidate();
        repaint();
    }

    public void show(Kind kind, String headline, String... details) {
        this.kind = kind;
        this.headline = headline;
        this.detailLines = details;
        Color c = switch (kind) {
            case SUCCESS -> Theme.SUCCESS;
            case ERROR -> Theme.DANGER;
            case INFO -> Theme.GOLD;
        };
        bar = c;
        setFill(Theme.lerp(Theme.WHITE, c, 0.07f));
        setLine(Theme.lerp(Theme.WHITE, c, 0.35f));
        lines.removeAll();
        JLabel h = new JLabel(headline);
        h.setName("banner-headline");
        h.setFont(Theme.serif(Font.BOLD, 17f));
        h.setForeground(kind == Kind.ERROR ? Theme.DANGER_DARK : Theme.CHARCOAL);
        h.setAlignmentX(0f);
        lines.add(h);
        for (String d : details) {
            lines.add(javax.swing.Box.createVerticalStrut(5));
            JLabel l = new JLabel(d);
            l.setFont(Theme.sans(Font.PLAIN, 13.5f));
            l.setForeground(Theme.CHARCOAL);
            l.setAlignmentX(0f);
            lines.add(l);
        }
        revalidate();
        repaint();
    }

    // For tests and for screens that need to read the current message
    public String getHeadline() { return headline; }
    public String[] getDetails() { return detailLines; }
    public Kind getKind() { return kind; }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(bar);
        g2.fill(new RoundRectangle2D.Float(10, 14, 5, getHeight() - 28, 5, 5));
        g2.dispose();
    }
}
