import com.tekika.animatedhud.core.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

/** MC不要の整合チェック。ビルド前に回すと、キー漏れ・マスク崩れ・ID重複を拾える。
 *  javac -d out src/main/java/com/tekika/animatedhud/core/*.java tools/Verify.java
 *  java -cp out Verify
 *  (リポジトリのルートで実行) */
public class Verify {
    static int errors = 0;

    static void err(String s) { errors++; System.out.println("NG  " + s); }

    static Map<String, String> lang(String f) throws Exception {
        String t = Files.readString(Path.of("src/main/resources/assets/animatedhud/lang/" + f));
        Map<String, String> m = new LinkedHashMap<>();
        Matcher mt = Pattern.compile("\"((?:[^\"\\\\]|\\\\.)*)\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(t);
        while (mt.find()) {
            if (m.put(mt.group(1), mt.group(2)) != null) err(f + ": 重複キー " + mt.group(1));
        }
        return m;
    }

    static int count(String s, String sub) { int n = 0, i = 0; while ((i = s.indexOf(sub, i)) >= 0) { n++; i += sub.length(); } return n; }

    public static void main(String[] a) throws Exception {
        // ---- ID重複 ----
        Set<String> seen = new HashSet<>();
        for (Theme t : Themes.ALL) if (!seen.add(t.id())) err("テーマID重複 " + t.id());
        if (seen.contains(CustomTheme.ID)) err("カスタムのIDと衝突 " + CustomTheme.ID);
        seen.clear();
        for (Style s : Styles.ALL) if (!seen.add(s.id())) err("スタイルID重複 " + s.id());
        seen.clear();
        for (IconShape s : Icons.SHAPES) {
            if (!seen.add(s.id())) err("アイコンID重複 " + s.id());
            if (s.px() != null) { if (s.px().length != 81) err("ドット絵アイコン " + s.id() + " は81要素ではない"); continue; }
            if (s.mask().length != 7) err("アイコン " + s.id() + " は7行ではない");
            for (String row : s.mask()) if (row.length() != 7 || !row.matches("[#.]+")) err("アイコン " + s.id() + " の行が不正: '" + row + "'");
        }
        // ---- テーマのアイコン参照 ----
        for (Theme t : Themes.ALL) {
            if (Icons.byId(t.healthIcon()) == null) err("テーマ " + t.id() + " の healthIcon が無い: " + t.healthIcon());
            if (Icons.byId(t.foodIcon()) == null) err("テーマ " + t.id() + " の foodIcon が無い: " + t.foodIcon());
        }
        // ---- マイクラモチーフ ----
        for (Theme t : Themes.ALL) if (t.isMotif()) {
            int[] tile = Motifs.tile(t.motif());
            if (tile == null || tile.length != 256) err("テーマ " + t.id() + " のテクスチャが無い: " + t.motif());
        }
        for (Theme t : Themes.ALL) if (t.isMotif() && !Motifs.hasGameRecipe(t.motif())) err("テーマ " + t.id() + " にゲームのテクスチャの読み方(GAME)が無い: " + t.motif());
        // 本物のテクスチャが手元にあるとき(-Dmc.textures=assets/minecraft のフォルダ)は、すべて実際に読めることを確かめる
        String texDir = System.getProperty("mc.textures");
        if (texDir != null) {
            Path root = Path.of(texDir);
            Motifs.setProvider(path -> { try { var f = root.resolve(path).toFile(); return f.exists() ? javax.imageio.ImageIO.read(f) : null; } catch (Exception e) { return null; } });
            for (Theme t : Themes.ALL) if (t.isMotif() && !Motifs.loadsFromGame(t.motif())) err("テーマ " + t.id() + " のテクスチャがゲーム本体から読めない: " + t.motif());
            Motifs.setProvider(null);
        }
        // HudRenderer が使うスプライト名がすべて焼かれているか
        {
            List<String> keys = new ArrayList<>(List.of("hotbar", "selection", "xp_bg", "xp_fill", "air_full", "air_empty"));
            for (String g : List.of("health", "armor", "food")) for (String st : List.of("full", "half", "empty")) keys.add(g + "_" + st);
            keys.add("food_half_r");
            for (String v : List.of("poison", "wither", "frozen", "abs", "mount", "flash")) for (String st : List.of("full", "half")) keys.add("health_" + v + "_" + st);
            keys.add("health_flash_empty");
            for (Theme t : List.of(Themes.byId("sakura_moon"), Themes.byId("creeper"), Themes.byId("custom"))) {
                var baked = PresetBaker.bake(t, Styles.ALL.get(0), null, null, null, null);
                for (String k : keys) if (!baked.containsKey(k)) err("bake の結果に " + k + " が無い(テーマ " + t.id() + ")");
            }
        }
        // ---- 旧ID ----
        for (String old : List.of("forest_leaf", "mono_slate", "monochrome", "lavender_dream", "snow_white", "rose_quartz", "night_feather", "blueberry", "ice_mint",
                "pastel_sky", "jade", "royal_gold", "amber", "desert", "mocha_latte", "chocolate", "autumn", "volcano", "coral", "twilight", "ruby", "clover_mint", "warden", "axolotl", "slime", "bee", "wither"))
            if (Themes.byId(old) == null) err("旧テーマID " + old + " の移行先が無い");
        // ---- カスタムテーマ ----
        for (int h = 0; h < 360; h += 15) for (int sat = 0; sat <= 100; sat += 50) {
            CustomTheme.set(h, sat, 100, 60);
            Theme t = CustomTheme.build();
            if ((t.primary() >>> 24) != 0xFF || (t.dark() >>> 24) != 0xFF) err("カスタムの色にalphaが無い h=" + h);
        }
        CustomTheme.set(330, 45, 95, 60);

        // ---- 言語ファイル ----
        Map<String, String> en = lang("en_us.json"), ja = lang("ja_jp.json");
        for (String k : en.keySet()) if (!ja.containsKey(k)) err("ja_jp に無いキー " + k);
        for (String k : ja.keySet()) if (!en.containsKey(k)) err("en_us に無いキー " + k);
        for (String k : en.keySet()) if (ja.containsKey(k) && count(en.get(k), "%s") != count(ja.get(k), "%s")) err("%s の数が en/ja で違う " + k);
        // 同じ種類(theme/style/icon)の中で表示名が重複しない(選ぶときに区別できる)
        for (Map<String, String> lm : List.of(en, ja)) for (String kind : List.of("theme", "style", "icon")) {
            Map<String, String> seenName = new HashMap<>();
            for (var e : lm.entrySet()) if (e.getKey().startsWith("animatedhud." + kind + ".")) {
                String prev = seenName.put(e.getValue(), e.getKey());
                if (prev != null) err("表示名が重複: '" + e.getValue() + "' (" + prev + " と " + e.getKey() + ")");
            }
        }
        for (String k : List.of("key.animatedhud.open_config", "key.category.animatedhud.main")) { if (!en.containsKey(k)) err("en_us に無い " + k); if (!ja.containsKey(k)) err("ja_jp に無い " + k); }
        List<String> need = new ArrayList<>();
        for (Theme t : Themes.ALL) need.add("animatedhud.theme." + t.id());
        need.add("animatedhud.theme." + CustomTheme.ID);
        for (Style s : Styles.ALL) need.add("animatedhud.style." + s.id());
        for (IconShape s : Icons.SHAPES) need.add("animatedhud.icon." + s.id());
        String ck = Files.readString(Path.of("src/main/java/com/tekika/animatedhud/ContainerKeys.java"));
        Matcher km = Pattern.compile("List\\.of\\(([^;]*)\\);").matcher(ck);
        if (km.find()) {
            Matcher q = Pattern.compile("\"(\\w+)\"").matcher(km.group(1));
            while (q.find()) need.add("animatedhud.container." + q.group(1));
        }
        for (String k : need) { if (!en.containsKey(k)) err("en_us に無い " + k); if (!ja.containsKey(k)) err("ja_jp に無い " + k); }

        // ---- ソース中の T.c("...") ----
        Set<String> used = new TreeSet<>();
        try (var st = Files.walk(Path.of("src/main/java"))) {
            for (Path p : (Iterable<Path>) st.filter(x -> x.toString().endsWith(".java"))::iterator) {
                Matcher m = Pattern.compile("T\\.c\\(\"([\\w.]+)\"").matcher(Files.readString(p));
                while (m.find()) used.add(m.group(1));
                // 三項演算子や変数経由のキー
                Matcher m2 = Pattern.compile("\"((?:icon|io|hud|bg|prof|custom|preset|picker|sec|tab)\\.[\\w.]+)\"").matcher(Files.readString(p));
                while (m2.find()) used.add(m2.group(1));
            }
        }
        for (String k : used) if (!k.endsWith(".") && !en.containsKey("animatedhud." + k)) err("コードが使うキーが en_us に無い: " + k);

        // ツールチップ: ConfigScreen の toggle/button/cycle/slider/tipped の第1引数 + 変数経由の icon.* / custom.* には tip.<キー> が必要
        String cs = Files.readString(Path.of("src/main/java/com/tekika/animatedhud/ConfigScreen.java"));
        Set<String> tips = new TreeSet<>(List.of("icon.health", "icon.food", "icon.armor", "icon.air", "custom.hue", "custom.sat", "custom.val", "custom.shift", "custom.bgx", "custom.bgy", "custom.bgscale", "hud.posx", "hud.posy", "hud.size", "random", "undo"));
        Matcher tm = Pattern.compile("(?:toggle|button|cycle|slider|tipped|note)\\(\"([\\w.]+)\"").matcher(cs);
        while (tm.find()) tips.add(tm.group(1));
        for (String k : tips) {
            if (!en.containsKey("animatedhud.tip." + k)) err("tip が en_us に無い: " + k);
            if (!ja.containsKey("animatedhud.tip." + k)) err("tip が ja_jp に無い: " + k);
        }

        System.out.println("テーマ " + Themes.ALL.size() + " / スタイル " + Styles.ALL.size() + " / アイコン " + Icons.SHAPES.size()
            + " / 言語キー " + en.size() + " / コード中のキー " + used.size());
        System.out.println(errors == 0 ? "OK: 問題なし" : "NG: " + errors + " 件");
        if (errors > 0) System.exit(1);
    }
}
