package com.credence.ui.components;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;

// أيقونات مرسومة بـ Java2D بنفس السُمك والأسلوب، فكلها متناسقة ومن غير ملفات صور
public final class Icons {
    private Icons() {}

    public enum Type {
        DASHBOARD, ACCOUNTS, TELLER, UNDO, TRANSACTIONS,
        JOIN, BALANCE, SEARCH, SWITCH, SHIELD, USER, WAITING, MONEY
    }

    public static Icon create(Type type, int size, Color color) {
        return new VectorIcon(type, size, color);
    }

    private static final class VectorIcon implements Icon {
        private final Type type;
        private final int size;
        private final Color color;

        VectorIcon(Type type, int size, Color color) {
            this.type = type;
            this.size = size;
            this.color = color;
        }

        @Override public int getIconWidth()  { return size; }
        @Override public int getIconHeight() { return size; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.translate(x, y);
            g2.scale(size / 24.0, size / 24.0);       // كل الرسم على مساحة 24x24
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            draw(g2);
            g2.dispose();
        }

        private void draw(Graphics2D g2) {
            switch (type) {
                case DASHBOARD -> {
                    g2.draw(new RoundRectangle2D.Double(3, 3, 7, 7, 2, 2));
                    g2.draw(new RoundRectangle2D.Double(14, 3, 7, 7, 2, 2));
                    g2.draw(new RoundRectangle2D.Double(3, 14, 7, 7, 2, 2));
                    g2.draw(new RoundRectangle2D.Double(14, 14, 7, 7, 2, 2));
                }
                case ACCOUNTS -> {          // كارت بنكي
                    g2.draw(new RoundRectangle2D.Double(3, 5, 18, 14, 4, 4));
                    g2.draw(new Line2D.Double(3, 10, 21, 10));
                    g2.draw(new Line2D.Double(6.5, 15, 10.5, 15));
                }
                case TELLER -> {            // قائمة (الطابور)
                    g2.fill(new Ellipse2D.Double(3, 5, 3, 3));
                    g2.fill(new Ellipse2D.Double(3, 10.5, 3, 3));
                    g2.fill(new Ellipse2D.Double(3, 16, 3, 3));
                    g2.draw(new Line2D.Double(9, 6.5, 21, 6.5));
                    g2.draw(new Line2D.Double(9, 12, 21, 12));
                    g2.draw(new Line2D.Double(9, 17.5, 17, 17.5));
                }
                case UNDO -> {
                    Path2D arrow = new Path2D.Double();
                    arrow.moveTo(8, 6);
                    arrow.lineTo(4, 10);
                    arrow.lineTo(8, 14);
                    g2.draw(arrow);
                    Path2D curve = new Path2D.Double();
                    curve.moveTo(4, 10);
                    curve.lineTo(14, 10);
                    curve.curveTo(20, 10, 20, 19, 14, 19);
                    curve.lineTo(9, 19);
                    g2.draw(curve);
                }
                case TRANSACTIONS -> {      // إيصال
                    g2.draw(new RoundRectangle2D.Double(5, 3, 14, 18, 3, 3));
                    g2.draw(new Line2D.Double(8.5, 8, 15.5, 8));
                    g2.draw(new Line2D.Double(8.5, 12, 15.5, 12));
                    g2.draw(new Line2D.Double(8.5, 16, 12.5, 16));
                }
                case JOIN -> {
                    g2.draw(new Ellipse2D.Double(3, 3, 18, 18));
                    g2.draw(new Line2D.Double(12, 8, 12, 16));
                    g2.draw(new Line2D.Double(8, 12, 16, 12));
                }
                case BALANCE -> {           // محفظة
                    g2.draw(new RoundRectangle2D.Double(3, 6, 18, 13, 4, 4));
                    g2.draw(new Line2D.Double(3, 10, 21, 10));
                    g2.fill(new Ellipse2D.Double(15.2, 13.2, 2.6, 2.6));
                }
                case SEARCH -> {
                    g2.draw(new Ellipse2D.Double(4, 4, 11, 11));
                    g2.draw(new Line2D.Double(13, 13, 20, 20));
                }
                case SWITCH -> {
                    g2.draw(new Line2D.Double(4, 8, 19, 8));
                    Path2D h1 = new Path2D.Double();
                    h1.moveTo(15, 4); h1.lineTo(19, 8); h1.lineTo(15, 12);
                    g2.draw(h1);
                    g2.draw(new Line2D.Double(20, 16, 5, 16));
                    Path2D h2 = new Path2D.Double();
                    h2.moveTo(9, 12); h2.lineTo(5, 16); h2.lineTo(9, 20);
                    g2.draw(h2);
                }
                case SHIELD -> {
                    Path2D s = new Path2D.Double();
                    s.moveTo(12, 3);
                    s.lineTo(20, 6);
                    s.lineTo(20, 12);
                    s.curveTo(20, 17, 16, 20, 12, 21.5);
                    s.curveTo(8, 20, 4, 17, 4, 12);
                    s.lineTo(4, 6);
                    s.closePath();
                    g2.draw(s);
                    Path2D tick = new Path2D.Double();
                    tick.moveTo(8.5, 12); tick.lineTo(11, 14.5); tick.lineTo(15.5, 9.5);
                    g2.draw(tick);
                }
                case USER -> {
                    g2.draw(new Ellipse2D.Double(8, 3.5, 8, 8));
                    g2.draw(new Arc2D.Double(4, 14, 16, 14, 0, 180, Arc2D.OPEN));
                }
                case WAITING -> {           // ساعة
                    g2.draw(new Ellipse2D.Double(3, 3, 18, 18));
                    Path2D hands = new Path2D.Double();
                    hands.moveTo(12, 7); hands.lineTo(12, 12); hands.lineTo(15.5, 14);
                    g2.draw(hands);
                }
                case MONEY -> {
                    g2.draw(new Ellipse2D.Double(3, 3, 18, 18));
                    Path2D s = new Path2D.Double();
                    s.moveTo(14.5, 9); s.curveTo(13, 7.5, 9.5, 8, 9.5, 10);
                    s.curveTo(9.5, 12.5, 14.5, 11.5, 14.5, 14);
                    s.curveTo(14.5, 16, 11, 16.5, 9.5, 15);
                    g2.draw(s);
                    g2.draw(new Line2D.Double(12, 6.5, 12, 17.5));
                }
            }
        }
    }
}
