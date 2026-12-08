package com.credence.ui;

import com.credence.AppContext;
import com.credence.ui.components.Icons;
import com.credence.ui.components.SidebarButton;
import com.credence.ui.components.StatusChip;
import com.credence.ui.panels.AccountsPanel;
import com.credence.ui.panels.CheckBalancePanel;
import com.credence.ui.panels.DashboardPanel;
import com.credence.ui.panels.FindTransactionPanel;
import com.credence.ui.panels.JoinLinePanel;
import com.credence.ui.panels.Refreshable;
import com.credence.ui.panels.TellerPanel;
import com.credence.ui.panels.UndoPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.util.function.Supplier;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

// الإطار الرئيسي بعد اختيار الدور: Sidebar بورجندي + Header + منطقة المحتوى
// ملحوظة: بنستخدم Arrays عادية هنا (مش List/Map) عشان نلتزم بقاعدة "مفيش Collections جاهزة"
public class AppShell extends JPanel {

    public enum Role { ADMIN, CUSTOMER }

    public record Page(String title, String subtitle, Icons.Type icon, Supplier<JComponent> factory) {}

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Page[] pages;
    private final SidebarButton[] buttons;
    private final JComponent[] built;
    private final JLabel titleLabel = new JLabel();
    private final JLabel subtitleLabel = new JLabel();

    public AppShell(AppContext ctx, Role role, Runnable onSwitchRole) {
        this.pages = pagesFor(ctx, role);
        this.buttons = new SidebarButton[pages.length];
        this.built = new JComponent[pages.length];

        setLayout(new BorderLayout());
        add(buildSidebar(role, onSwitchRole), BorderLayout.WEST);

        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Theme.WHITE);
        right.add(buildHeader(ctx), BorderLayout.NORTH);
        content.setBackground(Theme.WHITE);
        content.setBorder(new EmptyBorder(28, 36, 28, 36));
        right.add(content, BorderLayout.CENTER);
        add(right, BorderLayout.CENTER);

        show(0);
    }

    // الصفحات لكل دور. كل صفحة متوصّلة بالـ Services الحقيقية
    private static Page[] pagesFor(AppContext ctx, Role role) {
        if (role == Role.ADMIN) {
            return new Page[] {
                new Page("Dashboard", "Overview of the branch", Icons.Type.DASHBOARD,
                        () -> new DashboardPanel(ctx.dashboard(), ctx.teller(), ctx.accounts())),
                new Page("Accounts", "Open, close and view customer accounts", Icons.Type.ACCOUNTS,
                        () -> new AccountsPanel(ctx.accounts())),
                new Page("Teller Line", "Serve the next customer in the line", Icons.Type.TELLER,
                        () -> new TellerPanel(ctx.teller(), ctx.accounts())),
                new Page("Undo History", "Reverse the most recent transaction", Icons.Type.UNDO,
                        () -> new UndoPanel(ctx.transactions())),
            };
        }
        return new Page[] {
            new Page("Join the Line", "Request a deposit or a withdrawal", Icons.Type.JOIN,
                    () -> new JoinLinePanel(ctx.teller(), ctx.accounts())),
            new Page("Check Balance", "See the holder name and current balance", Icons.Type.BALANCE,
                    () -> new CheckBalancePanel(ctx.accounts())),
            new Page("Find Transaction", "Search by account number or transaction number", Icons.Type.SEARCH,
                    () -> new FindTransactionPanel(ctx.transactions())),
        };
    }

    private void show(int index) {
        if (built[index] == null) {
            built[index] = pages[index].factory().get();
            content.add(built[index], String.valueOf(index));
        }
        if (built[index] instanceof Refreshable r) {
            r.refresh();
        }
        cards.show(content, String.valueOf(index));

        for (int i = 0; i < buttons.length; i++) {
            buttons[i].setActive(i == index);
        }
        titleLabel.setText(pages[index].title());
        subtitleLabel.setText(pages[index].subtitle());
    }

    private JPanel buildSidebar(Role role, Runnable onSwitchRole) {
        JPanel sidebar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, Theme.BURGUNDY, 0, getHeight(), Theme.BURGUNDY_DARK));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(270, 100));
        sidebar.setBorder(new EmptyBorder(34, 0, 22, 0));

        JLabel brand = new JLabel("CREDENCE");
        brand.setFont(Theme.tracked(Theme.serif(Font.BOLD, 25f), 0.1f));
        brand.setForeground(Theme.GOLD_LIGHT);
        brand.setBorder(new EmptyBorder(0, 32, 0, 0));
        brand.setAlignmentX(0f);

        JLabel sub = new JLabel("BANK BRANCH SYSTEM");
        sub.setFont(Theme.tracked(Theme.sans(Font.PLAIN, 10.5f), 0.22f));
        sub.setForeground(new Color(0xD9BFC8));
        sub.setBorder(new EmptyBorder(6, 32, 0, 0));
        sub.setAlignmentX(0f);

        JPanel rule = new JPanel();
        rule.setBackground(new Color(255, 255, 255, 40));
        rule.setPreferredSize(new Dimension(100, 1));
        rule.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        rule.setAlignmentX(0f);

        JLabel roleLabel = new JLabel(role == Role.ADMIN ? "ADMINISTRATOR" : "CUSTOMER");
        roleLabel.setFont(Theme.tracked(Theme.sans(Font.BOLD, 11f), 0.2f));
        roleLabel.setForeground(Theme.GOLD);
        roleLabel.setBorder(new EmptyBorder(0, 32, 8, 0));
        roleLabel.setAlignmentX(0f);

        sidebar.add(brand);
        sidebar.add(sub);
        sidebar.add(Box.createVerticalStrut(26));
        sidebar.add(rule);
        sidebar.add(Box.createVerticalStrut(24));
        sidebar.add(roleLabel);

        for (int i = 0; i < pages.length; i++) {
            final int index = i;
            SidebarButton button = new SidebarButton(pages[i].title(), pages[i].icon());
            button.setAlignmentX(0f);
            button.addActionListener(e -> show(index));
            buttons[i] = button;
            sidebar.add(button);
        }

        sidebar.add(Box.createVerticalGlue());

        SidebarButton switchRole = new SidebarButton("Switch role", Icons.Type.SWITCH);
        switchRole.setAlignmentX(0f);
        switchRole.addActionListener(e -> onSwitchRole.run());
        sidebar.add(switchRole);
        return sidebar;
    }

    private JPanel buildHeader(AppContext ctx) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.WHITE);
        header.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, Theme.LIGHT_GRAY),
                new EmptyBorder(24, 36, 20, 36)));

        titleLabel.setFont(Theme.serif(Font.BOLD, 28f));
        titleLabel.setForeground(Theme.CHARCOAL);
        subtitleLabel.setFont(Theme.sans(Font.PLAIN, 13.5f));
        subtitleLabel.setForeground(Theme.TEXT_MUTED);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        titleLabel.setAlignmentX(0f);
        subtitleLabel.setAlignmentX(0f);
        text.add(titleLabel);
        text.add(Box.createVerticalStrut(4));
        text.add(subtitleLabel);

        StatusChip chip = ctx.persistent()
                ? new StatusChip("Database connected", Theme.SUCCESS)
                : new StatusChip("Offline: data is not saved", Theme.DANGER);
        JPanel east = new JPanel(new GridBagLayout());
        east.setOpaque(false);
        east.add(chip);

        header.add(text, BorderLayout.WEST);
        header.add(east, BorderLayout.EAST);
        return header;
    }
}
