package com.tekika.animatedhud;

import com.tekika.animatedhud.core.CustomTheme;

/** HUDプリセットの保存・読み込み。現在の設定との値の受け渡しだけを行う。 */
final class HudPresets {
    private HudPresets() {}

    static HudPreset snapshot(HudConfig c) {
        HudPreset p = new HudPreset();
        p.theme = c.theme; p.style = c.style;
        p.healthIcon = c.healthIcon; p.foodIcon = c.foodIcon; p.armorIcon = c.armorIcon; p.airIcon = c.airIcon;
        p.hudAlphaPercent = c.hudAlphaPercent; p.foodDrainFromLeft = c.foodDrainFromLeft;
        p.customHue = c.customHue; p.customSat = c.customSat; p.customVal = c.customVal; p.customShift = c.customShift;
        p.customBg = c.customBg; p.customBgX = c.customBgX; p.customBgY = c.customBgY; p.customBgScale = c.customBgScale;
        return p;
    }

    static void apply(HudConfig c, HudPreset p) {
        p.clamp();
        c.theme = p.theme; c.style = p.style;
        c.healthIcon = p.healthIcon; c.foodIcon = p.foodIcon; c.armorIcon = p.armorIcon; c.airIcon = p.airIcon;
        c.hudAlphaPercent = p.hudAlphaPercent; c.foodDrainFromLeft = p.foodDrainFromLeft;
        c.customHue = p.customHue; c.customSat = p.customSat; c.customVal = p.customVal; c.customShift = p.customShift;
        c.customBg = p.customBg; c.customBgX = p.customBgX; c.customBgY = p.customBgY; c.customBgScale = p.customBgScale;
        syncCustom(c);
    }

    /** 設定のカスタム色の値を、テーマ生成側(core)へ反映する。 */
    static void syncCustom(HudConfig c) {
        CustomTheme.set(c.customHue, c.customSat, c.customVal, c.customShift);
        c.customHue = CustomTheme.hue; c.customSat = CustomTheme.sat; c.customVal = CustomTheme.val; c.customShift = CustomTheme.shift;
    }

    static String uniqueName(HudConfig c) {
        for (int i = 1; ; i++) if (!c.hudPresets.containsKey("HUD " + i)) return "HUD " + i;
    }
}
