package com.tekika.animatedhud.core;

import java.awt.image.BufferedImage;

import static com.tekika.animatedhud.core.PresetBaker.*;

/**
 * マイクラモチーフテーマのホットバー・選択枠・経験値バー。ドット絵のまま(補間なし)S倍に拡大して作る。
 * ホットバーは「9個のブロックを横一列に並べた」見た目で、中央の16x16(アイテムの下)だけ暗くして
 * アイテムが見やすいようにしてある。
 */
final class MotifBaker {
    private MotifBaker() {}

    static BufferedImage hotbar(Theme t) {
        int W = HOTBAR_W * S, H = HOTBAR_H * S;
        BufferedImage im = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
        int[] tile = Motifs.tile(t.motif());
        int frame = withAlpha(mix(t.dark(), 0xFF000000, 0.35f), 240);
        for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) im.setRGB(x, y, frame);
        if (tile == null) return im;
        int cell = 20 * S;
        // アイテムの下(中央16x16)は、テクスチャの平均色に寄せて暗くする。柄は残しつつ、色相はそのまま(暗い色を混ぜて濁らせない)
        long ar = 0, ag = 0, ab = 0;
        for (int c : tile) { ar += (c >> 16) & 255; ag += (c >> 8) & 255; ab += c & 255; }
        int avg = 0xFF000000 | ((int) (ar / tile.length) << 16) | ((int) (ag / tile.length) << 8) | (int) (ab / tile.length);
        for (int i = 0; i < 9; i++) {
            int ox = (1 + 20 * i) * S, oy = S;
            for (int y = 0; y < cell; y++) {
                for (int x = 0; x < cell; x++) {
                    int c = tile[(y * 16 / cell) * 16 + (x * 16 / cell)];
                    boolean inner = x >= 2 * S && x < 18 * S && y >= 2 * S && y < 18 * S;
                    if (inner) {
                        int lum = (((avg >> 16) & 255) + ((avg >> 8) & 255) + (avg & 255)) / 3;
                        float dim = lum > 170 ? 0.62f : 0.72f;            // 明るい素材ほど強く暗くする(ただし柄が見える程度)
                        int flat = mix(avg, 0xFF000000, 1f - dim);
                        c = mix(mix(c, 0xFF000000, 1f - dim), flat, 0.3f); // 暗くした柄と、平坦な暗い平均色を混ぜる
                    }
                    if (y < S || x < S) c = mix(c, 0xFFFFFFFF, 0.24f);
                    else if (y >= cell - S || x >= cell - S) c = mix(c, 0xFF000000, 0.38f);
                    im.setRGB(ox + x, oy + y, c);
                }
            }
        }
        return im;
    }

    /** 白(アクセント色)の2pxの枠 + 外側に黒い縁。 */
    static BufferedImage selection(Theme t) {
        int W = SEL_W * S, H = SEL_H * S;
        BufferedImage im = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
        int outline = 0xD2000000, acc = withAlpha(t.accent(), 255);
        for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) {
            int d = Math.min(Math.min(x, y), Math.min(W - 1 - x, H - 1 - y)) / S;
            boolean corner = (Math.min(x, W - 1 - x) / S == 0) && (Math.min(y, H - 1 - y) / S == 0);
            if (corner) continue;
            if (d == 0) im.setRGB(x, y, outline);
            else if (d == 1 || d == 2) im.setRGB(x, y, acc);
        }
        return im;
    }

    static BufferedImage xpBg(Theme t) {
        int W = XP_W * S, H = XP_H * S;
        BufferedImage im = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
        int edge = withAlpha(mix(t.dark(), 0xFF000000, 0.5f), 255), body = withAlpha(mix(t.dark(), 0xFFFFFFFF, 0.08f), 240);
        for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) {
            boolean e = x < S || y < S || x >= W - S || y >= H - S;
            im.setRGB(x, y, e ? edge : body);
        }
        return im;
    }

    static BufferedImage xpFill(Theme t) {
        int W = XP_W * S, H = XP_H * S;
        BufferedImage im = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) {
            int c = mix(t.primary(), t.secondary(), x / (float) W);
            if (y < S) c = mix(c, 0xFFFFFFFF, 0.45f);
            else if (y >= H - S) c = mix(c, 0xFF000000, 0.3f);
            if ((x / S) % 6 == 5) c = mix(c, 0xFF000000, 0.18f); // 経験値オーブの粒っぽい刻み
            im.setRGB(x, y, c);
        }
        return im;
    }
}
