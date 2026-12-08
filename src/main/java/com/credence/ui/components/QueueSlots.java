package com.credence.ui.components;

import com.credence.constants.BankConstants;
import com.credence.models.Account;
import com.credence.models.TellerRequest;
import com.credence.services.AccountService;
import com.credence.ui.Theme;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

// One row per slot of the teller line (capacity from BankConstants).
// Filled slots show the account and the request; empty slots are muted.
public class QueueSlots extends JPanel {
    public QueueSlots() {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    }

    public void setRequests(TellerRequest[] waiting, AccountService accounts) {
        removeAll();
        int cap = BankConstants.TELLER_LINE_CAPACITY;
        for (int i = 0; i < cap; i++) {
            add(row(i + 1, i < waiting.length ? waiting[i] : null, i == cap - 1, accounts));
        }
        revalidate();
        repaint();
    }

    private JPanel row(int position, TellerRequest request, boolean last, AccountService accounts) {
        JPanel row = new JPanel(new BorderLayout(16, 0));
        row.setOpaque(false);
        row.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, last ? 0 : 1, 0, Theme.LIGHT_GRAY),
                new EmptyBorder(10, 0, 10, 0)));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        row.add(new Badge(position, request != null), BorderLayout.WEST);
        JLabel who = new JLabel();
        JLabel what = new JLabel();
        what.setHorizontalAlignment(SwingConstants.RIGHT);
        if (request == null) {
            who.setText("Empty slot");
            who.setForeground(Theme.TEXT_MUTED);
            who.setFont(Theme.sans(Font.ITALIC, 14f));
        } else {
            Account a = accounts == null ? null : accounts.findAccount(request.getAccountNo());  // null = hide names (customer view)
            String name = a == null ? "" : "  \u00B7  " + a.getHolderName();
            who.setText("Account " + request.getAccountNo() + name);
            who.setForeground(Theme.CHARCOAL);
            who.setFont(Theme.sans(Font.BOLD, 14f));
            what.setText(request.getType() + "  " + UiKit.money(request.getAmount()));
            what.setForeground(Theme.GOLD_DARK);
            what.setFont(Theme.sans(Font.BOLD, 13.5f));
        }
        row.add(who, BorderLayout.CENTER);
        row.add(what, BorderLayout.EAST);
        return row;
    }

    private static class Badge extends JComponent {
        private final int number;
        private final boolean filled;

        Badge(int number, boolean filled) {
            this.number = number;
            this.filled = filled;
            setPreferredSize(new Dimension(32, 32));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int d = Math.min(getWidth(), getHeight()) - 2;
            if (filled) {
                g2.setColor(Theme.BURGUNDY);
                g2.fillOval(1, 1, d, d);
                g2.setColor(Theme.WHITE);
            } else {
                g2.setColor(Theme.LIGHT_GRAY);
                g2.drawOval(1, 1, d, d);
                g2.setColor(Theme.TEXT_MUTED);
            }
            g2.setFont(Theme.sans(Font.BOLD, 13f));
            FontMetrics fm = g2.getFontMetrics();
            String s = String.valueOf(number);
            g2.drawString(s, 1 + (d - fm.stringWidth(s)) / 2, 1 + (d + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }
}
