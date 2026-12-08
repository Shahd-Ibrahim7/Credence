package com.credence;

import com.credence.ui.MainFrame;
import com.credence.ui.Theme;
import javax.swing.SwingUtilities;

// نقطة تشغيل الـ GUI (Main.java هي الـ Console)
public class MainGui {
    public static void main(String[] args) {
        AppContext ctx = AppContext.start();
        System.out.println(ctx.startupMessage());

        SwingUtilities.invokeLater(() -> {
            Theme.installDefaults();
            new MainFrame(ctx).setVisible(true);
        });
    }
}
