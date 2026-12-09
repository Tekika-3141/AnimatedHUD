package com.tekika.animatedhud.core;

import java.awt.Color;

/**
 * 「カスタム」テーマ。色相・彩度・明るさ・副色のずらし、の4つの値から4色を自動で決める。
 * 値は HudConfig が持ち、読み込み・変更のたびに set() で反映する。
 */
public final class CustomTheme {
    private CustomTheme() {}

    public static final String ID = "custom";

    /** 色相(度 0..359) / 彩度(% 0..100) / 明るさ(% 20..100) / 副色の色相ずらし(度 0..359) */
    public static int hue = 330, sat = 45, val = 95, shift = 60;

    public static void set(int h, int s, int v, int sh) {
        hue = Math.floorMod(h, 360);
        sat = Math.max(0, Math.min(100, s));
        val = Math.max(20, Math.min(100, v));
        shift = Math.floorMod(sh, 360);
    }

    private static int hsb(float h, float s, float v) {
        return 0xFF000000 | (Color.HSBtoRGB(h - (float) Math.floor(h), Math.max(0f, Math.min(1f, s)), Math.max(0f, Math.min(1f, v))) & 0xFFFFFF);
    }

    public static Theme build() {
        float h = hue / 360f, s = sat / 100f, v = val / 100f;
        int primary = hsb(h, s, v);
        int secondary = hsb(h + shift / 360f, s + 0.1f, v * 0.75f);
        int dark = hsb(h, s * 0.6f + 0.1f, 0.13f);
        int accent = hsb(h, s * 0.2f, 1f);
        return new Theme(ID, "Custom", primary, secondary, dark, accent, "heart", "star");
    }
}
