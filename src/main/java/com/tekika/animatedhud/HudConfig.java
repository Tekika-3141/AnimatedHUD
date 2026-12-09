package com.tekika.animatedhud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.tekika.animatedhud.core.Styles;
import com.tekika.animatedhud.core.Themes;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * config/animatedhud/config.json (v2)。画像は config/animatedhud/images/ 。
 * v1(旧版)の設定は読み込み時に自動で移行する。
 */
public final class HudConfig {
    public int configVersion = 2;

    // --- 画面下HUD ---
    public boolean hudEnabled = true;
    public String theme = "sakura_moon";
    public String style = "glass";
    public int hudAlphaPercent = 100;
    /** true=バニラ同様に左から減る(右詰め。境目のアイコンは右半分が満ちる) / false=右から減る(左詰め) */
    public boolean foodDrainFromLeft = true;
    /** アイコン指定: "" = テーマ既定 / "shape:<id>" = 内蔵の形 / "img:<ファイル名>" = images内の画像 */
    public String healthIcon = "", foodIcon = "", armorIcon = "", airIcon = "";
    /** 「カスタム」テーマの色(色相度 / 彩度% / 明るさ% / 副色の色相ずらし度) */
    public int customHue = 330, customSat = 45, customVal = 95, customShift = 60;
    /** 「カスタム」テーマのHUD背景に使う画像(imagesフォルダ内のファイル名。空ならなし) */
    public String customBg = "";
    /** HUD全体の位置とサイズ。位置は画面下中央を基準にしたピクセル(Yは上がプラス)、サイズは%。 */
    public int hudOffsetX = 0, hudOffsetY = 0, hudScale = 100;
    /** 体力が少ないときにハートを脈打たせる/震わせる */
    public boolean lowHealthWarning = true;
    /** 背景画像の位置(HUDのピクセル)と拡大率(%)。100%=枠を覆う大きさ */
    public int customBgX = 0, customBgY = 0, customBgScale = 100;
    /** HUDの見た目の保存枠(名前 -> 内容) */
    public Map<String, HudPreset> hudPresets = new LinkedHashMap<>();

    // --- コンテナ ---
    public boolean containerEnabled = true;
    public boolean creativeScreenEnabled = true;
    public String defaultProfile = "default";
    /** コンテナ種別キー(画面クラス名からScreenを除いたもの。例 Inventory, Container, Furnace) -> プロファイル名 */
    public Map<String, String> assignments = new LinkedHashMap<>();
    public Map<String, ContainerProfile> profiles = new LinkedHashMap<>();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static HudConfig instance = fresh();

    private static HudConfig fresh() {
        HudConfig c = new HudConfig();
        c.profiles.put("default", new ContainerProfile());
        return c;
    }

    public static HudConfig get() { return instance; }

    public static Path dir() { return FabricLoader.getInstance().getConfigDir().resolve("animatedhud"); }
    public static Path imagesDir() { return dir().resolve("images"); }
    private static Path file() { return dir().resolve("config.json"); }

    // ---------- 読み書き ----------
    public static void load() {
        try {
            Files.createDirectories(imagesDir());
            if (Files.exists(file())) instance = parse(Files.readString(file()));
        } catch (Exception e) {
            AnimatedHudClient.LOGGER.warn("config load failed, using defaults", e);
            backupBroken(); // このあと既定値で上書き保存するので、元のファイルを残しておく
            instance = fresh();
        }
        instance.clamp();
        save();
    }

    /** 読めなかった config.json を config.broken-<時刻>.json として残す(失敗しても何もしない)。 */
    private static void backupBroken() {
        try {
            if (Files.exists(file())) Files.copy(file(), dir().resolve("config.broken-" + System.currentTimeMillis() + ".json"));
        } catch (Exception ignored) { }
    }

    public static void save() {
        try {
            Files.createDirectories(dir());
            Files.writeString(file(), GSON.toJson(instance));
        } catch (IOException e) {
            AnimatedHudClient.LOGGER.warn("config save failed", e);
        }
    }

    /** JSON文字列から設定を作る。v1(トップレベルにコンテナ設定がある形)も受け付ける。 */
    static HudConfig parse(String text) {
        JsonObject o = JsonParser.parseString(text).getAsJsonObject();
        HudConfig c = GSON.fromJson(o, HudConfig.class);
        if (c == null) c = new HudConfig();
        if (c.profiles == null || c.profiles.isEmpty() || !o.has("profiles")) {
            c.profiles = new LinkedHashMap<>();
            ContainerProfile p = new ContainerProfile();
            p.image = str(o, "image", p.image); p.fit = str(o, "fit", p.fit);
            p.scalePercent = num(o, "scalePercent", p.scalePercent); p.alphaPercent = num(o, "alphaPercent", p.alphaPercent);
            p.offsetX = num(o, "offsetX", p.offsetX); p.offsetY = num(o, "offsetY", p.offsetY);
            p.gifSpeedPercent = num(o, "gifSpeedPercent", p.gifSpeedPercent);
            p.drawSlotFrames = !o.has("drawSlotFrames") || o.get("drawSlotFrames").getAsBoolean();
            p.slotFrameAlphaPercent = num(o, "slotFrameAlphaPercent", p.slotFrameAlphaPercent);
            c.profiles.put("default", p);
            c.defaultProfile = "default";
        }
        if (o.has("preset") && !o.has("theme")) { // v1: "sakura_moon_glass" -> theme + style
            String id = o.get("preset").getAsString();
            int i = id.lastIndexOf('_');
            if (i > 0) { c.theme = id.substring(0, i); c.style = id.substring(i + 1); }
        }
        c.configVersion = 2;
        return c;
    }

    private static String str(JsonObject o, String k, String d) { return o.has(k) && !o.get(k).isJsonNull() ? o.get(k).getAsString() : d; }
    private static int num(JsonObject o, String k, int d) { return o.has(k) && !o.get(k).isJsonNull() ? o.get(k).getAsInt() : d; }

    public void clamp() {
        hudAlphaPercent = Math.max(0, Math.min(100, hudAlphaPercent));
        theme = Themes.canonical(theme);
        if (Themes.byId(theme) == null) theme = "sakura_moon";
        if (Styles.byId(style) == null) style = "glass";
        if (healthIcon == null) healthIcon = "";
        if (foodIcon == null) foodIcon = "";
        if (armorIcon == null) armorIcon = "";
        if (airIcon == null) airIcon = "";
        HudPresets.syncCustom(this);
        if (customBg == null) customBg = "";
        hudOffsetX = Math.max(-300, Math.min(300, hudOffsetX));
        hudOffsetY = Math.max(-200, Math.min(200, hudOffsetY));
        hudScale = Math.max(50, Math.min(200, hudScale == 0 ? 100 : hudScale));
        customBgX = Math.max(-200, Math.min(200, customBgX));
        customBgY = Math.max(-40, Math.min(40, customBgY));
        customBgScale = Math.max(20, Math.min(400, customBgScale == 0 ? 100 : customBgScale));
        if (hudPresets == null) hudPresets = new LinkedHashMap<>();
        hudPresets.values().removeIf(p -> p == null);
        for (HudPreset p : hudPresets.values()) p.clamp();
        if (profiles == null) profiles = new LinkedHashMap<>();
        profiles.values().removeIf(p -> p == null);
        if (profiles.isEmpty()) profiles.put("default", new ContainerProfile());
        for (ContainerProfile p : profiles.values()) p.clamp();
        if (defaultProfile == null || !profiles.containsKey(defaultProfile)) defaultProfile = profiles.keySet().iterator().next();
        if (assignments == null) assignments = new LinkedHashMap<>();
        assignments.values().removeIf(v -> v == null || !profiles.containsKey(v));
    }

    // ---------- プロファイル操作 ----------
    public ContainerProfile profileFor(String key) {
        String n = assignments.get(key);
        ContainerProfile p = n == null ? null : profiles.get(n);
        if (p == null) p = profiles.get(defaultProfile);
        return p != null ? p : profiles.values().iterator().next();
    }

    public List<String> profileNames() { return new ArrayList<>(profiles.keySet()); }

    public String uniqueName(String base) {
        String b = base.isBlank() ? "profile" : base.trim();
        if (!profiles.containsKey(b)) return b;
        for (int i = 2; ; i++) if (!profiles.containsKey(b + " " + i)) return b + " " + i;
    }

    public String createProfile() {
        String n = uniqueName("profile");
        profiles.put(n, new ContainerProfile());
        return n;
    }

    public String duplicateProfile(String src) {
        ContainerProfile s = profiles.get(src);
        String n = uniqueName(src + " copy");
        profiles.put(n, s == null ? new ContainerProfile() : s.copy());
        return n;
    }

    /** 最後の1つは消せない。割り当て・既定は残りの先頭に付け替える。 */
    public boolean deleteProfile(String name) {
        if (profiles.size() <= 1 || !profiles.containsKey(name)) return false;
        profiles.remove(name);
        assignments.values().removeIf(name::equals);
        if (name.equals(defaultProfile)) defaultProfile = profiles.keySet().iterator().next();
        return true;
    }

    public boolean renameProfile(String old, String neu) {
        String n = neu == null ? "" : neu.trim();
        if (n.isEmpty() || n.length() > 24 || n.matches(".*[\\\\/:*?\"<>|].*")) return false;
        if (!profiles.containsKey(old) || (profiles.containsKey(n) && !n.equals(old))) return false;
        if (n.equals(old)) return true;
        Map<String, ContainerProfile> m = new LinkedHashMap<>();
        for (Map.Entry<String, ContainerProfile> e : profiles.entrySet()) m.put(e.getKey().equals(old) ? n : e.getKey(), e.getValue());
        profiles = m;
        assignments.replaceAll((k, v) -> v.equals(old) ? n : v);
        if (defaultProfile.equals(old)) defaultProfile = n;
        return true;
    }

    public static void resetToDefaults() {
        instance = fresh();
        instance.clamp();
        save();
    }
}
