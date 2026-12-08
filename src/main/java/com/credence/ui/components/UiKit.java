package com.credence.ui.components;

import com.credence.ui.Theme;
import java.awt.Font;
import java.util.Locale;
import javax.swing.JLabel;

// Small shared helpers for the Swing screens (labels and number formatting)
public final class UiKit {
    private UiKit() {}

    public static JLabel title(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.serif(Font.BOLD, 19f));
        l.setForeground(Theme.CHARCOAL);
        return l;
    }

    public static JLabel caption(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.sans(Font.PLAIN, 12.5f));
        l.setForeground(Theme.TEXT_MUTED);
        return l;
    }

    // Small uppercase label that sits above an input field
    public static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text.toUpperCase());
        l.setFont(Theme.tracked(Theme.sans(Font.BOLD, 11f), 0.08f));
        l.setForeground(Theme.TEXT_MUTED);
        return l;
    }

    public static String money(long amount) {
        return String.format(Locale.US, "%,d", amount);
    }
}
