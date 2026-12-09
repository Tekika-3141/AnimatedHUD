package com.tekika.animatedhud;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** コンテナの種類を画面クラス名で識別する(MODの画面も自動で対象になる)。 */
final class ContainerKeys {
    private ContainerKeys() {}

    /** 名前の翻訳は lang の animatedhud.container.<キー>。 */
    static final List<String> KNOWN = List.of(
        "Inventory", "CreativeModeInventory", "Container", "ShulkerBox", "Crafting", "Crafter", "Furnace",
        "BlastFurnace", "Smoker", "Anvil", "Enchantment", "BrewingStand", "Hopper", "Dispenser", "Beacon",
        "Merchant", "Grindstone", "Loom", "Stonecutter", "CartographyTable", "Smithing", "HorseInventory");
    static final Set<String> SEEN = new LinkedHashSet<>();

    static String keyOf(Screen s) {
        String n = s.getClass().getSimpleName();
        if (n.isEmpty()) { String full = s.getClass().getName(); n = full.substring(full.lastIndexOf('.') + 1); }
        if (n.endsWith("Screen") && n.length() > 6) n = n.substring(0, n.length() - 6);
        return n;
    }

    static Component displayName(String key) {
        return KNOWN.contains(key) ? T.c("fmt.named", T.container(key), key) : T.lit(key);
    }

    /** 割り当て画面に並べるキー: 既知 + 実際に開いたことがあるもの + 設定済み。 */
    static List<String> allKeys() {
        Set<String> s = new LinkedHashSet<>(KNOWN);
        s.addAll(SEEN);
        s.addAll(HudConfig.get().assignments.keySet());
        return new ArrayList<>(s);
    }
}
