package com.tekika.animatedhud;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;

import java.util.HashSet;
import java.util.Set;

/**
 * AbstractContainerScreenすべての盤面に、コンテナ種別に割り当てられたプロファイルの画像(静止画・GIF)を敷く。
 * スロット位置は menu.slots から取るので、コンテナごとの専用テクスチャは不要。
 */
public final class ContainerArt {
    private static boolean hookLogged = false;
    private static final Set<String> logged = new HashSet<>();

    private ContainerArt() {}

    public static void draw(AbstractContainerScreen<?> screen, GuiGraphicsExtractor g, int left, int top, int w, int h) {
        if (!hookLogged) { hookLogged = true; AnimatedHudClient.LOGGER.info("container art hook is active"); }
        HudConfig c = HudConfig.get();
        if (!c.containerEnabled) return;
        if (!c.creativeScreenEnabled && screen instanceof CreativeModeInventoryScreen) return;
        SkinManager.ensureInit();

        String key = ContainerKeys.keyOf(screen);
        ContainerKeys.SEEN.add(key);
        ContainerProfile p = c.profileFor(key);
        SkinManager.Art art = SkinManager.art(p.image);
        Identifier frame = SkinManager.frameAt(art, McCompat.millis(), p.gifSpeedPercent / 100.0);
        if (logged.add(key)) {
            AnimatedHudClient.LOGGER.info("container art: screen='{}' image='{}' loaded={} error='{}' panel={}x{}",
                key, p.image, frame != null, art == null ? "" : art.error(), w, h);
        }

        if (frame != null) drawArt(g, frame, art, left, top, w, h, p, screen instanceof InventoryScreen);

        if (p.drawSlotFrames && frame != null) {
            int a = Math.round(p.slotFrameAlphaPercent * 2.55f);
            int fill = ((a / 3) << 24) | 0xFFFFFF, line = (a << 24) | 0xFFFFFF;
            for (Slot s : screen.getMenu().slots) {
                if (!s.isActive()) continue;
                int x = left + s.x - 1, y = top + s.y - 1;
                g.fill(x, y, x + 18, y + 18, fill);
                g.outline(x, y, 18, 18, line);
            }
        }
    }

    private static void drawArt(GuiGraphicsExtractor g, Identifier tex, SkinManager.Art art, int left, int top, int w, int h,
                                ContainerProfile p, boolean inventory) {
        int iw = art.w(), ih = art.h();
        if (iw <= 0 || ih <= 0) return;
        double sx, sy;
        switch (p.fit) {
            case "CONTAIN" -> { sx = sy = Math.min((double) w / iw, (double) h / ih); }
            case "STRETCH" -> { sx = (double) w / iw; sy = (double) h / ih; }
            default -> { sx = sy = Math.max((double) w / iw, (double) h / ih); } // COVER
        }
        double k = p.scalePercent / 100.0;
        int dw = (int) Math.round(iw * sx * k), dh = (int) Math.round(ih * sy * k);
        int dx = left + (w - dw) / 2 + p.offsetX, dy = top + (h - dh) / 2 + p.offsetY;
        int right = left + w, bottom = top + h;

        if (inventory && p.playerAreaAlphaPercent != p.alphaPercent) {
            // プレイヤー表示枠(バニラ: 盤面内 26,8 〜 75,78)だけ別の不透明度にする。5分割して描く。
            int pl = left + 26, pt = top + 8, pr = left + 75, pb = top + 78;
            pass(g, tex, dx, dy, dw, dh, iw, ih, p.alphaPercent, left, top, right, pt);       // 上
            pass(g, tex, dx, dy, dw, dh, iw, ih, p.alphaPercent, left, pb, right, bottom);    // 下
            pass(g, tex, dx, dy, dw, dh, iw, ih, p.alphaPercent, left, pt, pl, pb);           // 左
            pass(g, tex, dx, dy, dw, dh, iw, ih, p.alphaPercent, pr, pt, right, pb);          // 右
            if (p.playerAreaAlphaPercent > 0) pass(g, tex, dx, dy, dw, dh, iw, ih, p.playerAreaAlphaPercent, pl, pt, pr, pb); // 中央
        } else {
            pass(g, tex, dx, dy, dw, dh, iw, ih, p.alphaPercent, left, top, right, bottom);
        }
    }

    private static void pass(GuiGraphicsExtractor g, Identifier tex, int dx, int dy, int dw, int dh, int iw, int ih,
                             int alphaPercent, int x1, int y1, int x2, int y2) {
        if (x2 <= x1 || y2 <= y1 || alphaPercent <= 0) return;
        g.enableScissor(x1, y1, x2, y2);
        Draw.blit(g, tex, dx, dy, dw, dh, iw, ih, iw, ih, Draw.alpha(alphaPercent));
        g.disableScissor();
    }
}
