package com.credence.ui.components;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JComponent;
import javax.swing.Timer;

// بيدّي قيمة من 0 إلى 1 بتتحرك بنعومة لما الماوس يدخل أو يخرج من الـ Component
public class HoverAnimator {
    private final JComponent component;
    private final Timer timer;
    private float value = 0f;
    private float target = 0f;

    public HoverAnimator(JComponent component) {
        this.component = component;
        this.timer = new Timer(15, e -> step());
        component.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { moveTo(1f); }
            @Override public void mouseExited(MouseEvent e) {
                if (!component.contains(e.getPoint())) moveTo(0f);
            }
        });
    }

    public float value() { return value; }

    public void moveTo(float newTarget) {
        target = newTarget;
        if (!timer.isRunning()) timer.start();
    }

    private void step() {
        float diff = target - value;
        if (Math.abs(diff) < 0.03f) {
            value = target;
            timer.stop();
        } else {
            value += diff * 0.3f;
        }
        component.repaint();
    }
}
