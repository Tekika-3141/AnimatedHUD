package com.tekika.animatedhud;

import com.tekika.animatedhud.core.IconSel;
import com.tekika.animatedhud.core.IconShape;
import com.tekika.animatedhud.core.Icons;

import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** アイコン指定文字列: "" / "shape:<id>" / "img:<ファイル名>" の一覧・表示名・解決。 */
final class IconOptions {
    private IconOptions() {}

    static List<String> all() {
        List<String> l = new ArrayList<>();
        l.add("");
        for (IconShape s : Icons.SHAPES) l.add("shape:" + s.id());
        for (String n : SkinManager.library().listNames()) l.add("img:" + n);
        return l;
    }

    static Component label(String spec) {
        if (spec == null || spec.isEmpty()) return T.c("icon.default");
        if (spec.startsWith("shape:")) {
            IconShape s = Icons.byId(spec.substring(6));
            return s == null ? T.lit(spec) : T.icon(s);
        }
        if (spec.startsWith("img:")) return T.c("icon.image", spec.substring(4));
        return T.lit(spec);
    }

    static String step(String cur, int d) {
        List<String> l = all();
        int i = Math.max(0, l.indexOf(cur == null ? "" : cur));
        return l.get(Math.floorMod(i + d, l.size()));
    }

    /** nullはテーマ既定。画像の読み込みに失敗した場合もnull(既定にフォールバック)。 */
    static IconSel resolve(String spec) {
        if (spec == null || spec.isEmpty()) return null;
        try {
            if (spec.startsWith("shape:")) {
                IconShape s = Icons.byId(spec.substring(6));
                return s == null ? null : IconSel.of(s);
            }
            if (spec.startsWith("img:")) return IconSel.of(SkinManager.library().load(spec.substring(4)).frames.get(0));
        } catch (Exception e) {
            AnimatedHudClient.LOGGER.warn("icon '{}' could not be loaded, using theme default", spec, e);
        }
        return null;
    }
}
