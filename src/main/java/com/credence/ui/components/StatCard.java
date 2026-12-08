package com.credence.ui.components;

import com.credence.ui.Theme;
import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

// بطاقة رقم في الـ Dashboard: أيقونة + عنوان + قيمة كبيرة + سطر توضيحي
public class StatCard extends RoundedPanel {
    private final JLabel valueLabel = new JLabel("0");
    private final JLabel subLabel = new JLabel(" ");

    public StatCard(String title, Icons.Type icon) {
        super(new BorderLayout(0, 12), Theme.BEIGE, Theme.BEIGE_BORDER, 18, false);
        setPadding(20, 22, 18, 22);

        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);
        top.add(new IconBadge(Icons.create(icon, 20, Theme.BURGUNDY), Theme.WHITE, 40), BorderLayout.WEST);

        JLabel titleLabel = new JLabel(title.toUpperCase());
        titleLabel.setFont(Theme.tracked(Theme.sans(Font.BOLD, 11f), 0.08f));
        titleLabel.setForeground(Theme.TEXT_MUTED);
        top.add(titleLabel, BorderLayout.CENTER);

        valueLabel.setFont(Theme.serif(Font.BOLD, 34f));
        valueLabel.setForeground(Theme.BURGUNDY);
        subLabel.setFont(Theme.sans(Font.PLAIN, 12.5f));
        subLabel.setForeground(Theme.TEXT_MUTED);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.add(valueLabel);
        body.add(subLabel);

        add(top, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }

    public void setValue(String value, String subtitle) {
        valueLabel.setText(value);
        subLabel.setText(subtitle);
    }
}
