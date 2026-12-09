package com.tekika.animatedhud;

import com.tekika.animatedhud.core.Styles;
import com.tekika.animatedhud.core.Themes;

/** HUDの見た目一式(テーマ・スタイル・アイコン・不透明度・満腹度の向き・カスタム色)の保存枠。 */
public final class HudPreset {
    public String theme = "sakura_moon", style = "glass";
    public String healthIcon = "", foodIcon = "", armorIcon = "", airIcon = "";
    public int hudAlphaPercent = 100;
    public boolean foodDrainFromLeft = true;
    public int customHue = 330, customSat = 45, customVal = 95, customShift = 60;
    public String customBg = "";
    public int customBgX = 0, customBgY = 0, customBgScale = 100;

    public void clamp() {
        theme = Themes.canonical(theme);
        if (theme == null || Themes.byId(theme) == null) theme = "sakura_moon";
        if (style == null || Styles.byId(style) == null) style = "glass";
        if (healthIcon == null) healthIcon = "";
        if (foodIcon == null) foodIcon = "";
        if (armorIcon == null) armorIcon = "";
        if (airIcon == null) airIcon = "";
        if (customBg == null) customBg = "";
        customBgX = Math.max(-200, Math.min(200, customBgX));
        customBgY = Math.max(-40, Math.min(40, customBgY));
        customBgScale = Math.max(20, Math.min(400, customBgScale == 0 ? 100 : customBgScale));
        hudAlphaPercent = Math.max(0, Math.min(100, hudAlphaPercent));
    }
}
