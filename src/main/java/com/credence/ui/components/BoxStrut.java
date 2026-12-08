package com.credence.ui.components;

import java.awt.Component;
import javax.swing.Box;

// Tiny helper so layouts read cleanly
final class BoxStrut {
    private BoxStrut() {}
    static Component v(int h) { return Box.createVerticalStrut(h); }
}
