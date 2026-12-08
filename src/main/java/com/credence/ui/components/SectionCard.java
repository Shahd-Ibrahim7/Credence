package com.credence.ui.components;

import com.credence.ui.Theme;
import java.awt.BorderLayout;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

// White rounded card with a serif title, a muted subtitle and a body area
public class SectionCard extends RoundedPanel {
    private final JPanel body = new JPanel(new BorderLayout());
    private final JPanel header = new JPanel(new BorderLayout());

    public SectionCard(String title, String subtitle) {
        super(new BorderLayout(0, 16), Theme.WHITE, Theme.LIGHT_GRAY, 18, false);
        setPadding(22, 26, 22, 26);
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        var t = UiKit.title(title);
        t.setAlignmentX(0f);
        text.add(t);
        if (subtitle != null) {
            text.add(BoxStrut.v(3));
            var s = UiKit.caption(subtitle);
            s.setAlignmentX(0f);
            text.add(s);
        }
        header.setOpaque(false);
        header.add(text, BorderLayout.WEST);
        body.setOpaque(false);
        add(header, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }

    public JPanel body() { return body; }

    // Right side of the title row (e.g. a counter)
    public JPanel header() { return header; }
}
