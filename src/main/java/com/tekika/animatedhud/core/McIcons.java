package com.tekika.animatedhud.core;

import java.util.List;
import java.util.Map;

/** マイクラ風アイコン(顔などのドット絵と、固定色のマスク)。 */
final class McIcons {
    private McIcons() {}

    /** 9x9のドット絵。文字は palette で色に引く。'.'は透明。 */
    private static IconShape pixel(String id, String name, Map<Character, Integer> pal, String... rows) {
        int[] px = new int[81];
        for (int y = 0; y < 9; y++) for (int x = 0; x < 9; x++) {
            char c = rows[y].charAt(x);
            px[y * 9 + x] = c == '.' ? 0 : 0xFF000000 | pal.get(c);
        }
        return new IconShape(id, name, null, 0, px);
    }

    private static IconShape fixed(String id, String name, int color, String... mask) {
        return new IconShape(id, name, mask, 0xFF000000 | color, null);
    }

    static void addAll(List<IconShape> l) {
        // ---- 顔・ブロック(ドット絵) ----
        l.add(pixel("mc_creeper", "Creeper", Map.of('O', 0x1B2B17, 'g', 0x5BA944, 'G', 0x3E7F2E, 'h', 0x7BC85F, 'K', 0x0D0D0D),
            "OOOOOOOOO",
            "OghgGghgO",
            "OKKgggKKO",
            "OKKgggKKO",
            "OgggKgggO",
            "OggKKKggO",
            "OggKgKggO",
            "OgGgggGgO",
            "OOOOOOOOO"));
        l.add(pixel("mc_zombie", "Zombie", Map.of('O', 0x1F3A22, 'z', 0x5E9E5A, 'Z', 0x3E6E40, 'K', 0x22304A),
            "OOOOOOOOO",
            "OzzzzzzzO",
            "OzKKzKKzO",
            "OzKKzKKzO",
            "OzzzZzzzO",
            "OzZzzzZzO",
            "OzzZZZzzO",
            "OzzzzzzzO",
            "OOOOOOOOO"));
        l.add(pixel("mc_skeleton", "Skeleton", Map.of('O', 0x3A3A3A, 'w', 0xDADAD6, 'W', 0xB4B4B0, 'K', 0x2A2A2A),
            "OOOOOOOOO",
            "OwwwwwwwO",
            "OwKKwKKwO",
            "OwKKwKKwO",
            "OwwwwwwwO",
            "OwwKKKwwO",
            "OwwwwwwwO",
            "OwWwwwWwO",
            "OOOOOOOOO"));
        l.add(pixel("mc_slime", "Slime", Map.of('O', 0x2F5A2A, 's', 0x7EBF6E, 'S', 0x5C9A4E, 'K', 0x1E3A1B),
            "OOOOOOOOO",
            "OsssssssO",
            "OsSsssSsO",
            "OsKKsKKsO",
            "OsKKsKKsO",
            "OsssssssO",
            "OssKKKssO",
            "OsssssssO",
            "OOOOOOOOO"));
        l.add(pixel("mc_tnt", "TNT", Map.of('O', 0x3A0F0D, 'r', 0xC8312B, 'R', 0x8F1F1B, 'w', 0xEDEDED, 'K', 0x1A1A1A),
            "OOOOOOOOO",
            "OrrrrrrrO",
            "OrrrrrrrO",
            "OwwwwwwwO",
            "OwKwKwKwO",
            "OwwwwwwwO",
            "OrrrrrrRO",
            "OrRrrrRrO",
            "OOOOOOOOO"));
        l.add(pixel("mc_pearl", "Ender Pearl", Map.of('O', 0x07241B, 'e', 0x1F8A6A, 'E', 0x0B3B2E, 'l', 0x5BE3B0),
            "..OOOOO..",
            ".OeeeeeO.",
            "OelleeeeO",
            "OleeEEeeO",
            "OeeEEEEeO",
            "OeeEEEEeO",
            "OeeeEEeeO",
            ".OeeeeeO.",
            "..OOOOO.."));

        // ---- 固定色のマスク(体力・満腹度) ----
        l.add(fixed("mc_heart", "Heart", 0xE0302F, ".##.##.", "#######", "#######", "#######", ".#####.", "..###..", "...#..."));
        l.add(fixed("mc_goldheart", "Golden Heart", 0xF2C230, ".##.##.", "#######", "#######", "#######", ".#####.", "..###..", "...#..."));
        l.add(fixed("mc_flame", "Flame", 0xFF8A1E, "...#...", "..##...", "..###.#", ".######", ".######", ".#####.", "..###.."));
        l.add(fixed("mc_diamond", "Diamond", 0x3FE0D5, "...#...", "..###..", ".#####.", "#######", ".#####.", "..###..", "...#..."));
        l.add(fixed("mc_emerald", "Emerald", 0x2ED16A, ".#####.", "#######", "#######", ".#####.", "..###..", "...#...", "......."));
        l.add(fixed("mc_lapis", "Lapis Lazuli", 0x3F6AE0, ".#####.", "#######", "#######", ".#####.", "..###..", "...#...", "......."));
        l.add(fixed("mc_redstone", "Redstone", 0xD02A1F, "...#...", "...#...", "..###..", ".#####.", "#######", "#######", ".#####."));
        l.add(fixed("mc_apple", "Apple", 0xE23B2E, "...#...", ".##.##.", "#######", "#######", "#######", ".#####.", "..#.#.."));
        l.add(fixed("mc_goldapple", "Golden Apple", 0xF2C230, "...#...", ".##.##.", "#######", "#######", "#######", ".#####.", "..#.#.."));
        l.add(fixed("mc_steak", "Steak", 0xB5651D, "...###.", "..#####", "..#####", "..####.", ".###...", "###....", ".#....."));
        l.add(fixed("mc_bread", "Bread", 0xD9A05A, ".......", ".#####.", "#######", "#######", "#######", ".#####.", "......."));
        l.add(fixed("mc_carrot", "Carrot", 0xF28A1E, "....##.", "...#.#.", "..###..", ".###...", "###....", "##.....", "#......"));
        l.add(fixed("mc_honey", "Honey Bottle", 0xF0A81E, "...#...", "...#...", "..###..", ".#####.", "#######", "#######", ".#####."));
        // ---- 防具・空気(マイクラ風の既定) ----
        l.add(fixed("mc_armor", "Chestplate", 0xC8CDD6, "##...##", "#######", "#######", ".#####.", ".#####.", ".#####.", ".#####."));
        l.add(fixed("mc_bubble", "Air Bubble", 0xA6E0FF, "..###..", ".#...#.", "#.##..#", "#.#...#", "#.....#", ".#...#.", "..###.."));
    }
}
