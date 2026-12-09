package com.tekika.animatedhud.core;

import java.awt.*;
import java.awt.geom.Area;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * テーマ(配色) x スタイル(形) + アイコン指定 からスプライトを生成する(Java2D)。MC非依存。
 * スプライトは等倍の S 倍解像度。キー: hotbar selection xp_bg xp_fill
 *   health_/food_/armor_ {empty,half,full}  air_{empty,full}
 */
public final class PresetBaker {
    public static final int S = 4;
    public static final int HOTBAR_W = 182, HOTBAR_H = 22, SEL_W = 24, SEL_H = 24, XP_W = 182, XP_H = 5, ICON = 9;

    private PresetBaker() {}

    public static Map<String, BufferedImage> bake(Theme t, Style s, IconSel health, IconSel food, IconSel armor, IconSel air) {
        return bake(t, s, health, food, armor, air, null);
    }

    /**
     * 各アイコンのnullはテーマ既定(体力/空腹)、防具=盾、空気=泡(マイクラモチーフでは胸当てと気泡)。
     * hudBg がnullでなければ(カスタムテーマ用)、その画像をホットバーの背景にする。
     */
    public static Map<String, BufferedImage> bake(Theme t, Style s, IconSel health, IconSel food, IconSel armor, IconSel air, HudBg hudBg) {
        Map<String, BufferedImage> m = new LinkedHashMap<>();
        boolean mc = t.isMotif();
        m.put("hotbar", mc ? MotifBaker.hotbar(t) : hudBg != null && hudBg.image() != null ? imageHotbar(t, s, hudBg, 0) : hotbar(t, s));
        m.put("selection", mc ? MotifBaker.selection(t) : selection(t, s));
        m.put("xp_bg", mc ? MotifBaker.xpBg(t) : xpBg(t, s));
        m.put("xp_fill", mc ? MotifBaker.xpFill(t) : xpFill(t, s));
        int healthFill = t.primary();
        int foodFill = mix(t.secondary(), t.accent(), 0.25f);
        int armorFill = mix(t.accent(), t.secondary(), 0.35f);
        int airFill = mix(0xFF9FE4FF, t.accent(), 0.3f);
        // マイクラモチーフの既定アイコンは、そのテーマのテクスチャを敷いたハート / 骨付き肉 / 胸当て
        IconSel h = health != null ? health
            : mc ? IconSel.of(new IconShape("motif_heart", t.name(), null, 0, Motifs.heartIcon(t.motif())))
            : IconSel.of(Icons.orDefault(t.healthIcon(), Icons.SHAPES.get(0)));
        IconSel f = food != null ? food
            : mc ? IconSel.of(new IconShape("motif_food", t.name(), null, 0, Motifs.foodIcon(t.motif())))
            : IconSel.of(Icons.orDefault(t.foodIcon(), Icons.SHAPES.get(1)));
        IconShape defAir = mc ? Icons.orDefault("mc_bubble", null) : null;
        IconSel a = armor != null ? armor
            : mc ? IconSel.of(new IconShape("motif_armor", t.name(), null, 0, Motifs.armorIcon(t.motif())))
            : IconSel.of(new IconShape("shield", "Shield", Icons.SHIELD));
        IconSel b = air != null ? air : IconSel.of(defAir != null ? defAir : new IconShape("bubble", "Bubble", Icons.BUBBLE));
        triplet(m, "health", h, healthFill, t.dark());
        // 体力ハートの派生: 状態異常(中毒・衰弱・凍結)、吸収、被ダメージの点滅。ふだんのハートを着色して作る
        BufferedImage hf = m.get("health_full"), hh = m.get("health_half"), he = m.get("health_empty");
        Object[][] variants = {{"poison", 0xFF7ED348, 0.85f}, {"wither", 0xFF3A3A3A, 0.90f}, {"frozen", 0xFF8FD3FF, 0.85f}, {"abs", 0xFFFFC93A, 0.88f}, {"mount", 0xFFE8892B, 0.85f}};
        for (Object[] v : variants) {
            m.put("health_" + v[0] + "_full", tint(hf, (Integer) v[1], (Float) v[2]));
            m.put("health_" + v[0] + "_half", tint(hh, (Integer) v[1], (Float) v[2]));
        }
        m.put("health_flash_full", tint(hf, 0xFFFFFFFF, 0.85f));
        m.put("health_flash_half", tint(hh, 0xFFFFFFFF, 0.85f));
        m.put("health_flash_empty", tint(he, 0xFFFFFFFF, 0.85f));
        triplet(m, "food", f, foodFill, t.dark());
        triplet(m, "armor", a, armorFill, t.dark());
        m.put("air_full", icon(b, airFill, 2, t.dark()));
        m.put("air_empty", icon(b, airFill, 0, t.dark()));
        // 画像がGIFなら、ホットバーのコマを hotbar_1, hotbar_2, … として足す(0コマ目は "hotbar")
        if (!mc && hudBg != null && hudBg.image() != null) {
            for (int k = 1; k < hudBg.image().frames.size(); k++) m.put("hotbar_" + k, imageHotbar(t, s, hudBg, k));
        }
        return m;
    }

    /** カスタムテーマの画像ホットバー: 画像をカバー表示 + 暗幕 + スロットの窪み。縁・スロット形状はテーマ色。 */
    static BufferedImage imageHotbar(Theme t, Style st, HudBg bgSpec, int frame) {
        BufferedImage bg = bgSpec.image().frames.get(frame);
        int W = HOTBAR_W * S, H = HOTBAR_H * S;
        BufferedImage im = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = aa(im);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        double rad = Math.max(1.5, Math.min(6, st.selRadius())) * S;
        java.awt.Shape panel = rr(0.5 * S, 0.5 * S, W - S, H - S, rad);
        g.setClip(panel);
        g.setColor(col(t.dark()));
        g.fillRect(0, 0, W, H); // 画像が枠より小さい/ずらしたときの下地
        double k = Math.max((double) W / bg.getWidth(), (double) H / bg.getHeight()) * Math.max(10, bgSpec.scalePercent()) / 100.0;
        int dw = (int) Math.ceil(bg.getWidth() * k), dh = (int) Math.ceil(bg.getHeight() * k);
        g.drawImage(bg, (W - dw) / 2 + bgSpec.x() * S, (H - dh) / 2 + bgSpec.y() * S, dw, dh, null);
        g.setColor(col(withAlpha(t.dark(), 105)));
        g.fillRect(0, 0, W, H);
        g.setClip(null);
        for (int i = 0; i < 9; i++) {
            java.awt.Shape slot = rr((2 + 20 * i) * S, 2 * S, 18 * S, 18 * S, 3 * S);
            g.setColor(col(withAlpha(t.dark(), 120)));
            g.fill(slot);
            g.setStroke(new BasicStroke(0.8f * S));
            g.setColor(col(withAlpha(t.primary(), 150)));
            g.draw(slot);
        }
        g.setStroke(new BasicStroke(1.1f * S));
        g.setColor(col(withAlpha(t.primary(), 235)));
        g.draw(rr(0.8 * S, 0.8 * S, W - 1.6 * S, H - 1.6 * S, rad));
        g.dispose();
        return im;
    }

    // ---------- helpers ----------
    static int withAlpha(int c, int alpha) { return (alpha << 24) | (c & 0xFFFFFF); }
    static int mix(int c1, int c2, float t) {
        int r = (int) (((c1 >> 16) & 255) * (1 - t) + ((c2 >> 16) & 255) * t);
        int g = (int) (((c1 >> 8) & 255) * (1 - t) + ((c2 >> 8) & 255) * t);
        int b = (int) ((c1 & 255) * (1 - t) + (c2 & 255) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }
    static Color col(int argb) { return new Color(argb, true); }

    static Graphics2D aa(BufferedImage im) {
        Graphics2D g = im.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g;
    }
    static RoundRectangle2D rr(double x, double y, double w, double h, double r) {
        return new RoundRectangle2D.Double(x, y, w, h, r * 2, r * 2);
    }
    static Path2D chamfer(double x, double y, double w, double h, double c) {
        Path2D.Double p = new Path2D.Double();
        p.moveTo(x + c, y); p.lineTo(x + w - c, y); p.lineTo(x + w, y + c); p.lineTo(x + w, y + h - c);
        p.lineTo(x + w - c, y + h); p.lineTo(x + c, y + h); p.lineTo(x, y + h - c); p.lineTo(x, y + c);
        p.closePath();
        return p;
    }

    // ---------- hotbar ----------
    static BufferedImage hotbar(Theme t, Style st) {
        int W = HOTBAR_W * S, H = HOTBAR_H * S;
        BufferedImage im = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = aa(im);
        int dark = t.dark(), pri = t.primary(), sec = t.secondary(), acc = t.accent();
        switch (st.hotbarKind()) {
            case 0 -> { // Glass
                g.setPaint(new GradientPaint(0, 0, col(withAlpha(mix(dark, pri, 0.18f), 225)), 0, H, col(withAlpha(dark, 235))));
                g.fill(rr(0.5 * S, 0.5 * S, W - S, H - S, 5 * S));
                g.setStroke(new BasicStroke(1.2f * S));
                g.setColor(col(withAlpha(pri, 210)));
                g.draw(rr(0.8 * S, 0.8 * S, W - 1.6 * S, H - 1.6 * S, 4.6 * S));
                g.setStroke(new BasicStroke(0.7f * S));
                g.setColor(col(withAlpha(0xFFFFFF, 55)));
                g.drawLine(5 * S, (int) (1.7 * S), W - 5 * S, (int) (1.7 * S));
                for (int i = 0; i < 9; i++) {
                    g.setColor(col(withAlpha(0x000000, 80)));
                    g.fill(rr((2 + 20 * i) * S, 2 * S, 18 * S, 18 * S, 3 * S));
                    g.setStroke(new BasicStroke(0.6f * S));
                    g.setColor(col(withAlpha(pri, 70)));
                    g.draw(rr((2 + 20 * i) * S + 0.3 * S, 2 * S + 0.3 * S, 18 * S - 0.6 * S, 18 * S - 0.6 * S, 3 * S));
                }
            }
            case 1 -> { // Pixel
                g.setColor(col(withAlpha(mix(pri, dark, 0.35f), 255)));
                g.fillRect(0, 0, W, H);
                g.setColor(col(withAlpha(pri, 255)));
                g.fillRect(0, 0, W, S); g.fillRect(0, H - S, W, S); g.fillRect(0, 0, S, H); g.fillRect(W - S, 0, S, H);
                g.setColor(col(withAlpha(dark, 240)));
                g.fillRect(2 * S, 2 * S, W - 4 * S, H - 4 * S);
                for (int i = 0; i < 9; i++) {
                    int x = (2 + 20 * i) * S, y = 2 * S, w = 18 * S;
                    g.setColor(col(withAlpha(mix(dark, 0xFF000000, 0.35f), 255)));
                    g.fillRect(x, y, w, w);
                    g.setColor(col(withAlpha(0x000000, 150)));
                    g.fillRect(x, y, w, S); g.fillRect(x, y, S, w);
                    g.setColor(col(withAlpha(pri, 110)));
                    g.fillRect(x, y + w - S, w, S); g.fillRect(x + w - S, y, S, w);
                }
            }
            case 2 -> { // Frame
                g.setColor(col(withAlpha(dark, 228)));
                g.fill(rr(0, 0, W, H, 2 * S));
                g.setStroke(new BasicStroke(S));
                g.setColor(col(withAlpha(mix(acc, pri, 0.45f), 170)));
                g.draw(rr(0.5 * S, 0.5 * S, W - S, H - S, 2 * S));
                g.setStroke(new BasicStroke(0.8f * S));
                g.setColor(col(withAlpha(pri, 230)));
                g.draw(rr(2.2 * S, 2.2 * S, W - 4.4 * S, H - 4.4 * S, 1.2 * S));
                g.setColor(col(withAlpha(mix(acc, pri, 0.3f), 230)));
                int d = 2 * S;
                g.fillRect(0, 0, d, d); g.fillRect(W - d, 0, d, d); g.fillRect(0, H - d, d, d); g.fillRect(W - d, H - d, d, d);
                for (int i = 0; i < 9; i++) {
                    g.setColor(col(withAlpha(acc, 28)));
                    g.fillRect((3 + 20 * i) * S, 3 * S, 16 * S, 16 * S);
                    g.setStroke(new BasicStroke(0.5f * S));
                    g.setColor(col(withAlpha(pri, 120)));
                    g.drawRect((3 + 20 * i) * S, 3 * S, 16 * S, 16 * S);
                }
            }
            case 3 -> { // Ribbon
                g.setColor(col(withAlpha(dark, 222)));
                g.fill(rr(0.5 * S, 0.5 * S, W - S, H - S, 9 * S));
                g.setStroke(new BasicStroke(1.5f * S));
                g.setPaint(new GradientPaint(0, 0, col(pri), W, 0, col(sec)));
                g.draw(rr(1 * S, 1 * S, W - 2 * S, H - 2 * S, 8.6 * S));
                for (int i = 0; i < 9; i++) {
                    g.setPaint(new GradientPaint((2 + 20 * i) * S, 0, col(withAlpha(pri, 50)), (20 + 20 * i) * S, 0, col(withAlpha(sec, 50))));
                    g.fill(rr((2 + 20 * i) * S, 2 * S, 18 * S, 18 * S, 7 * S));
                    g.setStroke(new BasicStroke(0.6f * S));
                    g.setColor(col(withAlpha(acc, 90)));
                    g.draw(rr((2 + 20 * i) * S + 0.3 * S, 2 * S + 0.3 * S, 18 * S - 0.6 * S, 18 * S - 0.6 * S, 7 * S));
                }
            }
            case 4 -> { // Minimal
                g.setColor(col(withAlpha(dark, 140)));
                g.fill(rr(0, 0, W, H, 2 * S));
                g.setColor(col(withAlpha(pri, 215)));
                g.fillRect(3 * S, H - S, W - 6 * S, S);
                g.fillRect(3 * S, 0, W - 6 * S, S / 2);
                for (int i = 1; i < 9; i++) {
                    g.setColor(col(withAlpha(pri, 70)));
                    g.fillRect((1 + 20 * i) * S + S / 2, 5 * S, S / 2, 12 * S);
                }
            }
            case 5 -> { // Neon
                g.setColor(col(withAlpha(dark, 238)));
                g.fill(rr(S, S, W - 2 * S, H - 2 * S, 3 * S));
                for (int k = 4; k >= 1; k--) {
                    g.setStroke(new BasicStroke((0.9f + k * 0.9f) * S));
                    g.setColor(col(withAlpha(pri, 16 + (5 - k) * 6)));
                    g.draw(rr(1.5 * S, 1.5 * S, W - 3 * S, H - 3 * S, 3 * S));
                }
                g.setStroke(new BasicStroke(0.8f * S));
                g.setColor(col(withAlpha(mix(acc, pri, 0.25f), 255)));
                g.draw(rr(1.5 * S, 1.5 * S, W - 3 * S, H - 3 * S, 3 * S));
                for (int i = 0; i < 9; i++) {
                    g.setStroke(new BasicStroke(0.5f * S));
                    g.setColor(col(withAlpha(pri, 150)));
                    g.draw(rr((2.5 + 20 * i) * S, 2.5 * S, 17 * S, 17 * S, 2 * S));
                }
            }
            case 6 -> { // Bevel
                g.setPaint(new GradientPaint(0, 0, col(withAlpha(mix(dark, 0xFFFFFFFF, 0.22f), 250)), 0, H, col(withAlpha(mix(dark, 0xFF000000, 0.25f), 250))));
                g.fillRect(0, 0, W, H);
                g.setColor(col(withAlpha(0xFFFFFF, 90)));
                g.fillRect(0, 0, W, S); g.fillRect(0, 0, S, H);
                g.setColor(col(withAlpha(0x000000, 150)));
                g.fillRect(0, H - S, W, S); g.fillRect(W - S, 0, S, H);
                g.setStroke(new BasicStroke(0.6f * S));
                g.setColor(col(withAlpha(pri, 160)));
                g.drawRect(2 * S, 2 * S, W - 4 * S, H - 4 * S);
                for (int i = 0; i < 9; i++) {
                    int x = (2 + 20 * i) * S + S, y = 3 * S, w = 16 * S + 2 * S - 2 * S;
                    g.setColor(col(withAlpha(0x000000, 95)));
                    g.fillRect(x, y, 16 * S, 16 * S);
                    g.setColor(col(withAlpha(0x000000, 130)));
                    g.fillRect(x, y, 16 * S, S / 2); g.fillRect(x, y, S / 2, 16 * S);
                    g.setColor(col(withAlpha(0xFFFFFF, 45)));
                    g.fillRect(x, y + 16 * S - S / 2, 16 * S, S / 2); g.fillRect(x + 16 * S - S / 2, y, S / 2, 16 * S);
                }
            }
            case 7 -> { // Chunky
                g.setColor(col(withAlpha(mix(dark, 0xFF000000, 0.5f), 245)));
                g.fill(rr(0, 0, W, H, 6 * S));
                g.setColor(col(withAlpha(mix(dark, pri, 0.28f), 255)));
                g.fill(rr(S, S, W - 2 * S, H - 2 * S, 5 * S));
                g.setPaint(new GradientPaint(0, S, col(withAlpha(0xFFFFFF, 50)), 0, H / 2f, col(withAlpha(0xFFFFFF, 0))));
                g.fill(rr(S, S, W - 2 * S, H / 2 - S, 5 * S));
                for (int i = 0; i < 9; i++) {
                    g.setColor(col(withAlpha(mix(dark, 0xFF000000, 0.35f), 255)));
                    g.fill(rr((2 + 20 * i) * S, 2 * S, 18 * S, 18 * S, 5 * S));
                    g.setStroke(new BasicStroke(1f * S));
                    g.setColor(col(withAlpha(mix(pri, dark, 0.3f), 255)));
                    g.draw(rr((2 + 20 * i) * S + 0.5 * S, 2 * S + 0.5 * S, 17 * S, 17 * S, 4.5 * S));
                }
            }
            case 8 -> { // Crystal
                g.setPaint(new GradientPaint(0, 0, col(withAlpha(mix(dark, pri, 0.3f), 235)), W, H, col(withAlpha(mix(dark, sec, 0.2f), 235))));
                g.fill(chamfer(0.5 * S, 0.5 * S, W - S, H - S, 4 * S));
                g.setStroke(new BasicStroke(1f * S));
                g.setColor(col(withAlpha(acc, 200)));
                g.draw(chamfer(0.8 * S, 0.8 * S, W - 1.6 * S, H - 1.6 * S, 3.8 * S));
                for (int i = 0; i < 9; i++) {
                    g.setColor(col(withAlpha(0x000000, 70)));
                    g.fill(chamfer((2 + 20 * i) * S, 2 * S, 18 * S, 18 * S, 2.5 * S));
                    g.setStroke(new BasicStroke(0.6f * S));
                    g.setColor(col(withAlpha(pri, 120)));
                    g.draw(chamfer((2 + 20 * i) * S + 0.3 * S, 2 * S + 0.3 * S, 18 * S - 0.6 * S, 18 * S - 0.6 * S, 2.3 * S));
                }
            }
            case 10 -> { // Outline
                g.setColor(col(withAlpha(dark, 70)));
                g.fill(rr(0.5 * S, 0.5 * S, W - S, H - S, 3 * S));
                g.setStroke(new BasicStroke(1.4f * S));
                g.setColor(col(withAlpha(pri, 235)));
                g.draw(rr(0.8 * S, 0.8 * S, W - 1.6 * S, H - 1.6 * S, 3 * S));
                for (int i = 0; i < 9; i++) {
                    g.setStroke(new BasicStroke(0.6f * S));
                    g.setColor(col(withAlpha(acc, 110)));
                    g.draw(rr((2 + 20 * i) * S + 0.3 * S, 2 * S + 0.3 * S, 18 * S - 0.6 * S, 18 * S - 0.6 * S, 2 * S));
                }
            }
            case 11 -> { // Gradient
                g.setPaint(new GradientPaint(0, 0, col(withAlpha(mix(dark, pri, 0.45f), 235)), W, 0, col(withAlpha(mix(dark, sec, 0.45f), 235))));
                g.fill(rr(0.5 * S, 0.5 * S, W - S, H - S, 6 * S));
                g.setPaint(new GradientPaint(0, 0, col(withAlpha(0xFFFFFF, 60)), 0, H / 2f, col(withAlpha(0xFFFFFF, 0))));
                g.fill(rr(S, S, W - 2 * S, H / 2 - S, 5 * S));
                g.setStroke(new BasicStroke(0.9f * S));
                g.setPaint(new GradientPaint(0, 0, col(withAlpha(pri, 230)), W, 0, col(withAlpha(sec, 230))));
                g.draw(rr(0.8 * S, 0.8 * S, W - 1.6 * S, H - 1.6 * S, 5.6 * S));
                for (int i = 0; i < 9; i++) {
                    g.setColor(col(withAlpha(dark, 120)));
                    g.fill(rr((2 + 20 * i) * S, 2 * S, 18 * S, 18 * S, 4 * S));
                }
            }
            case 12 -> { // Retro (二重の縁 + 角欠けスロット)
                g.setColor(col(withAlpha(dark, 245)));
                g.fillRect(0, 0, W, H);
                g.setColor(col(withAlpha(acc, 255)));
                g.fillRect(0, 0, W, S); g.fillRect(0, H - S, W, S); g.fillRect(0, 0, S, H); g.fillRect(W - S, 0, S, H);
                g.setColor(col(withAlpha(pri, 255)));
                g.fillRect(2 * S, 2 * S, W - 4 * S, S / 2); g.fillRect(2 * S, H - 2 * S - S / 2, W - 4 * S, S / 2);
                g.fillRect(2 * S, 2 * S, S / 2, H - 4 * S); g.fillRect(W - 2 * S - S / 2, 2 * S, S / 2, H - 4 * S);
                for (int i = 0; i < 9; i++) {
                    int x = (3 + 20 * i) * S, y = 3 * S, w = 16 * S, n = S;
                    g.setColor(col(withAlpha(mix(dark, 0xFF000000, 0.5f), 255)));
                    g.fillRect(x + n, y, w - 2 * n, w); g.fillRect(x, y + n, w, w - 2 * n);
                    g.setColor(col(withAlpha(pri, 90)));
                    g.fillRect(x + n, y + w - S / 2, w - 2 * n, S / 2);
                }
            }
            case 13 -> { // しゃぼん玉: 水中のカプセルに、虹色の膜・窓の映り込み・屈折光を持つ泡が並ぶ
                g.setPaint(new GradientPaint(0, 0, col(withAlpha(mix(dark, pri, 0.30f), 175)), 0, H, col(withAlpha(dark, 215))));
                g.fill(rr(0.5 * S, 0.5 * S, W - S, H - S, 11 * S));
                g.setStroke(new BasicStroke(1.0f * S));
                g.setPaint(new GradientPaint(0, 0, col(withAlpha(mix(pri, acc, 0.5f), 235)), 0, H, col(withAlpha(pri, 140))));
                g.draw(rr(0.9 * S, 0.9 * S, W - 1.8 * S, H - 1.8 * S, 10.6 * S));
                // 背景に浮かぶ小さな泡(スロットの間と端)
                double[][] deco = {{6, 17, 1.3}, {21, 4, 1.1}, {41, 18, 1.2}, {61, 3.6, 1.0}, {81, 18.4, 1.3}, {101, 4, 1.1}, {121, 18, 1.2},
                                   {141, 3.6, 1.0}, {161, 18.2, 1.3}, {176, 5, 1.1}};
                for (double[] d : deco) {
                    double r = d[2] * S, dx = d[0] * S - r, dy = d[1] * S - r;
                    g.setColor(col(withAlpha(0xFFFFFF, 26)));
                    g.fill(new java.awt.geom.Ellipse2D.Double(dx, dy, r * 2, r * 2));
                    g.setStroke(new BasicStroke(0.45f * S));
                    g.setColor(col(withAlpha(0xFFFFFF, 105)));
                    g.draw(new java.awt.geom.Ellipse2D.Double(dx, dy, r * 2, r * 2));
                    g.setColor(col(withAlpha(0xFFFFFF, 190)));
                    g.fill(new java.awt.geom.Ellipse2D.Double(dx + r * 0.45, dy + r * 0.35, r * 0.5, r * 0.4));
                }
                int[] film = {0xFF8AD8, 0x8AE8FF, 0xFFF08A, 0xA8FF9A}; // ピンク→水色→黄→緑(薄膜干渉の色)
                for (int i = 0; i < 9; i++) {
                    double d = 18 * S, x = (2 + 20 * i) * S, y = 2 * S, cx = x + d / 2, cy = y + d / 2;
                    // 泡の本体: 中心はほぼ透明で、縁に向かって白く厚みが出る
                    g.setPaint(new RadialGradientPaint((float) cx, (float) cy, (float) (d / 2),
                        new float[]{0f, 0.60f, 0.84f, 1f},
                        new Color[]{col(withAlpha(dark, 80)), col(withAlpha(dark, 105)),
                                    col(withAlpha(mix(pri, 0xFFFFFFFF, 0.45f), 120)), col(withAlpha(mix(pri, 0xFFFFFFFF, 0.6f), 215))}));
                    g.fill(new java.awt.geom.Ellipse2D.Double(x, y, d, d));
                    // 虹色の膜: 15度ずつの弧を、色を滑らかに変えながら一周させる
                    g.setStroke(new BasicStroke(1.7f * S, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
                    for (int k = 0; k < 24; k++) {
                        double pos = k / 24.0 * film.length;
                        int i0 = (int) pos % film.length;
                        int c = mix(film[i0], film[(i0 + 1) % film.length], (float) (pos - Math.floor(pos)));
                        c = mix(c, pri, 0.28f);
                        g.setColor(col(withAlpha(c, 165)));
                        g.draw(new java.awt.geom.Arc2D.Double(x + 1.5 * S, y + 1.5 * S, d - 3.0 * S, d - 3.0 * S, k * 15 - 1, 17, java.awt.geom.Arc2D.OPEN));
                    }
                    // 外周の細い輪郭
                    g.setStroke(new BasicStroke(0.6f * S));
                    g.setColor(col(withAlpha(0xFFFFFF, 200)));
                    g.draw(new java.awt.geom.Ellipse2D.Double(x + 0.3 * S, y + 0.3 * S, d - 0.6 * S, d - 0.6 * S));
                    // 窓の映り込み: 左上の太い三日月(円から少しずらした円を引いて作る)
                    java.awt.geom.Area moon = new java.awt.geom.Area(new java.awt.geom.Ellipse2D.Double(x + 2.0 * S, y + 2.0 * S, d - 4.0 * S, d - 4.0 * S));
                    moon.subtract(new java.awt.geom.Area(new java.awt.geom.Ellipse2D.Double(x + 3.7 * S, y + 3.9 * S, d - 5.2 * S, d - 5.4 * S)));
                    moon.intersect(new java.awt.geom.Area(new java.awt.geom.Rectangle2D.Double(x, y, d * 0.62, d * 0.62)));
                    g.setColor(col(withAlpha(0xFFFFFF, 235)));
                    g.fill(moon);
                    // 左側の小さな光点
                    g.setColor(col(withAlpha(0xFFFFFF, 225)));
                    g.fill(new java.awt.geom.Ellipse2D.Double(x + 1.6 * S, y + 11.0 * S, 1.2 * S, 1.2 * S));
                    // 右下の屈折光(明るい水色〜テーマ色)
                    g.setStroke(new BasicStroke(1.5f * S, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.setColor(col(withAlpha(mix(0xFFBFF0FF, acc, 0.25f), 150)));
                    g.draw(new java.awt.geom.Arc2D.Double(x + 3.0 * S, y + 3.0 * S, d - 6.0 * S, d - 6.0 * S, -68, 46, java.awt.geom.Arc2D.OPEN));
                }
            }
            default -> { // Stitch
                g.setColor(col(withAlpha(dark, 228)));
                g.fill(rr(0, 0, W, H, 3 * S));
                Stroke dash = new BasicStroke(0.7f * S, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{3f * S, 2f * S}, 0f);
                g.setStroke(dash);
                g.setColor(col(withAlpha(acc, 220)));
                g.draw(rr(1.3 * S, 1.3 * S, W - 2.6 * S, H - 2.6 * S, 2.5 * S));
                g.setColor(col(withAlpha(pri, 150)));
                for (int i = 0; i < 9; i++) g.draw(rr((3 + 20 * i) * S, 3 * S, 16 * S, 16 * S, 2 * S));
            }
        }
        g.dispose();
        return im;
    }

    static BufferedImage selection(Theme t, Style st) {
        int W = SEL_W * S, H = SEL_H * S;
        BufferedImage im = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = aa(im);
        double r = st.selRadius();
        int extra = st.glow() * 18;
        for (int k = 3; k >= 1; k--) {
            g.setStroke(new BasicStroke((1.2f + k) * S));
            g.setColor(col(withAlpha(t.primary(), Math.min(255, 22 * (4 - k) + extra))));
            if (st.hotbarKind() == 8) g.draw(chamfer(2.8 * S, 2.8 * S, W - 5.6 * S, H - 5.6 * S, 2 * S));
            else g.draw(rr(2.8 * S, 2.8 * S, W - 5.6 * S, H - 5.6 * S, r * S));
        }
        g.setColor(col(withAlpha(t.primary(), 45)));
        if (st.hotbarKind() == 8) g.fill(chamfer(3 * S, 3 * S, W - 6 * S, H - 6 * S, 2 * S));
        else g.fill(rr(3 * S, 3 * S, W - 6 * S, H - 6 * S, r * S));
        g.setStroke(new BasicStroke(1.5f * S));
        g.setColor(col(withAlpha(t.accent(), 255)));
        if (st.hotbarKind() == 8) g.draw(chamfer(2.6 * S, 2.6 * S, W - 5.2 * S, H - 5.2 * S, 2 * S));
        else g.draw(rr(2.6 * S, 2.6 * S, W - 5.2 * S, H - 5.2 * S, r * S));
        g.dispose();
        return im;
    }

    // ---------- xp ----------
    static java.awt.Shape xpShape(int kind, double x, double y, double w, double h) {
        switch (kind) {
            case Style.XP_RECT: return new Rectangle2D.Double(x, y, w, h);
            case Style.XP_LINE: { double lh = Math.max(1.2 * S, h * 0.4); return new Rectangle2D.Double(x, y + (h - lh) / 2, w, lh); }
            case Style.XP_CHAMFER: return chamfer(x, y, w, h, Math.min(h / 2, 1.6 * S));
            case Style.XP_SEGMENT: {
                Area a = new Area();
                int n = 20; double gap = 0.7 * S, sw = (w - gap * (n - 1)) / n;
                for (int i = 0; i < n; i++) a.add(new Area(new Rectangle2D.Double(x + i * (sw + gap), y, sw, h)));
                return a;
            }
            default: return rr(x, y, w, h, h / 2.0);
        }
    }

    static BufferedImage xpBg(Theme t, Style st) {
        int W = XP_W * S, H = XP_H * S;
        BufferedImage im = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = aa(im);
        java.awt.Shape sh = xpShape(st.xpKind(), 0, 0, W, H);
        g.setColor(col(withAlpha(t.dark(), 235)));
        g.fill(sh);
        if (st.xpKind() != Style.XP_SEGMENT) {
            g.setStroke(new BasicStroke(0.7f * S));
            g.setColor(col(withAlpha(t.primary(), 130)));
            g.draw(xpShape(st.xpKind(), 0.35 * S, 0.35 * S, W - 0.7 * S, H - 0.7 * S));
        }
        g.dispose();
        return im;
    }

    static BufferedImage xpFill(Theme t, Style st) {
        int W = XP_W * S, H = XP_H * S;
        BufferedImage im = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = aa(im);
        java.awt.Shape sh = st.xpKind() == Style.XP_SEGMENT ? xpShape(st.xpKind(), 0, 0, W, H)
            : xpShape(st.xpKind(), 0.5 * S, 0.5 * S, W - S, H - S);
        g.setPaint(new GradientPaint(0, 0, col(t.primary()), W, 0, col(t.secondary())));
        g.fill(sh);
        g.setClip(sh);
        g.setColor(col(withAlpha(0xFFFFFF, 90)));
        g.fillRect(0, (int) (0.9 * S), W, (int) (0.8 * S));
        g.dispose();
        return im;
    }

    // ---------- icons ----------
    private static void triplet(Map<String, BufferedImage> m, String key, IconSel sel, int fill, int dark) {
        m.put(key + "_empty", icon(sel, fill, 0, dark));
        m.put(key + "_half", icon(sel, fill, 1, dark));
        m.put(key + "_full", icon(sel, fill, 2, dark));
        m.put(key + "_half_r", icon(sel, fill, 3, dark)); // 右半分が満ちる版(右から満ちるバー用)
    }

    static BufferedImage icon(IconSel sel, int fill, int mode, int dark) {
        if (sel.image() != null) return imageIcon(sel.image(), mode, dark);
        IconShape sh = sel.shape();
        if (sh.px() != null) return pixelIcon(sh.px(), mode, dark);
        return shapeIcon(sh.mask(), sh.fixed() != 0 ? sh.fixed() : fill, mode, dark);
    }

    /** mode 0=empty 1=左半分 2=full 3=右半分。9x9で組み立ててS倍に最近傍拡大(ドット絵のまま)。 */
    static BufferedImage shapeIcon(String[] mask, int fill, int mode, int dark) {
        boolean[][] m = new boolean[ICON][ICON];
        for (int y = 0; y < 7; y++) for (int x = 0; x < 7; x++) m[y + 1][x + 1] = mask[y].charAt(x) == '#';
        BufferedImage px = new BufferedImage(ICON, ICON, BufferedImage.TYPE_INT_ARGB);
        int fullOutline = mix(fill, 0xFF000000, 0.65f);
        int emptyFill = withAlpha(mix(dark, fill, 0.12f), 190);
        int emptyOutline = withAlpha(mix(dark, fill, 0.35f), 130);
        for (int y = 0; y < ICON; y++) {
            for (int x = 0; x < ICON; x++) {
                boolean filled = (mode == 2) || (mode == 1 && x < 5) || (mode == 3 && x >= 4);
                if (m[y][x]) {
                    if (filled) {
                        int c = fill;
                        boolean up = y > 0 && m[y - 1][x], down = y < ICON - 1 && m[y + 1][x];
                        if (!up) c = mix(fill, 0xFFFFFFFF, 0.38f);
                        else if (!down) c = mix(fill, 0xFF000000, 0.22f);
                        px.setRGB(x, y, c);
                    } else px.setRGB(x, y, emptyFill);
                } else {
                    boolean near = false;
                    for (int dy = -1; dy <= 1 && !near; dy++)
                        for (int dx = -1; dx <= 1; dx++) {
                            int yy = y + dy, xx = x + dx;
                            if (yy >= 0 && yy < ICON && xx >= 0 && xx < ICON && m[yy][xx]) { near = true; break; }
                        }
                    if (near) px.setRGB(x, y, filled ? fullOutline : emptyOutline);
                }
            }
        }
        BufferedImage out = new BufferedImage(ICON * S, ICON * S, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < ICON * S; y++) for (int x = 0; x < ICON * S; x++) out.setRGB(x, y, px.getRGB(x / S, y / S));
        return out;
    }

    /** ユーザー画像アイコン: 9x9マス相当に収めて、半分/空は暗く半透明にする。 */
    static BufferedImage imageIcon(BufferedImage src, int mode, int dark) {
        int N = ICON * S;
        BufferedImage full = new BufferedImage(N, N, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = full.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        double k = Math.min((double) N / src.getWidth(), (double) N / src.getHeight());
        int dw = Math.max(1, (int) Math.round(src.getWidth() * k)), dh = Math.max(1, (int) Math.round(src.getHeight() * k));
        g.drawImage(src, (N - dw) / 2, (N - dh) / 2, dw, dh, null);
        g.dispose();
        if (mode == 2) return full;
        BufferedImage out = new BufferedImage(N, N, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < N; y++) for (int x = 0; x < N; x++) {
            int p = full.getRGB(x, y);
            boolean keep = mode == 1 ? x < 5 * S : mode == 3 && x >= 4 * S;
            if (keep) { out.setRGB(x, y, p); continue; }
            int a = (p >>> 24) * 40 / 100;
            int gray = (((p >> 16) & 255) + ((p >> 8) & 255) + (p & 255)) / 3;
            int c = mix(0xFF000000 | (gray << 16) | (gray << 8) | gray, dark, 0.5f);
            out.setRGB(x, y, (a << 24) | (c & 0xFFFFFF));
        }
        return out;
    }

    /** ドット絵アイコン(9x9のARGB)。mode 0=empty 1=左半分 2=full 3=右半分。空の部分は暗い灰色のシルエット。 */
    static BufferedImage pixelIcon(int[] px, int mode, int dark) {
        BufferedImage out = new BufferedImage(ICON * S, ICON * S, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < ICON; y++) {
            for (int x = 0; x < ICON; x++) {
                int p = px[y * ICON + x];
                if ((p >>> 24) == 0) continue;
                boolean filled = (mode == 2) || (mode == 1 && x < 5) || (mode == 3 && x >= 4);
                int c = p;
                if (!filled) {
                    int gray = (((p >> 16) & 255) + ((p >> 8) & 255) + (p & 255)) / 3;
                    c = withAlpha(mix(0xFF000000 | (gray << 16) | (gray << 8) | gray, dark, 0.7f), 175);
                }
                for (int dy = 0; dy < S; dy++) for (int dx = 0; dx < S; dx++) out.setRGB(x * S + dx, y * S + dy, c);
            }
        }
        return out;
    }

    /**
     * 透明でない画素を color に染める(透明度はそのまま)。元の明暗は保つので、暗い縁取りは暗いまま残り、
     * 絵の形がつぶれない。amt=染める強さ(0〜1)。
     */
    static BufferedImage tint(BufferedImage src, int color, float amt) {
        BufferedImage o = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        int cr = (color >> 16) & 255, cg = (color >> 8) & 255, cb = color & 255;
        for (int y = 0; y < src.getHeight(); y++) for (int x = 0; x < src.getWidth(); x++) {
            int p = src.getRGB(x, y), a = p >>> 24;
            if (a == 0) continue;
            int pr = (p >> 16) & 255, pg = (p >> 8) & 255, pb = p & 255;
            float lum = (0.299f * pr + 0.587f * pg + 0.114f * pb) / 255f;
            float f = Math.min(1.15f, lum * 1.6f), hi = Math.max(0f, lum - 0.7f) * 255f * 0.5f;
            int tr = Math.min(255, Math.round(cr * f + hi)), tg = Math.min(255, Math.round(cg * f + hi)), tb = Math.min(255, Math.round(cb * f + hi));
            int r = Math.round(pr * (1 - amt) + tr * amt), g = Math.round(pg * (1 - amt) + tg * amt), b = Math.round(pb * (1 - amt) + tb * amt);
            o.setRGB(x, y, (a << 24) | (r << 16) | (g << 8) | b);
        }
        return o;
    }
}
