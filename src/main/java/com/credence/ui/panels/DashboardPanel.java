package com.credence.ui.panels;

import com.credence.constants.BankConstants;
import com.credence.models.Account;
import com.credence.models.TellerRequest;
import com.credence.services.AccountService;
import com.credence.services.DashboardService;
import com.credence.services.TellerService;
import com.credence.ui.Theme;
import com.credence.ui.components.Icons;
import com.credence.ui.components.RoundedPanel;
import com.credence.ui.components.StatCard;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.FontMetrics;
import java.util.Locale;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

// Screen 8: الأرقام الرئيسية للفرع + حالة طابور الـ Teller
public class DashboardPanel extends JPanel implements Refreshable {
    private final DashboardService dashboard;
    private final TellerService teller;
    private final AccountService accounts;

    private final StatCard accountsCard   = new StatCard("Accounts", Icons.Type.ACCOUNTS);
    private final StatCard moneyCard      = new StatCard("Total money", Icons.Type.MONEY);
    private final StatCard waitingCard    = new StatCard("Customers waiting", Icons.Type.WAITING);
    private final StatCard undoCard       = new StatCard("Undo history", Icons.Type.UNDO);
    private final StatCard transactionsCard = new StatCard("Transactions", Icons.Type.TRANSACTIONS);
    private final StatCard reversedCard   = new StatCard("Reversed", Icons.Type.SWITCH);

    private final JLabel lineCount = new JLabel();
    private final JPanel slots = new JPanel();

    public DashboardPanel(DashboardService dashboard, TellerService teller, AccountService accounts) {
        this.dashboard = dashboard;
        this.teller = teller;
        this.accounts = accounts;

        setOpaque(false);
        setLayout(new BorderLayout(0, 24));

        JPanel grid = new JPanel(new GridLayout(2, 3, 20, 20));
        grid.setOpaque(false);
        grid.add(accountsCard);
        grid.add(moneyCard);
        grid.add(waitingCard);
        grid.add(undoCard);
        grid.add(transactionsCard);
        grid.add(reversedCard);
        add(grid, BorderLayout.NORTH);

        JPanel lower = new JPanel(new BorderLayout());
        lower.setOpaque(false);
        lower.add(buildLineCard(), BorderLayout.NORTH);
        add(lower, BorderLayout.CENTER);

        refresh();
    }

    private JComponent buildLineCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 10), Theme.WHITE, Theme.LIGHT_GRAY, 18, false);
        card.setPadding(20, 26, 12, 26);

        JLabel title = new JLabel("Teller Line");
        title.setFont(Theme.serif(Font.BOLD, 19f));
        title.setForeground(Theme.CHARCOAL);

        lineCount.setFont(Theme.sans(Font.BOLD, 12.5f));
        lineCount.setForeground(Theme.GOLD_DARK);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(title, BorderLayout.WEST);
        header.add(lineCount, BorderLayout.EAST);

        slots.setOpaque(false);
        slots.setLayout(new BoxLayout(slots, BoxLayout.Y_AXIS));

        card.add(header, BorderLayout.NORTH);
        card.add(slots, BorderLayout.CENTER);
        return card;
    }

    @Override
    public void refresh() {
        DashboardService.DashboardStats d = dashboard.getStats();

        accountsCard.setValue(String.valueOf(d.accounts()), "open accounts");
        moneyCard.setValue(String.format(Locale.US, "%,d", d.totalMoney()), "held in the branch");
        waitingCard.setValue(String.valueOf(d.customersWaiting()),
                d.frontRequest() == null ? "the line is empty"
                        : "front: account " + d.frontRequest().getAccountNo());
        undoCard.setValue(d.undoSize() + " / " + BankConstants.UNDO_STACK_CAPACITY,
                d.topTransaction() == null ? "nothing to undo"
                        : "top: transaction #" + d.topTransaction().getTransactionNo());
        transactionsCard.setValue(String.valueOf(d.totalTransactions()),
                "of " + BankConstants.TRANSACTION_LOG_CAPACITY + " in the log");
        reversedCard.setValue(String.valueOf(d.reversedTransactions()), "kept in the log");

        // طابور الـ Teller: كل خانة من سعة الطابور
        TellerRequest[] waiting = teller.getWaitingRequests();
        lineCount.setText(waiting.length + " / " + BankConstants.TELLER_LINE_CAPACITY + " waiting");
        slots.removeAll();
        for (int i = 0; i < BankConstants.TELLER_LINE_CAPACITY; i++) {
            slots.add(slotRow(i + 1, i < waiting.length ? waiting[i] : null,
                    i == BankConstants.TELLER_LINE_CAPACITY - 1));
        }
        slots.revalidate();
        slots.repaint();
    }

    private JPanel slotRow(int position, TellerRequest request, boolean last) {
        JPanel row = new JPanel(new BorderLayout(16, 0));
        row.setOpaque(false);
        row.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, last ? 0 : 1, 0, Theme.LIGHT_GRAY),
                new EmptyBorder(11, 0, 11, 0)));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));

        row.add(new NumberBadge(position, request != null), BorderLayout.WEST);

        JLabel who = new JLabel();
        JLabel what = new JLabel();
        what.setHorizontalAlignment(SwingConstants.RIGHT);

        if (request == null) {
            who.setText("Empty slot");
            who.setForeground(Theme.TEXT_MUTED);
            who.setFont(Theme.sans(Font.ITALIC, 14f));
        } else {
            Account a = accounts.findAccount(request.getAccountNo());
            String name = a == null ? "" : "  \u00B7  " + a.getHolderName();
            who.setText("Account " + request.getAccountNo() + name);
            who.setForeground(Theme.CHARCOAL);
            who.setFont(Theme.sans(Font.BOLD, 14f));
            what.setText(request.getType() + "  " + String.format(Locale.US, "%,d", request.getAmount()));
            what.setForeground(Theme.GOLD_DARK);
            what.setFont(Theme.sans(Font.BOLD, 13.5f));
        }
        row.add(who, BorderLayout.CENTER);
        row.add(what, BorderLayout.EAST);
        return row;
    }

    // دايرة فيها رقم ترتيب الخانة (مملوءة لو فيها عميل)
    private static class NumberBadge extends JComponent {
        private final int number;
        private final boolean filled;

        NumberBadge(int number, boolean filled) {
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
