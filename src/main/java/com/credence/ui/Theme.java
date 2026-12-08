package com.credence.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.font.TextAttribute;
import java.util.Map;
import javax.swing.UIManager;

// كل الألوان والخطوط في مكان واحد. تغيير درجة لون هنا بيتغيّر في البرنامج كله
public final class Theme {
    private Theme() {}

    // ===== الألوان (مقترحة، وهنثبّت الدرجات النهائية بعد اعتماد التصميم) =====
    public static final Color BURGUNDY        = new Color(0x6D1A36);   // الأساسي + الـ Sidebar
    public static final Color BURGUNDY_DARK   = new Color(0x4A1126);
    public static final Color BURGUNDY_LIGHT  = new Color(0x8E2C4D);
    public static final Color GOLD            = new Color(0xB38B2D);   // Dark Gold: الأزرار والتفاصيل
    public static final Color GOLD_DARK       = new Color(0x95741F);
    public static final Color GOLD_LIGHT      = new Color(0xE8D7A5);
    public static final Color WHITE           = Color.WHITE;           // خلفية المحتوى
    public static final Color BEIGE           = new Color(0xF8F3EA);   // Soft Beige: البطاقات
    public static final Color BEIGE_BORDER    = new Color(0xEBE2D0);
    public static final Color LIGHT_GRAY      = new Color(0xECE9E5);   // الجداول والفواصل
    public static final Color CHARCOAL        = new Color(0x2B2A2E);   // النصوص
    public static final Color TEXT_MUTED      = new Color(0x7A767F);
    public static final Color SUCCESS         = new Color(0x2E7D5B);
    public static final Color DANGER          = new Color(0xC0392B);
    public static final Color DANGER_DARK     = new Color(0x9E2D22);

    // ===== الخطوط =====
    public static Font sans(int style, float size) {
        return new Font("Segoe UI", style, 12).deriveFont(size);
    }

    public static Font serif(int style, float size) {
        return new Font("Georgia", style, 12).deriveFont(size);
    }

    // تباعد بين الحروف (للعناوين الصغيرة والـ Wordmark)
    public static Font tracked(Font font, float tracking) {
        return font.deriveFont(Map.of(TextAttribute.TRACKING, tracking));
    }

    // ===== أدوات ألوان =====
    public static Color lerp(Color a, Color b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        return new Color(
                Math.round(a.getRed()   + (b.getRed()   - a.getRed())   * t),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                Math.round(a.getBlue()  + (b.getBlue()  - a.getBlue())  * t));
    }

    public static Color alpha(Color c, int alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
    }

    public static void installDefaults() {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        UIManager.put("Button.disabledText", TEXT_MUTED);
        UIManager.put("ToolTip.font", sans(Font.PLAIN, 12));
        UIManager.put("Label.font", sans(Font.PLAIN, 13));
    }
}
