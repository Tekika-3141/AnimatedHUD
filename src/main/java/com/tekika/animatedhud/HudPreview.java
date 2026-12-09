package com.tekika.animatedhud;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * 設定画面に出すHUDのプレビュー。ゲーム中のHUDと同じスプライト・同じ座標配置で、固定の値
 * (体力7.5/10、防具7.5/10、満腹6.5/10、空気7/10、経験値60%、ホットバー4番目を選択)を描く。
 * 描き方は HudRenderer と揃えてある(HudRenderer を変えたら、ここも合わせる)。
 */
final class HudPreview {
    private HudPreview() {}

    static final int W = 190, H = 58;

    static void draw(GuiGraphicsExtractor g, int x, int y) {
        g.fill(x, y, x + W, y + H, 0x80000000);
        g.fill(x, y, x + W, y + 1, 0x55FFFFFF);
        g.fill(x, y + H - 1, x + W, y + H, 0x55FFFFFF);
        g.fill(x, y, x + 1, y + H, 0x55FFFFFF);
        g.fill(x + W - 1, y, x + W, y + H, 0x55FFFFFF);
        if (!SkinManager.presetReady()) return;

        int left = x + (W - 182) / 2;
        int bottom = y + H - 4;            // ゲーム画面の下端に相当
        int hotbarTop = bottom - 22, xpY = bottom - 29, hpY = bottom - 39, airY = bottom - 49;

        // 体力 7.5/10
        int hp = 15;
        for (int i = 0; i < 10; i++) {
            String k = hp >= (i + 1) * 2 ? "health_full" : hp == i * 2 + 1 ? "health_half" : "health_empty";
            HudRenderer.spr(g, k, left + i * 8, hpY, 9, 9);
        }
        // 防具 7.5/10(体力の1段上)
        int armor = 15;
        for (int i = 0; i < 10; i++) {
            String k = armor >= (i + 1) * 2 ? "armor_full" : armor == i * 2 + 1 ? "armor_half" : "armor_empty";
            HudRenderer.spr(g, k, left + i * 8, airY, 9, 9);
        }
        // 満腹度 6.5/10(右側)
        int food = 13, right = left + 182 - 9;
        boolean fromLeft = HudConfig.get().foodDrainFromLeft;
        for (int i = 0; i < 10; i++) {
            String half = fromLeft ? "food_half_r" : "food_half";
            String k = food >= (i + 1) * 2 ? "food_full" : food == i * 2 + 1 ? half : "food_empty";
            HudRenderer.spr(g, k, fromLeft ? right - i * 8 : right - 9 * 8 + i * 8, hpY, 9, 9);
        }
        // 空気 7/10(右側、満腹度の1段上)
        for (int i = 0; i < 10; i++) HudRenderer.spr(g, i < 7 ? "air_full" : "air_empty", right - i * 8, airY, 9, 9);

        // 経験値バー 60%
        HudRenderer.spr(g, "xp_bg", left, xpY, 182, 5);
        SkinManager.Sprite f = SkinManager.sprite("xp_fill");
        if (f != null) {
            float prog = 0.6f;
            int w = (int) (182 * prog), rw = Math.max(1, (int) (f.w() * prog));
            Draw.blit(g, f.id(), left, xpY, w, 5, rw, f.h(), f.w(), f.h(), Draw.alpha(HudConfig.get().hudAlphaPercent));
        }
        // ホットバー + 選択枠
        HudRenderer.spr(g, SkinManager.hotbarKey(), left, hotbarTop, 182, 22);
        HudRenderer.spr(g, "selection", left - 1 + 3 * 20, hotbarTop - 1, 24, 24);
    }
}
