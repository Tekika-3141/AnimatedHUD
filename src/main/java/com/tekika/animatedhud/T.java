package com.tekika.animatedhud;

import com.tekika.animatedhud.core.IconShape;
import com.tekika.animatedhud.core.Style;
import com.tekika.animatedhud.core.Theme;
import net.minecraft.network.chat.Component;

/**
 * 表示文言はすべて Minecraft の言語ファイル(assets/animatedhud/lang/*.json)から引く。
 * 言語はゲーム内の言語設定に従い、無いキーは en_us にフォールバックする。
 */
final class T {
    private static final String NS = "animatedhud.";

    private T() {}

    static Component c(String key, Object... args) { return Component.translatable(NS + key, args); }

    static Component lit(String s) { return Component.literal(s); }

    static Component onoff(boolean b) { return c(b ? "on" : "off"); }

    // 名前は言語ファイルに無ければ英語名のまま表示する(テーマ等を足してもja_jpの更新は任意)。
    static Component theme(Theme t) { return Component.translatableWithFallback(NS + "theme." + t.id(), t.name()); }

    static Component style(Style s) { return Component.translatableWithFallback(NS + "style." + s.id(), s.name()); }

    static Component icon(IconShape s) { return Component.translatableWithFallback(NS + "icon." + s.id(), s.name()); }

    static Component container(String key) { return Component.translatableWithFallback(NS + "container." + key, key); }
}
