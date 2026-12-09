package com.tekika.animatedhud.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** 34の通常テーマ + 33のマイクラモチーフテーマ(+ 選択肢の末尾に「カスタム」)。 */
public final class Themes {
    private Themes() {}

    // name, primary, secondary, dark, accent, healthIcon, foodIcon
    private static final Object[][] NORMAL = {
        {"Sakura Moon", 0xF58CBA, 0xA04C88, 0x2A1630, 0xFFE3F1, "heart", "moon"},
        {"Peach", 0xFFB08A, 0xF27B8E, 0x2D1A1A, 0xFFEADF, "heart", "apple"},
        {"Cotton Candy", 0xFFB3E6, 0x9BD7FF, 0x2A1A33, 0xFFFFFF, "cloud", "heart"},
        {"Neon Pink", 0xFF4FD8, 0x8A4DFF, 0x160B26, 0xFFD0F4, "bolt", "heart"},
        {"Crimson", 0xE8344E, 0x8E1C34, 0x1C0A10, 0xFFC2CB, "heart", "flame"},
        {"Candy Cane", 0xFF4D5E, 0xF2F2F2, 0x2A0D12, 0xFFE8EA, "heart", "diamond"},
        {"Ember", 0xFF7A3C, 0xE23B3B, 0x2A1410, 0xFFE0A0, "flame", "diamond"},
        {"Sunset", 0xFF9A5A, 0xE0457B, 0x2A1220, 0xFFE3C9, "sun", "flower"},
        {"Pumpkin", 0xFF9A2E, 0x6A2E8F, 0x1D1024, 0xFFE2B8, "ghost", "flame"},
        {"Gold", 0xFFD35A, 0xE09A2B, 0x241C0C, 0xFFF3C4, "star", "diamond"},
        {"Lemon Soda", 0xF4E85A, 0x7DD66B, 0x1C2210, 0xFFFBD0, "drop", "sun"},
        {"Storm", 0xFFE95A, 0x9B6BFF, 0x15162E, 0xFFFFFF, "bolt", "star"},
        {"Mocha", 0xD9B08C, 0x8A6240, 0x20160F, 0xFFF0DC, "heart", "apple"},
        {"Matcha", 0x9BD66A, 0x5E9B3C, 0x14200E, 0xEAFFD2, "leaf", "mushroom"},
        {"Leaf", 0x5FD070, 0x2E9A5A, 0x10241A, 0xD6FFD0, "leaf", "clover"},
        {"Emerald", 0x3FE08C, 0x1E9E66, 0x0B2218, 0xD2FFE8, "gem", "leaf"},
        {"Mint", 0x62E0B5, 0x2BA88A, 0x0F2420, 0xE0FFF5, "clover", "leaf"},
        {"Mint Choco", 0x7FE3C0, 0x5B3B2A, 0x16130F, 0xE6FFF6, "leaf", "drumstick"},
        {"Aurora", 0x5BFFB8, 0x8F5BFF, 0x0B1228, 0xE0FFF4, "star", "snow"},
        {"Poison", 0xB6FF3C, 0x7A2FD1, 0x0F0A1C, 0xEEFFC4, "skull", "drop"},
        {"Aqua Soda", 0x6EF0E6, 0x3AB8D8, 0x0B2229, 0xDFFFFB, "drop", "snow"},
        {"Cyber Blue", 0x2DE2FF, 0x3A7BFF, 0x071427, 0xD6F8FF, "bolt", "cross"},
        {"Ocean Drop", 0x3FA9F5, 0x2A6FD6, 0x0E1F3A, 0xCFEFFF, "drop", "star"},
        {"Deep Sea", 0x2A9DB5, 0x124A6B, 0x04141F, 0xBFEFFF, "drop", "snow"},
        {"Frost", 0x9FE4FF, 0x6AA8FF, 0x101E30, 0xF0FBFF, "snow", "diamond"},
        {"Snow", 0xF2F8FF, 0xBFD6F2, 0x1A2236, 0xFFFFFF, "snow", "cloud"},
        {"Midnight", 0x6C7CFF, 0x3A3FA8, 0x0B0D24, 0xD8DCFF, "moon", "star"},
        {"Sapphire", 0x3E6BFF, 0x1B2F8F, 0x080C26, 0xCFDAFF, "gem", "diamond"},
        {"Grape", 0x9A5CF0, 0x5A2FA8, 0x1B1030, 0xE8D8FF, "gem", "apple"},
        {"Lavender", 0xC9A8FF, 0x8D7BE0, 0x1D1830, 0xF0E8FF, "moon", "feather"},
        {"Galaxy", 0xA77BFF, 0x4DB8FF, 0x0A0A1E, 0xFFFFFF, "star", "moon"},
        {"Steel", 0x9AA9BC, 0x4D5C70, 0x12171F, 0xE8EEF7, "sword", "gem"},
        {"Mono", 0xE6E6E6, 0x8A8A8A, 0x121212, 0xFFFFFF, "diamond", "cross"},
        {"Spring", 0xFFA6C9, 0x8FD66B, 0x20281A, 0xFFF0F7, "flower", "leaf"},
    };

    // name, primary, secondary, dark, accent, healthIcon, foodIcon, motif(Motifsのテクスチャ名)
    private static final Object[][] MOTIF = {
        {"Grass Block", 0x6DB944, 0x8B5A2B, 0x1A1208, 0xC8F59A, "mc_heart", "mc_apple", "grass_side"},
        {"Dirt", 0xA9773F, 0x6B4423, 0x1B120A, 0xE3C79A, "mc_heart", "mc_bread", "dirt"},
        {"Stone", 0xA8A8A8, 0x6E6E6E, 0x151515, 0xE6E6E6, "mc_heart", "mc_steak", "stone"},
        {"Cobblestone", 0x9A9A9A, 0x5A5A5A, 0x141414, 0xDADADA, "mc_heart", "mc_steak", "cobblestone"},
        {"Oak Planks", 0xC4A06A, 0x7A5C32, 0x1E150B, 0xF0DDB0, "mc_heart", "mc_bread", "oak_planks"},
        {"Cherry Planks", 0xF0B4BC, 0xB87F82, 0x2A1618, 0xFFE6EA, "mc_heart", "mc_apple", "cherry_planks"},
        {"Bricks", 0xC0553A, 0x8A8478, 0x241010, 0xF3D8CC, "mc_heart", "mc_steak", "bricks"},
        {"Sand", 0xEBDDA6, 0xC9B77A, 0x2A2412, 0xFFF6D2, "mc_heart", "mc_carrot", "sand"},
        {"Netherrack", 0xC84A4A, 0x7A2E2E, 0x200808, 0xFFB0A0, "mc_flame", "mc_steak", "netherrack"},
        {"End Stone", 0xEDEFB6, 0xBFC27E, 0x22230F, 0xFFFFE0, "mc_pearl", "mc_goldapple", "end_stone"},
        {"Obsidian", 0x8F4BFF, 0x2E1A55, 0x0A0612, 0xD8BFFF, "mc_heart", "mc_goldapple", "obsidian"},
        {"TNT", 0xE23B2E, 0xEDEDED, 0x240A08, 0xFFD0C8, "mc_tnt", "mc_apple", "tnt"},
        {"Diamond Ore", 0x3FE0D5, 0x8A8A8A, 0x0D1F22, 0xC8FFFB, "mc_diamond", "mc_goldapple", "diamond_ore"},
        {"Emerald Ore", 0x2ED16A, 0x8A8A8A, 0x0A1F12, 0xC4FFD8, "mc_emerald", "mc_bread", "emerald_ore"},
        {"Lapis Ore", 0x3F6AE0, 0x8A8A8A, 0x0B1230, 0xC8D8FF, "mc_lapis", "mc_carrot", "lapis_ore"},
        {"Redstone Ore", 0xE23B2E, 0x8A8A8A, 0x220B0A, 0xFFC0B8, "mc_redstone", "mc_steak", "redstone_ore"},
        {"Gold Block", 0xF8D847, 0xC08A10, 0x261D06, 0xFFF6B0, "mc_goldheart", "mc_goldapple", "gold_block"},
        {"Glowstone", 0xFFC95A, 0xD68A22, 0x2A1C08, 0xFFF1B0, "mc_heart", "mc_honey", "glowstone"},
        {"Ice", 0x9AD4FF, 0x6FB0F0, 0x0C1C30, 0xEAF6FF, "mc_heart", "mc_apple", "ice"},
        {"Lava", 0xFF8A1E, 0xC03A10, 0x240A04, 0xFFE08A, "mc_flame", "mc_steak", "lava"},
        {"Creeper", 0x5BA944, 0x2F6A25, 0x0D1A0B, 0xC4F0A8, "mc_creeper", "mc_apple", "creeper"},
        {"Zombie", 0x5E9E5A, 0x2A8F9A, 0x0C1A12, 0xBFE8B8, "mc_zombie", "mc_steak", "zombie"},
        {"Skeleton", 0xD8D8D2, 0x6A6A66, 0x161616, 0xFFFFFF, "mc_skeleton", "mc_steak", "skeleton"},
        {"Enderman", 0x8A3CFF, 0x2A1040, 0x08060C, 0xE2C8FF, "mc_pearl", "mc_apple", "enderman"},
        {"Slime Block", 0x6BCF5A, 0x3F8F36, 0x0E1A0C, 0xD0FFC4, "mc_slime", "mc_apple", "slime"},
        {"Spider", 0xC03030, 0x3A2E22, 0x100C08, 0xFF6B6B, "mc_heart", "mc_steak", "spider"},
        {"Blaze", 0xFFC02E, 0xE5731A, 0x241408, 0xFFF0A0, "mc_flame", "mc_steak", "blaze"},
        {"Ghast", 0xF2F2F2, 0x9ABFE8, 0x1A1E26, 0xFFFFFF, "mc_heart", "mc_apple", "ghast"},
        {"Wither Skeleton", 0x7C8DA0, 0x2A2A2A, 0x08080A, 0xD8E4F0, "mc_skeleton", "mc_goldapple", "wither"},
        {"Piglin", 0xE8A09A, 0xF2C230, 0x28120F, 0xFFE0C8, "mc_heart", "mc_steak", "piglin"},
        {"Sculk", 0x39E5D0, 0x14363F, 0x060F12, 0xB8FFF6, "mc_heart", "mc_apple", "sculk"},
        {"Honeycomb Block", 0xF6C531, 0x3A2A10, 0x22190A, 0xFFF0A0, "mc_heart", "mc_honey", "bee"},
        {"Crafting Table", 0xC4A06A, 0x6B4A2B, 0x1E150B, 0xF0DDB0, "mc_heart", "mc_bread", "crafting_table"},
    };

    public static final List<Theme> ALL = build();

    private static List<Theme> build() {
        List<Theme> l = new ArrayList<>();
        for (Object[] r : NORMAL) l.add(make(r, null));
        for (Object[] r : MOTIF) l.add(make(r, (String) r[7]));
        return List.copyOf(l);
    }

    private static Theme make(Object[] r, String motif) {
        String name = (String) r[0];
        return new Theme(name.toLowerCase().replace(' ', '_'), name, 0xFF000000 | (Integer) r[1], 0xFF000000 | (Integer) r[2],
            0xFF000000 | (Integer) r[3], 0xFF000000 | (Integer) r[4], (String) r[5], (String) r[6], motif);
    }

    /** v0.3.1までに使われた旧ID → 統合・改名後のID。 */
    private static final Map<String, String> RENAMED = Map.ofEntries(
        Map.entry("forest_leaf", "leaf"), Map.entry("mono_slate", "mono"), Map.entry("monochrome", "mono"),
        Map.entry("lavender_dream", "lavender"), Map.entry("snow_white", "snow"), Map.entry("rose_quartz", "sakura_moon"),
        Map.entry("night_feather", "grape"), Map.entry("blueberry", "midnight"), Map.entry("ice_mint", "aqua_soda"),
        Map.entry("pastel_sky", "cotton_candy"), Map.entry("jade", "emerald"), Map.entry("royal_gold", "gold"),
        Map.entry("amber", "gold"), Map.entry("desert", "mocha"), Map.entry("mocha_latte", "mocha"), Map.entry("chocolate", "mocha"),
        Map.entry("autumn", "ember"), Map.entry("volcano", "ember"), Map.entry("coral", "peach"), Map.entry("twilight", "neon_pink"),
        Map.entry("ruby", "crimson"), Map.entry("clover_mint", "mint"),
        Map.entry("warden", "sculk"), Map.entry("axolotl", "crafting_table"),
        Map.entry("slime", "slime_block"), Map.entry("bee", "honeycomb_block"), Map.entry("wither", "wither_skeleton"));

    /** 旧IDなら新IDに直す。それ以外はそのまま。 */
    public static String canonical(String id) {
        if (id == null) return null;
        return RENAMED.getOrDefault(id, id);
    }

    public static Theme byId(String id) {
        id = canonical(id);
        if (CustomTheme.ID.equals(id)) return CustomTheme.build();
        for (Theme t : ALL) if (t.id().equals(id)) return t;
        return null;
    }

    /** 選択肢の一覧: 通常 → マイクラモチーフ → 末尾にカスタム。 */
    public static List<Theme> choices() {
        List<Theme> l = new ArrayList<>(ALL);
        l.add(CustomTheme.build());
        return l;
    }
}
