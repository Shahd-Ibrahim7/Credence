package com.credence.ui;

import com.credence.AppContext;
import com.credence.ui.panels.WelcomePanel;
import java.awt.CardLayout;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JPanel;

public class MainFrame extends JFrame {
    private final AppContext ctx;
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private AppShell shell;

    public MainFrame(AppContext ctx) {
        super("Credence | Bank Branch System");
        this.ctx = ctx;

        root.add(new WelcomePanel(ctx, this::showApp, this::exitApp), "welcome");
        setContentPane(root);

        setDefaultCloseOperation(EXIT_ON_CLOSE);   // الحفظ بيتم بعد كل عملية، فمفيش حاجة تتحفظ عند الإغلاق
        setSize(1280, 800);
        setMinimumSize(new Dimension(1100, 720));
        setLocationRelativeTo(null);
    }

    public void showApp(AppShell.Role role) {
        if (shell != null) root.remove(shell);
        shell = new AppShell(ctx, role, this::showWelcome);
        root.add(shell, "app");
        cards.show(root, "app");
    }

    public void showWelcome() {
        cards.show(root, "welcome");
    }

    private void exitApp() {
        dispose();
        System.exit(0);
    }
}
