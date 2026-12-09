package com.tekika.animatedhud.core;

import java.awt.image.BufferedImage;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

/**
 * マイクラモチーフ用の16x16ピクセルテクスチャ(手続き生成)。同じIDなら毎回同じ絵になる。MC非依存。
 * 戻り値はARGB(不透明)の256要素。未知のIDはnull。
 */
public final class Motifs {
    private Motifs() {}

    public static final int N = 16;

    /** ゲーム本体のテクスチャを読む係(MODが設定する)。pathは "textures/block/stone.png" のような形。無ければnullを返す。 */
    public interface Provider { BufferedImage load(String path); }

    private static volatile Provider provider;
    private static final Map<String, int[]> CACHE = new ConcurrentHashMap<>();

    public static void setProvider(Provider p) { provider = p; CACHE.clear(); }

    public static void clearCache() { CACHE.clear(); }

    /**
     * 16x16のARGB(不透明)。provider があればゲーム本体(リソースパック適用後)のテクスチャから作り、
     * 無い/読めないときは手続き生成の絵にフォールバックする。未知のIDはnull。
     */
    public static int[] tile(String id) {
        int[] c = CACHE.get(id);
        if (c != null) return c;
        int[] t = null;
        Provider p = provider;
        if (p != null) {
            try { t = fromGame(id, p); } catch (Exception e) { t = null; }
        }
        if (t == null) t = procedural(id);
        if (t != null) CACHE.put(id, t);
        return t;
    }

    /** いまの provider でゲーム本体のテクスチャから実際に作れるか(Verify用)。 */
    public static boolean loadsFromGame(String id) {
        Provider p = provider;
        if (p == null) return false;
        try { return fromGame(id, p) != null; } catch (Exception e) { return false; }
    }

    /** ゲーム本体のテクスチャを使うテーマか(Verify用)。 */
    public static boolean hasGameRecipe(String id) { return GAME.containsKey(id); }

    private static int[] procedural(String id) {
        Random r = new Random(id.hashCode() * 31L + 7);
        switch (id) {
            case "grass_side": return grassSide(r);
            case "dirt": return withSpecks(noise(r, 0x8B5A2B, 0x79502A, 0x9A6A3A, 0x6B4423, 0x5B3A1D), r, 6, 0x5B3A1D, 0xA67C4A);
            case "stone": return withSpecks(noise(r, 0x8A8A8A, 0x7C7C7C, 0x969696, 0x6E6E6E), r, 8, 0x646464, 0x9E9E9E);
            case "cobblestone": return cobble(r);
            case "sculk": return warden(r);
            case "crafting_table": return craftingTable(r);
            case "oak_planks": return planks(r, new int[]{0xB8945F, 0xA98652, 0xC4A06A}, 0x7A5C32, 0x9A7843);
            case "cherry_planks": return planks(r, new int[]{0xE8B5B0, 0xDFA6A3, 0xF0C4BF}, 0xB87F82, 0xD39A9A);
            case "bricks": return bricks(r);
            case "sand": return withSpecks(noise(r, 0xE4D6A0, 0xDACB92, 0xEEE1AE, 0xD2C388), r, 7, 0xC4B57C, 0xF4EAC0);
            case "netherrack": return withSpecks(noise(r, 0x7A2E2E, 0x6A2424, 0x8A3838, 0x5A1C1C, 0x9A4545), r, 10, 0x451212, 0xB05858);
            case "end_stone": return withSpecks(noise(r, 0xE2E6A8, 0xD8DCA0, 0xEDF0BC, 0xCBCF8E), r, 9, 0xB8BC7C, 0xF8FACC);
            case "obsidian": return withSpecks(noise(r, 0x1B1030, 0x150C26, 0x241442, 0x2E1A55), r, 9, 0x4B2A8A, 0x0C0618);
            case "tnt": return tnt(r);
            case "diamond_ore": return ore(r, 0x3FE0D5, 0x9FFFF8, 0x1FA8B3);
            case "emerald_ore": return ore(r, 0x2ED16A, 0xA8FFC4, 0x1B8F47);
            case "lapis_ore": return ore(r, 0x2F58D0, 0x7A9CFF, 0x1B3A94);
            case "redstone_ore": return ore(r, 0xE23B2E, 0xFF8A7A, 0x9A1A12);
            case "gold_block": return goldBlock(r);
            case "glowstone": return cells(r, 10, new int[]{0xFFE9A0, 0xF9C75B, 0xE9A93A, 0xD68A22}, 0x9A5F1A);
            case "ice": return ice(r);
            case "lava": return cells(r, 9, new int[]{0xFFB22E, 0xF78A1E, 0xE8561A, 0xFFD35A}, 0x9A2A08);
            case "creeper": return creeper(r);
            case "zombie": return zombie(r);
            case "skeleton": return skeleton(r);
            case "enderman": return withSpecks(noise(r, 0x101015, 0x16161C, 0x0B0B0F), r, 9, 0xA24BFF, 0x7A2FD1);
            case "slime": return slime(r);
            case "spider": return spider(r);
            case "blaze": return blaze(r);
            case "ghast": return ghast(r);
            case "wither": return withSpecks(noise(r, 0x1F1F22, 0x2A2A2E, 0x141416, 0x353538), r, 7, 0x5C8AA8, 0x4A6E86);
            case "piglin": return piglin(r);
            case "warden": return warden(r);
            case "bee": return bee(r);
            case "axolotl": return withSpecks(noise(r, 0xF2A8C8, 0xEC9BBD, 0xF8B8D4, 0xE48CB0), r, 10, 0xC8607F, 0xFFD6E6);
            default: return null;
        }
    }

    // ---------- 部品 ----------
    private static int rgb(int c) { return 0xFF000000 | c; }

    /** 並べた順に出やすい(先頭の色が多い)ノイズ。 */
    private static int[] noise(Random r, int... pal) {
        int[] t = new int[N * N];
        for (int i = 0; i < t.length; i++) t[i] = rgb(pal[(int) (Math.pow(r.nextDouble(), 1.5) * pal.length)]);
        return t;
    }

    private static void put(int[] t, int x, int y, int c) { if (x >= 0 && y >= 0 && x < N && y < N) t[y * N + x] = rgb(c); }

    private static void rect(int[] t, int x, int y, int w, int h, int c) {
        for (int j = 0; j < h; j++) for (int i = 0; i < w; i++) put(t, x + i, y + j, c);
    }

    private static int[] withSpecks(int[] t, Random r, int n, int... pal) {
        for (int i = 0; i < n; i++) put(t, r.nextInt(N), r.nextInt(N), pal[r.nextInt(pal.length)]);
        return t;
    }

    // ---------- ブロック ----------
    private static int[] grassSide(Random r) {
        int[] t = noise(r, 0x8B5A2B, 0x79502A, 0x9A6A3A, 0x6B4423);
        int[] g = {0x5FA83A, 0x4F9530, 0x6DB944, 0x3F8528};
        for (int x = 0; x < N; x++) {
            int d = 3 + r.nextInt(3);
            for (int y = 0; y < d; y++) put(t, x, y, g[r.nextInt(g.length)]);
        }
        return t;
    }

    private static int[] planks(Random r, int[] pal, int seam, int grain) {
        int[] t = new int[N * N];
        for (int b = 0; b < 4; b++) {
            int base = pal[r.nextInt(pal.length)];
            for (int y = b * 4; y < b * 4 + 3; y++) for (int x = 0; x < N; x++) put(t, x, y, r.nextInt(5) == 0 ? pal[r.nextInt(pal.length)] : base);
            for (int x = 0; x < N; x++) put(t, x, b * 4 + 3, seam);
            int jx = 2 + (b % 2) * 8 + r.nextInt(3);
            for (int y = b * 4; y < b * 4 + 3; y++) put(t, jx, y, seam);
        }
        return withSpecks(t, r, 14, grain);
    }

    private static int[] bricks(Random r) {
        int[] t = noise(r, 0xA5472F, 0x95402B, 0xB55038, 0x8A3A26);
        int mortar = 0xBDB6A8, mortar2 = 0xA8A294;
        for (int row = 0; row < 4; row++) {
            int my = row * 4 + 3;
            for (int x = 0; x < N; x++) put(t, x, my, r.nextBoolean() ? mortar : mortar2);
            int[] xs = row % 2 == 0 ? new int[]{7} : new int[]{3, 11};
            for (int x : xs) for (int y = row * 4; y < row * 4 + 3; y++) put(t, x, y, mortar2);
        }
        return t;
    }

    /** 周期的なボロノイ分割: 各セルを色パレットから塗り、セルの境目を borderColor にする。 */
    private static int[] cells(Random r, int n, int[] pal, int border) {
        double[][] seed = new double[n][2];
        for (double[] sd : seed) { sd[0] = r.nextDouble() * N; sd[1] = r.nextDouble() * N; }
        int[] t = new int[N * N];
        for (int y = 0; y < N; y++) for (int x = 0; x < N; x++) {
            double d1 = 1e9, d2 = 1e9; int k = 0;
            for (int i = 0; i < n; i++) {
                double dx = Math.abs(x + 0.5 - seed[i][0]), dy = Math.abs(y + 0.5 - seed[i][1]);
                dx = Math.min(dx, N - dx); dy = Math.min(dy, N - dy);
                double d = Math.sqrt(dx * dx + dy * dy);
                if (d < d1) { d2 = d1; d1 = d; k = i; } else if (d < d2) d2 = d;
            }
            t[y * N + x] = rgb(d2 - d1 < 1.25 ? border : pal[(k + (r.nextInt(7) == 0 ? 1 : 0)) % pal.length]);
        }
        return t;
    }

    private static int[] cobble(Random r) {
        return cells(r, 8, new int[]{0x7F7F7F, 0x8E8E8E, 0x707070, 0x999999, 0x777777}, 0x4B4B4B);
    }

    private static int[] craftingTable(Random r) {
        int[] t = planks(r, new int[]{0xA2824F, 0x98794A, 0xAD8C57}, 0x6D5632, 0x86683C);
        rect(t, 0, 0, N, 4, 0x6B4A2B);
        for (int x = 1; x < N; x += 3) put(t, x, 1, 0x3E2A18);
        rect(t, 3, 7, 3, 6, 0x4A3320); rect(t, 10, 7, 3, 6, 0x4A3320);
        return t;
    }

    private static int[] tnt(Random r) {
        int[] t = noise(r, 0xD13B2C, 0xC0301F, 0xDA4636);
        for (int y = 5; y <= 10; y++) for (int x = 0; x < N; x++) put(t, x, y, r.nextInt(4) == 0 ? 0xDDDDDD : 0xEDEDED);
        int k = 0x1A1A1A;
        for (int x = 3; x <= 5; x++) put(t, x, 6, k);
        for (int y = 7; y <= 9; y++) put(t, 4, y, k);                    // T
        for (int y = 6; y <= 9; y++) { put(t, 7, y, k); put(t, 9, y, k); } // N
        put(t, 8, 7, k); put(t, 8, 8, k);
        for (int x = 11; x <= 13; x++) put(t, x, 6, k);
        for (int y = 7; y <= 9; y++) put(t, 12, y, k);                   // T
        return t;
    }

    private static int[] ore(Random r, int c1, int c2, int c3) {
        int[] t = withSpecks(noise(r, 0x7F7F7F, 0x777777, 0x888888, 0x6F6F6F), r, 10, 0x666666, 0x929292);
        int[][] at = {{1, 1}, {8, 1}, {4, 6}, {11, 6}, {1, 11}, {8, 11}};
        for (int[] p : at) {
            int x = p[0] + r.nextInt(2), y = p[1] + r.nextInt(2);
            for (int j = 0; j < 3; j++) for (int i = 0; i < 3; i++) {
                if ((i == 0 || i == 2) && (j == 0 || j == 2) && r.nextBoolean()) continue; // 角を欠けさせて丸みを出す
                put(t, x + i, y + j, c1);
            }
            put(t, x, y, c2); put(t, x + 1, y, c2); put(t, x, y + 1, c2);
            put(t, x + 2, y + 2, c3); put(t, x + 1, y + 2, c3); put(t, x + 2, y + 1, c3);
        }
        return t;
    }

    private static int[] goldBlock(Random r) {
        int[] t = new int[N * N];
        int[] base = {0xF6D03C, 0xF8D845, 0xF3C834};
        for (int i = 0; i < t.length; i++) t[i] = rgb(base[r.nextInt(5) == 0 ? r.nextInt(3) : 0]);
        for (int i = 0; i < N; i++) { put(t, i, 0, 0xFFF08A); put(t, 0, i, 0xFFF08A); put(t, i, N - 1, 0xDBA213); put(t, N - 1, i, 0xDBA213); }
        for (int i = 1; i < N - 1; i++) { put(t, i, 1, 0xFCE46A); put(t, 1, i, 0xFCE46A); put(t, i, N - 2, 0xE8B724); put(t, N - 2, i, 0xE8B724); }
        for (int i = 0; i < 4; i++) put(t, 4 + i, 9 - i, 0xFFF9C2); // 斜めの光
        for (int i = 0; i < 3; i++) put(t, 10 + i, 6 - i, 0xFFF9C2);
        return t;
    }

    private static int[] ice(Random r) {
        int[] t = noise(r, 0xA6D8FF, 0x94CBF7, 0xB8E4FF, 0x86BEEF);
        for (int off : new int[]{2, 9}) for (int i = 0; i < N; i++) if (r.nextInt(5) != 0) put(t, i, (i + off) % N, 0xE8F6FF);
        return t;
    }

    // ---------- モブ ----------
    private static int[] creeper(Random r) {
        int[] t = noise(r, 0x5BA944, 0x4F9A3B, 0x6BBA52, 0x3E7F2E);
        for (int i = 0; i < 12; i++) rect(t, r.nextInt(N - 1), r.nextInt(N - 1), 2, 2, 0x2F6A25);
        for (int i = 0; i < 8; i++) put(t, r.nextInt(N), r.nextInt(N), 0x8AD070);
        return t;
    }

    private static int[] zombie(Random r) {
        int[] t = noise(r, 0x5E9E5A, 0x56925A, 0x6BAE66, 0x4A8250);
        for (int y = 11; y < N; y++) for (int x = 0; x < N; x++) put(t, x, y, new int[]{0x2A8F9A, 0x257F8A, 0x339FAA}[r.nextInt(3)]);
        return t;
    }

    private static int[] skeleton(Random r) {
        int[] t = noise(r, 0xCFCFCB, 0xC2C2BD, 0xDCDCD8, 0xB0B0AB);
        for (int y : new int[]{4, 8, 12}) for (int x = 2; x <= 13; x++) if (x % 4 != 3) put(t, x, y, 0x4A4A46);
        return withSpecks(t, r, 8, 0x8A8A86);
    }

    private static int[] slime(Random r) {
        int[] t = noise(r, 0x5DBB4E, 0x55B046, 0x66C957, 0x4FA843);
        for (int y = 0; y < N; y++) for (int x = 0; x < N; x++)
            if (Math.min(Math.min(x, y), Math.min(N - 1 - x, N - 1 - y)) < 2) put(t, x, y, new int[]{0x85E070, 0x7AD966, 0x8FEA7A}[r.nextInt(3)]);
        rect(t, 5, 5, 6, 6, 0x3F9035);
        rect(t, 6, 6, 4, 4, 0x2F7A2A);
        return t;
    }

    private static int[] spider(Random r) {
        int[] t = noise(r, 0x2B2118, 0x211A13, 0x33291E, 0x1A140F);
        for (int[] p : new int[][]{{3, 3}, {10, 4}, {5, 10}, {11, 12}}) { put(t, p[0], p[1], 0xC21B1B); put(t, p[0] + 2, p[1], 0xFF4040); }
        return t;
    }

    private static int[] blaze(Random r) {
        int[] t = new int[N * N];
        int[] pal = {0xF9C434, 0xF0A82A, 0xE58A1B, 0xFFD866};
        for (int y = 0; y < N; y++) for (int x = 0; x < N; x++)
            put(t, x, y, x % 5 == 4 ? 0x3A2410 : pal[(int) (Math.pow(r.nextDouble(), 1.4) * pal.length)]);
        for (int y = 0; y < N; y++) for (int x = 1; x < N; x += 5) put(t, x, y, 0xFFE98A);
        return t;
    }

    private static int[] ghast(Random r) {
        int[] t = noise(r, 0xF3F3F3, 0xE9E9E9, 0xDADADA, 0xCFCFCF);
        for (int y = 9; y < N; y++) { put(t, 7, y, 0x7FB8FF); put(t, 8, y, r.nextBoolean() ? 0x9CCBFF : 0x7FB8FF); }
        return t;
    }

    private static int[] piglin(Random r) {
        int[] t = noise(r, 0xD98B8B, 0xCF7F7F, 0xE39A9A, 0xC47373);
        int[] gold = {0xF2C230, 0xE0A820, 0xFFD966};
        for (int x = 0; x < N; x++) for (int y : new int[]{0, 1, 14, 15}) put(t, x, y, gold[r.nextInt(3)]);
        return t;
    }

    private static int[] warden(Random r) {
        int[] t = noise(r, 0x0F2A33, 0x0B2028, 0x14363F, 0x081A20);
        for (int y : new int[]{4, 9, 13}) for (int x = 1; x < N; x += 2 + r.nextInt(2)) put(t, x, y, r.nextBoolean() ? 0x39E5D0 : 0x1FB8A8);
        return withSpecks(t, r, 6, 0x39E5D0);
    }

    private static int[] bee(Random r) {
        int[] t = new int[N * N];
        int[] yel = {0xF6C531, 0xEDB82A, 0xFFD54A}, blk = {0x2A2013, 0x1F170E};
        for (int y = 0; y < N; y++) for (int x = 0; x < N; x++)
            put(t, x, y, (y % 7) < 4 ? yel[r.nextInt(yel.length)] : blk[r.nextInt(blk.length)]);
        return t;
    }


    // ====================================================================
    // ゲーム本体のテクスチャから作る(リソースパック適用後の絵)。著作物をMODに同梱せず、実行時に読む。
    // ====================================================================
    // b:ブロック名 / g:草ブロック(側面+オーバーレイ) / f:エンティティの顔 "パス:x,y,w,h:基準幅[:重ねるテクスチャ]"
    private static final Map<String, String> GAME = Map.ofEntries(
        Map.entry("grass_side", "g"),
        Map.entry("dirt", "b:dirt"), Map.entry("stone", "b:stone"), Map.entry("cobblestone", "b:cobblestone"),
        Map.entry("oak_planks", "b:oak_planks"), Map.entry("cherry_planks", "b:cherry_planks"), Map.entry("bricks", "b:bricks"),
        Map.entry("sand", "b:sand"), Map.entry("netherrack", "b:netherrack"), Map.entry("end_stone", "b:end_stone"),
        Map.entry("obsidian", "b:obsidian"), Map.entry("tnt", "b:tnt_side"), Map.entry("diamond_ore", "b:diamond_ore"),
        Map.entry("emerald_ore", "b:emerald_ore"), Map.entry("lapis_ore", "b:lapis_ore"), Map.entry("redstone_ore", "b:redstone_ore"),
        Map.entry("gold_block", "b:gold_block"), Map.entry("glowstone", "b:glowstone"), Map.entry("ice", "b:ice"),
        Map.entry("lava", "b:lava_still"), Map.entry("slime", "b:slime_block"), Map.entry("sculk", "b:sculk"),
        Map.entry("bee", "b:honeycomb_block"), Map.entry("crafting_table", "b:crafting_table_front"),
        Map.entry("creeper", "f:entity/creeper/creeper:8,8,8,8:64"),
        Map.entry("zombie", "f:entity/zombie/zombie:8,8,8,8:64"),
        Map.entry("skeleton", "f:entity/skeleton/skeleton:8,8,8,8:64"),
        Map.entry("enderman", "f:entity/enderman/enderman:8,8,8,8:64:entity/enderman/enderman_eyes"),
        Map.entry("spider", "f:entity/spider/spider:40,12,8,8:64"),
        Map.entry("blaze", "f:entity/blaze/blaze:8,8,8,8:64"),
        Map.entry("ghast", "f:entity/ghast/ghast:16,16,16,16:64"),
        Map.entry("wither", "f:entity/skeleton/wither_skeleton:8,8,8,8:64"),
        Map.entry("piglin", "f:entity/piglin/piglin:9,8,8,8:64"));

    private static BufferedImage png(Provider p, String rel) { return p.load("textures/" + rel + ".png"); }

    private static int[] fromGame(String id, Provider p) {
        String spec = GAME.get(id);
        if (spec == null) return null;
        if (spec.equals("g")) {
            int[] side = blockTile(png(p, "block/grass_block_side"));
            if (side == null) return null;
            BufferedImage ov = png(p, "block/grass_block_side_overlay");
            if (ov != null) {
                int[] o = regionRaw(ov, 0, 0, ov.getWidth(), ov.getWidth());
                for (int i = 0; i < side.length; i++) {
                    int a = o[i] >>> 24;
                    if (a == 0) continue;
                    int tr = ((o[i] >> 16) & 255) * 0x79 / 255, tg = ((o[i] >> 8) & 255) * 0xC0 / 255, tb = (o[i] & 255) * 0x5A / 255; // 草の色(平原)で着色
                    int sc = side[i];
                    int r = ((sc >> 16) & 255) * (255 - a) / 255 + tr * a / 255, g = ((sc >> 8) & 255) * (255 - a) / 255 + tg * a / 255, b = (sc & 255) * (255 - a) / 255 + tb * a / 255;
                    side[i] = 0xFF000000 | (r << 16) | (g << 8) | b;
                }
            }
            return side;
        }
        String[] part = spec.split(":");
        if (part[0].equals("b")) return blockTile(png(p, "block/" + part[1]));
        // f:パス:x,y,w,h:基準幅[:重ねるテクスチャ]
        BufferedImage img = png(p, part[1]);
        if (img == null) return null;
        String[] rr = part[2].split(",");
        double f = img.getWidth() / Double.parseDouble(part[3]);
        int[] base = regionTile(img, (int) (Integer.parseInt(rr[0]) * f), (int) (Integer.parseInt(rr[1]) * f), (int) (Integer.parseInt(rr[2]) * f), (int) (Integer.parseInt(rr[3]) * f));
        if (part.length > 4) {
            BufferedImage ov = png(p, part[4]);
            if (ov != null) {
                double f2 = ov.getWidth() / Double.parseDouble(part[3]);
                int[] o = regionRaw(ov, (int) (Integer.parseInt(rr[0]) * f2), (int) (Integer.parseInt(rr[1]) * f2), (int) (Integer.parseInt(rr[2]) * f2), (int) (Integer.parseInt(rr[3]) * f2));
                for (int i = 0; i < base.length; i++) if ((o[i] >>> 24) > 40) base[i] = o[i] | 0xFF000000;
            }
        }
        return base;
    }

    /** ブロックのテクスチャ(アニメ用の縦長なら1コマ目)を16x16に。 */
    private static int[] blockTile(BufferedImage img) {
        if (img == null) return null;
        int w = img.getWidth();
        return regionTile(img, 0, 0, w, Math.min(w, img.getHeight()));
    }

    /**
     * 画像の一部(x,y,w,h)を16x16にする。拡大は最近傍(ドットをそのまま大きく)、縮小は面積平均(細い線を潰さない)。
     * 透けた所は暗い灰色の上に重ねて不透明にする。絵柄そのものは変えない。
     */
    private static int[] regionRaw(BufferedImage img, int rx, int ry, int rw, int rh) {
        int[] t = new int[N * N];
        rw = Math.max(1, rw); rh = Math.max(1, rh);
        for (int y = 0; y < N; y++) for (int x = 0; x < N; x++) {
            int x0 = rx + x * rw / N, x1 = Math.max(x0 + 1, rx + (x + 1) * rw / N);
            int y0 = ry + y * rh / N, y1 = Math.max(y0 + 1, ry + (y + 1) * rh / N);
            long sa = 0, sr = 0, sg = 0, sb = 0; int n = 0;
            for (int yy = y0; yy < y1; yy++) for (int xx = x0; xx < x1; xx++) {
                int c = img.getRGB(Math.min(img.getWidth() - 1, xx), Math.min(img.getHeight() - 1, yy));
                int a = c >>> 24;
                sa += a; sr += ((c >> 16) & 255) * a; sg += ((c >> 8) & 255) * a; sb += (c & 255) * a; n++;
            }
            int a = (int) (sa / n);
            int r = sa == 0 ? 0 : (int) (sr / sa), g = sa == 0 ? 0 : (int) (sg / sa), b = sa == 0 ? 0 : (int) (sb / sa);
            t[y * N + x] = (a << 24) | (r << 16) | (g << 8) | b;
        }
        return t;
    }

    /** regionRaw の透けた所を、中間の灰色(0x60)の上に重ねて不透明にしたもの。 */
    private static int[] regionTile(BufferedImage img, int rx, int ry, int rw, int rh) {
        int[] t = regionRaw(img, rx, ry, rw, rh);
        for (int i = 0; i < t.length; i++) {
            int c = t[i], a = c >>> 24;
            if (a < 255) {
                int r = ((c >> 16) & 255) * a / 255 + 0x60 * (255 - a) / 255, g = ((c >> 8) & 255) * a / 255 + 0x60 * (255 - a) / 255, b = (c & 255) * a / 255 + 0x60 * (255 - a) / 255;
                t[i] = 0xFF000000 | (r << 16) | (g << 8) | b;
            } else t[i] = 0xFF000000 | (c & 0xFFFFFF);
        }
        return t;
    }

    // ====================================================================
    // アイコン: テーマのテクスチャそのものから9x9のドット絵(ARGB 81要素)を作る
    // ====================================================================

    private static int shade(int c, float f) {
        int r = Math.min(255, Math.round(((c >> 16) & 255) * f)), g = Math.min(255, Math.round(((c >> 8) & 255) * f)), b = Math.min(255, Math.round((c & 255) * f));
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private static int avg(int[] tile) {
        long r = 0, g = 0, b = 0;
        for (int c : tile) { r += (c >> 16) & 255; g += (c >> 8) & 255; b += c & 255; }
        int n = tile.length;
        return 0xFF000000 | ((int) (r / n) << 16) | ((int) (g / n) << 8) | (int) (b / n);
    }

    private static int sample(int[] tile, double u, double v) {
        int x = Math.max(0, Math.min(N - 1, (int) u)), y = Math.max(0, Math.min(N - 1, (int) v));
        return tile[y * N + x];
    }

    private static final String[] HEART = {".##.##.", "#######", "#######", "#######", ".#####.", "..###..", "...#..."};
    private static final String[] DRUMSTICK = {"...###.", "..#####", "..#####", "..####.", ".###...", "###....", ".#....."};
    private static final String[] CHEST = {"##...##", "#######", "#######", ".#####.", ".#####.", ".#####.", ".#####."};

    /** 体力用: ハートの形に、テーマのテクスチャをそのまま敷いたもの。 */
    public static int[] heartIcon(String motif) { return maskIcon(motif, HEART); }

    /** 満腹度用: 骨付き肉の形に、テクスチャを敷いたもの。 */
    public static int[] foodIcon(String motif) { return maskIcon(motif, DRUMSTICK); }

    /** 防具用: 胸当ての形に、テクスチャを敷いたもの。 */
    public static int[] armorIcon(String motif) { return maskIcon(motif, CHEST); }

    /** 7x7のマスクの形に、16x16のテクスチャを縮小せず標本化して敷く(縁は濃い色、上辺は明るく下辺は暗く)。 */
    private static int[] maskIcon(String motif, String[] mask) {
        int[] t = tile(motif);
        if (t == null) return new int[81];
        int outline = shade(avg(t), 0.25f);
        boolean[][] m = new boolean[9][9];
        for (int y = 0; y < 7; y++) for (int x = 0; x < 7; x++) m[y + 1][x + 1] = mask[y].charAt(x) == '#';
        int[] px = new int[81];
        for (int y = 0; y < 9; y++) for (int x = 0; x < 9; x++) {
            if (m[y][x]) {
                int c = sample(t, (x - 1) * 16 / 7.0, (y - 1) * 16 / 7.0);
                boolean edgeTop = !m[y - 1][x], edgeBottom = !m[y + 1][x];
                if (edgeTop) c = shade(c, 1.15f); else if (edgeBottom) c = shade(c, 0.8f);
                px[y * 9 + x] = c;
            } else {
                boolean near = (x > 0 && m[y][x - 1]) || (x < 8 && m[y][x + 1]) || (y > 0 && m[y - 1][x]) || (y < 8 && m[y + 1][x]);
                if (near) px[y * 9 + x] = outline;
            }
        }
        return px;
    }
}
