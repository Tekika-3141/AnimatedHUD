package com.tekika.animatedhud;

import com.tekika.animatedhud.core.*;
import net.minecraft.resources.Identifier;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** HUDスプライトと、コンテナ背景画像(複数プロファイル分をLRUでキャッシュ)のテクスチャを保持する。描画スレッドから呼ぶ。 */
public final class SkinManager {
    public record Sprite(Identifier id, int w, int h) {}

    /** 読み込み済みの背景画像1つ分(GIFならコマごとのテクスチャ)。errorが空でなければ読み込み失敗。 */
    public static final class Art {
        final List<Identifier> frames = new ArrayList<>();
        int[] delays = new int[0];
        int total = 1, w, h;
        String error = "";
        public int w() { return w; }
        public int h() { return h; }
        public String error() { return error; }
    }

    private static final int MAX_ARTS = 3;
    private static final long ART_BUDGET_BYTES = 96L * 1024 * 1024;

    private static Map<String, Sprite> sprites = Map.of();
    /** HUD背景がGIFのときの、ホットバーのコマ数と待ち時間(静止画なら1)。 */
    private static int hotbarFrames = 1;
    private static int[] hotbarDelays = new int[0];
    private static int hotbarTotal = 1;
    private static String[] hotbarKeys = {"hotbar"};
    private static final List<Identifier> hudIds = new ArrayList<>();
    private static final LinkedHashMap<String, Art> arts = new LinkedHashMap<>(8, 0.75f, true);

    private static int generation = 0;
    private static boolean initialized = false;
    private static ImageLibrary library;

    private SkinManager() {}

    public static ImageLibrary library() {
        if (library == null) library = new ImageLibrary(HudConfig.imagesDir());
        return library;
    }

    public static void ensureInit() {
        if (!initialized) { initialized = true; rebuildHud(); }
    }

    /** 設定ファイル再読込/インポート/画像再読込のとき。 */
    public static void rebuildAll() { clearArts(); rebuildHud(); }

    // ---------- HUD ----------
    public static void rebuildHud() {
        initialized = true;
        Motifs.setProvider(GameTextures::load); // マイクラ系テーマ: ゲーム本体のテクスチャを読み直す(リソースパック変更にも追従)
        for (Identifier id : hudIds) McTextures.release(id);
        hudIds.clear();
        sprites = Map.of();
        HudConfig c = HudConfig.get();
        Theme t = Themes.byId(c.theme);
        Style s = Styles.byId(c.style);
        if (t == null) t = Themes.ALL.get(0);
        if (s == null) s = Styles.ALL.get(0);
        generation++;
        Map<String, Sprite> m = new HashMap<>();
        hotbarFrames = 1; hotbarDelays = new int[0]; hotbarTotal = 1; hotbarKeys = new String[]{"hotbar"};
        try {
            HudBg bg = customBackground(c);
            Map<String, BufferedImage> baked = PresetBaker.bake(t, s,
                IconOptions.resolve(c.healthIcon), IconOptions.resolve(c.foodIcon),
                IconOptions.resolve(c.armorIcon), IconOptions.resolve(c.airIcon), bg);
            if (bg != null && !t.isMotif() && bg.image().isAnimated()) {
                hotbarFrames = bg.image().frames.size();
                hotbarDelays = bg.image().delaysMs;
                hotbarTotal = bg.image().totalMs;
                hotbarKeys = new String[hotbarFrames];
                for (int i = 0; i < hotbarFrames; i++) hotbarKeys[i] = i == 0 ? "hotbar" : "hotbar_" + i;
            }
            for (Map.Entry<String, BufferedImage> e : baked.entrySet()) {
                Identifier id = McTextures.register("hud/g" + generation + "/" + e.getKey(), e.getValue());
                hudIds.add(id);
                m.put(e.getKey(), new Sprite(id, e.getValue().getWidth(), e.getValue().getHeight()));
            }
            sprites = m;
        } catch (Exception ex) {
            AnimatedHudClient.LOGGER.error("HUD bake/upload failed", ex);
        }
    }

    /** 「カスタム」テーマで画像が選ばれているときの背景画像(1コマ目)。読み込めなければnull(通常のホットバーにフォールバック)。 */
    private static HudBg customBackground(HudConfig c) {
        if (!CustomTheme.ID.equals(Themes.canonical(c.theme)) || c.customBg == null || c.customBg.isEmpty()) return null;
        try {
            AnimatedImage img = ImageScaler.limitFrames(library().load(c.customBg), 40); // GIFは最大40コマまで(テクスチャの量を抑える)
            return new HudBg(img, c.customBgX, c.customBgY, c.customBgScale);
        } catch (Exception e) {
            AnimatedHudClient.LOGGER.warn("HUD background image '{}' could not be loaded", c.customBg, e);
            return null;
        }
    }

    public static Sprite sprite(String key) { return sprites.get(key); }

    /** いま描くホットバーのスプライト名。HUD背景がGIFなら時間でコマが変わる。 */
    public static String hotbarKey() {
        if (hotbarFrames <= 1) return "hotbar";
        int i = AnimatedImage.indexAt(hotbarDelays, hotbarTotal, System.currentTimeMillis(), 1.0);
        return hotbarKeys[Math.min(i, hotbarKeys.length - 1)];
    }
    public static boolean presetReady() { return !sprites.isEmpty(); }

    // ---------- コンテナ背景 ----------
    /** 画像名からテクスチャを得る(未読込なら読み込む)。空名はnull。失敗してもArt(error付き)を返し、毎フレームの再試行はしない。 */
    public static Art art(String name) {
        if (name == null || name.isEmpty()) return null;
        Art a = arts.get(name);
        if (a == null) {
            a = load(name);
            arts.put(name, a);
            while (arts.size() > MAX_ARTS) {
                Iterator<Map.Entry<String, Art>> it = arts.entrySet().iterator();
                Map.Entry<String, Art> eldest = it.next();
                release(eldest.getValue());
                it.remove();
            }
        }
        return a;
    }

    private static Art load(String name) {
        Art a = new Art();
        generation++;
        try {
            AnimatedImage img = ImageScaler.fitToBudget(library().load(name), ART_BUDGET_BYTES, 1024);
            for (int i = 0; i < img.frames.size(); i++) {
                a.frames.add(McTextures.register("art/g" + generation + "/f" + i, img.frames.get(i)));
            }
            a.delays = img.delaysMs; a.total = img.totalMs; a.w = img.width; a.h = img.height;
            AnimatedHudClient.LOGGER.info("container image loaded: '{}' {}x{}, {} frame(s)", name, a.w, a.h, a.frames.size());
        } catch (Throwable t) {
            release(a);
            a.error = t.getClass().getSimpleName() + ": " + t.getMessage();
            AnimatedHudClient.LOGGER.warn("failed to load image '{}'", name, t);
        }
        return a;
    }

    private static void release(Art a) {
        for (Identifier id : a.frames) McTextures.release(id);
        a.frames.clear();
    }

    public static void clearArts() {
        for (Art a : arts.values()) release(a);
        arts.clear();
    }

    public static Identifier frameAt(Art a, long nowMs, double speed) {
        if (a == null || a.frames.isEmpty()) return null;
        return a.frames.get(AnimatedImage.indexAt(a.delays, a.total, nowMs, speed));
    }
}
