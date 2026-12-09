package com.tekika.animatedhud;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** 【バージョン依存ポイント②】描画呼び出しはここに集約。 */
final class Draw {
    private Draw() {}

    /** テクスチャの(0,0)-(rw,rh)領域を、画面の (x,y,w,h) に拡縮して描く。argb=乗算色(透明度)。 */
    static void blit(GuiGraphicsExtractor g, Identifier tex, int x, int y, int w, int h,
                     int rw, int rh, int texW, int texH, int argb) {
        g.blit(RenderPipelines.GUI_TEXTURED, tex, x, y, 0, 0, w, h, rw, rh, texW, texH, argb);
    }

    static int alpha(int percent) {
        return (Math.max(0, Math.min(255, Math.round(percent * 2.55f))) << 24) | 0xFFFFFF;
    }
}
