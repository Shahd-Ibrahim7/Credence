package com.credence.ui.panels;

import com.credence.AppContext;
import com.credence.ui.AppShell;
import com.credence.ui.Theme;
import com.credence.ui.components.HoverAnimator;
import com.credence.ui.components.IconBadge;
import com.credence.ui.components.Icons;
import com.credence.ui.components.RoundedPanel;
import com.credence.ui.components.StatusChip;
import com.credence.ui.components.StyledButton;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

// شاشة الترحيب: اختيار الدور (Admin أو Customer) أو الخروج. هي نفس Screen 1 في الـ Console
public class WelcomePanel extends JPanel {

    public WelcomePanel(AppContext ctx, Consumer<AppShell.Role> onRole, Runnable onExit) {
        setLayout(new BorderLayout());
        add(new BrandPanel(), BorderLayout.WEST);
        add(buildRight(ctx, onRole, onExit), BorderLayout.CENTER);
    }

    private JPanel buildRight(AppContext ctx, Consumer<AppShell.Role> onRole, Runnable onExit) {
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(Theme.WHITE);

        JPanel column = new JPanel();
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));

        JLabel eyebrow = new JLabel("WELCOME");
        eyebrow.setFont(Theme.tracked(Theme.sans(Font.BOLD, 12f), 0.25f));
        eyebrow.setForeground(Theme.GOLD);

        JLabel title = new JLabel("How would you like to continue?");
        title.setFont(Theme.serif(Font.BOLD, 30f));
        title.setForeground(Theme.CHARCOAL);

        JLabel subtitle = new JLabel("Select a role to open the branch workspace.");
        subtitle.setFont(Theme.sans(Font.PLAIN, 14.5f));
        subtitle.setForeground(Theme.TEXT_MUTED);

        JPanel cards = new JPanel(new GridLayout(1, 2, 14, 0));
        cards.setOpaque(false);
        cards.setPreferredSize(new Dimension(620, 270));
        cards.setMaximumSize(new Dimension(620, 270));
        cards.add(new RoleCard(Icons.Type.SHIELD, "Administrator",
                "Open and close accounts, serve the teller line, undo mistakes and monitor the branch.",
                () -> onRole.accept(AppShell.Role.ADMIN)));
        cards.add(new RoleCard(Icons.Type.USER, "Customer",
                "Join the teller line, check your balance and look up your transactions.",
                () -> onRole.accept(AppShell.Role.CUSTOMER)));

        StatusChip chip = ctx.persistent()
                ? new StatusChip("Database connected", Theme.SUCCESS)
                : new StatusChip("Offline: data is not saved", Theme.DANGER);

        StyledButton exit = new StyledButton("Exit", StyledButton.Kind.SECONDARY);
        exit.addActionListener(e -> onExit.run());

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        footer.setOpaque(false);
        footer.add(exit);
        footer.add(Box.createHorizontalStrut(18));
        footer.add(chip);

        for (java.awt.Component c : new java.awt.Component[] { eyebrow, title, subtitle, cards, footer }) {
            ((javax.swing.JComponent) c).setAlignmentX(0f);
        }

        column.add(eyebrow);
        column.add(Box.createVerticalStrut(10));
        column.add(title);
        column.add(Box.createVerticalStrut(8));
        column.add(subtitle);
        column.add(Box.createVerticalStrut(30));
        column.add(cards);
        column.add(Box.createVerticalStrut(24));
        column.add(footer);

        right.add(column);
        return right;
    }

    // الجانب البورجندي: الـ Wordmark وزخرفة هادية
    private static class BrandPanel extends JPanel {
        BrandPanel() {
            setPreferredSize(new Dimension(470, 100));
            setLayout(new GridBagLayout());

            JPanel stack = new JPanel();
            stack.setOpaque(false);
            stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));

            JLabel wordmark = new JLabel("CREDENCE");
            wordmark.setFont(Theme.tracked(Theme.serif(Font.BOLD, 46f), 0.12f));
            wordmark.setForeground(Theme.GOLD_LIGHT);
            wordmark.setAlignmentX(0.5f);

            JPanel rule = new JPanel();
            rule.setBackground(Theme.GOLD);
            rule.setPreferredSize(new Dimension(64, 2));
            rule.setMaximumSize(new Dimension(64, 2));
            rule.setAlignmentX(0.5f);

            JLabel tagline = new JLabel("BANK BRANCH SYSTEM");
            tagline.setFont(Theme.tracked(Theme.sans(Font.PLAIN, 12.5f), 0.32f));
            tagline.setForeground(new Color(0xE6D2DA));
            tagline.setAlignmentX(0.5f);

            stack.add(wordmark);
            stack.add(Box.createVerticalStrut(20));
            stack.add(rule);
            stack.add(Box.createVerticalStrut(20));
            stack.add(tagline);
            add(stack);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();

            g2.setPaint(new GradientPaint(0, 0, Theme.BURGUNDY_DARK, w, h, Theme.BURGUNDY));
            g2.fillRect(0, 0, w, h);

            // دوايـر متداخلة ذهبية خفيفة في الركن السفلي
            g2.setStroke(new BasicStroke(1.2f));
            for (int i = 0; i < 5; i++) {
                int r = 150 + i * 70;
                g2.setColor(Theme.alpha(Theme.GOLD, 46 - i * 7));
                g2.drawOval(-r / 2 + 40, h - r / 2 - 30, r, r);
            }

            // إطار رفيع
            g2.setColor(Theme.alpha(Theme.GOLD, 90));
            g2.drawRect(26, 26, w - 52, h - 52);
            g2.dispose();
        }
    }

    // بطاقة اختيار الدور
    private static class RoleCard extends RoundedPanel {
        private final HoverAnimator hover = new HoverAnimator(this);

        RoleCard(Icons.Type icon, String title, String description, Runnable onClick) {
            super(new BorderLayout(0, 16), Theme.WHITE, Theme.LIGHT_GRAY, 22, true);
            setPadding(24, 24, 20, 24);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            badgeRow.setOpaque(false);
            badgeRow.add(new IconBadge(Icons.create(icon, 28, Theme.BURGUNDY), Theme.BEIGE, 58));

            JLabel name = new JLabel(title);
            name.setFont(Theme.serif(Font.BOLD, 22f));
            name.setForeground(Theme.CHARCOAL);

            JLabel desc = new JLabel("<html><body style='width:176px'>" + description + "</body></html>");
            desc.setFont(Theme.sans(Font.PLAIN, 13.5f));
            desc.setForeground(Theme.TEXT_MUTED);

            JPanel middle = new JPanel();
            middle.setOpaque(false);
            middle.setLayout(new BoxLayout(middle, BoxLayout.Y_AXIS));
            name.setAlignmentX(0f);
            desc.setAlignmentX(0f);
            middle.add(name);
            middle.add(Box.createVerticalStrut(8));
            middle.add(desc);

            JLabel go = new JLabel("Continue  \u2192");
            go.setFont(Theme.sans(Font.BOLD, 13.5f));
            go.setForeground(Theme.GOLD_DARK);

            add(badgeRow, BorderLayout.NORTH);
            add(middle, BorderLayout.CENTER);
            add(go, BorderLayout.SOUTH);

            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { onClick.run(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            setLine(Theme.lerp(Theme.LIGHT_GRAY, Theme.GOLD, hover.value()));
            super.paintComponent(g);
        }
    }
}
