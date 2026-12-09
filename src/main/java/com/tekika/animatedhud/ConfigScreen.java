package com.tekika.animatedhud;

import com.tekika.animatedhud.core.CustomTheme;
import com.tekika.animatedhud.core.Style;
import com.tekika.animatedhud.core.Styles;
import com.tekika.animatedhud.core.Theme;
import com.tekika.animatedhud.core.Themes;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/**
 * 設定画面。タブは4つ(HUD / 背景 / プロファイル / 入出力)で、1タブは基本1画面に収まる。
 * 設定は「1行=1〜2個のボタン」の2列配置。収まらない画面(小さい窓・大きいGUI倍率・割り当て一覧)は
 * 行単位でスクロールする(ホイール or 右の▲▼)。変更は即時反映。
 */
public final class ConfigScreen extends Screen {
    private enum Tab { HUD, BACKGROUND, PROFILES }

    private static final int LINE = 22;

    private static Tab currentTab = Tab.HUD;
    private static String editProfile = null;
    private static String selectedPreset = null;
    /** タブごとのスクロール位置(行数)。 */
    private static final int[] scroll = new int[Tab.values().length];

    private final Screen parent;
    private final List<Runnable> refreshers = new ArrayList<>();
    private Component status = Component.empty();
    private final Random rng = new Random();
    /** 直前の「ランダム」を元に戻す処理。無ければ null。 */
    private Runnable undo = null;
    private boolean resetArmed = false;
    private EditBox nameBox;
    private int maxScroll = 0;
    /** いま組み立て中の部品に付けるツールチップ(セル単位)。 */
    private Component pendingTip = null;
    /** HUDプレビューの左上。出さないときは -1。 */
    private int previewX = -1, previewY = -1;

    public ConfigScreen(Screen parent) {
        super(T.c("title"));
        this.parent = parent;
    }

    /** 1つのボタン類。(x, y, 幅) を受けて部品を置く。 */
    private interface Cell { void add(int x, int y, int w); }

    /** 画面の1行。見出し行か、横に並ぶ1〜3個のセル(狭い画面では1個ずつ縦積み)。 */
    private record Line(Component header, List<Cell> cells) {}

    private static Line header(Component h) { return new Line(Component.literal("▸ ").append(h), null); }

    private static Line line(Cell... cells) { return new Line(null, List.of(cells)); }

    // ================= レイアウト =================
    @Override
    protected void init() {
        refreshers.clear();
        HudConfig c = HudConfig.get();
        if (editProfile == null || !c.profiles.containsKey(editProfile)) editProfile = c.defaultProfile;

        // タブ
        Tab[] tabs = Tab.values();
        Component[] names = {T.c("tab.hud"), T.c("tab.bg"), T.c("tab.profiles")};
        int tabW = Math.max(50, Math.min(110, (width - 16 - 8) / 3));
        int tabX = (width - (tabW * 3 + 8)) / 2;
        for (int i = 0; i < 3; i++) {
            final Tab t = tabs[i];
            Button b = addRenderableWidget(Button.builder(names[i], bb -> { currentTab = t; resetArmed = false; rebuildWidgets(); })
                .bounds(tabX + i * (tabW + 4), 6, tabW, 20).build());
            b.active = (t != currentTab);
        }

        List<Line> src = switch (currentTab) {
            case HUD -> hudLines(c);
            case BACKGROUND -> backgroundLines(c);
            case PROFILES -> profileLines(c);
        };
        List<Line> lines = flatten(src, width < 300);

        int contentW = Math.max(120, Math.min(width - 56, 340));
        int x0 = (width - contentW) / 2;
        previewX = -1;
        if (currentTab == Tab.HUD) { // 横幅に余裕があれば、右側にHUDプレビューを出す
            int cw = Math.min(340, width - 28 - 8 - HudPreview.W - 16);
            if (cw >= 260) {
                contentW = cw;
                x0 = (width - (cw + 28 + 8 + HudPreview.W)) / 2;
                previewX = x0 + cw + 28 + 8;
                previewY = 32;
            }
        }
        int top = 32, bottom = height - 44;
        int visible = Math.max(2, (bottom - top) / LINE);
        maxScroll = Math.max(0, lines.size() - visible);
        int ti = currentTab.ordinal();
        scroll[ti] = Math.max(0, Math.min(scroll[ti], maxScroll));

        for (int r = 0; r < visible && scroll[ti] + r < lines.size(); r++) {
            Line ln = lines.get(scroll[ti] + r);
            int y = top + r * LINE;
            if (ln.header() != null) {
                addRenderableWidget(new StringWidget(x0, y + 7, contentW, 12, ln.header(), font));
                continue;
            }
            int n = ln.cells().size(), cw = (contentW - 4 * (n - 1)) / n;
            for (int j = 0; j < n; j++) ln.cells().get(j).add(x0 + j * (cw + 4), y, cw);
        }

        if (maxScroll > 0) {
            int sx = x0 + contentW + 4;
            addRenderableWidget(Button.builder(Component.literal("▲"), b -> scrollBy(-1)).bounds(sx, top, 18, 20).build()).active = scroll[ti] > 0;
            addRenderableWidget(Button.builder(Component.literal("▼"), b -> scrollBy(1)).bounds(sx, top + (visible - 1) * LINE, 18, 20).build()).active = scroll[ti] < maxScroll;
        }

        StringWidget st = addRenderableWidget(new StringWidget(8, height - 40, width - 16, 12, status, font));
        refreshers.add(() -> st.setMessage(status));
        int sideW = Math.max(40, Math.min(80, (width - 100 - 24) / 2));
        addRenderableWidget(Button.builder(T.c("done"), b -> onClose()).bounds(width / 2 - 50, height - 26, 100, 20).build());
        Button rnd = addRenderableWidget(Button.builder(T.c("random"), b -> randomize(HudConfig.get())).tooltip(Tooltip.create(T.c("tip.random"))).bounds(width / 2 - 54 - sideW, height - 26, sideW, 20).build());
        rnd.active = (currentTab != Tab.PROFILES);
        Button und = addRenderableWidget(Button.builder(T.c("undo"), b -> {
            if (undo != null) { undo.run(); undo = null; setStatus(T.c("random.undone")); rebuildWidgets(); }
        }).tooltip(Tooltip.create(T.c("tip.undo"))).bounds(width / 2 + 54, height - 26, sideW, 20).build());
        und.active = (undo != null);
        refresh();
    }

    /** 狭い画面では、横並びの行を1個ずつの行に分ける。 */
    private static List<Line> flatten(List<Line> in, boolean narrow) {
        if (!narrow) return in;
        List<Line> out = new ArrayList<>();
        for (Line l : in) {
            if (l.header() != null || l.cells().size() == 1) out.add(l);
            else for (Cell c : l.cells()) out.add(line(c));
        }
        return out;
    }

    private void scrollBy(int d) {
        int ti = currentTab.ordinal();
        int n = Math.max(0, Math.min(scroll[ti] + d, maxScroll));
        if (n != scroll[ti]) { scroll[ti] = n; rebuildWidgets(); }
    }

    // ホイール。シグネチャが版で違うとこのメソッドは呼ばれないだけ(▲▼ボタンは常に使える)。
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (maxScroll == 0 || scrollY == 0) return false;
        scrollBy(scrollY > 0 ? -1 : 1);
        return true;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        if (previewX >= 0 && currentTab == Tab.HUD) HudPreview.draw(g, previewX, previewY);
    }

    private void refresh() { for (Runnable r : refreshers) r.run(); }

    private void setStatus(Component s) { status = s; refresh(); }

    // ================= 部品 =================
    /** セル全体にツールチップを付ける(lang の animatedhud.tip.<key>)。 */
    private Cell tipped(String tip, Cell cell) {
        return (x, y, w) -> { pendingTip = T.c("tip." + tip); cell.add(x, y, w); pendingTip = null; };
    }

    private Button.Builder withTip(Button.Builder b) {
        return pendingTip == null ? b : b.tooltip(Tooltip.create(pendingTip));
    }

    private void tipWidget(AbstractWidget w) {
        if (pendingTip != null) w.setTooltip(Tooltip.create(pendingTip));
    }

    private Cell button(String tip, Supplier<Component> label, Runnable click) {
        return tipped(tip, (x, y, w) -> {
            Button b = addRenderableWidget(withTip(Button.builder(label.get(), bb -> { click.run(); refresh(); })).bounds(x, y, w, 20).build());
            refreshers.add(() -> b.setMessage(label.get()));
        });
    }

    /** 押せない説明用のボタン(グレー表示)。 */
    private Cell note(String tip, Supplier<Component> label) {
        return tipped(tip, (x, y, w) -> {
            Button b = addRenderableWidget(withTip(Button.builder(label.get(), bb -> { })).bounds(x, y, w, 20).build());
            b.active = false;
        });
    }

    private Cell toggle(String tip, Supplier<Component> label, Runnable flip) { return button(tip, label, flip); }

    /** [<] [ラベル(押すと次へ)] [>] */
    private Cell cycle(String tip, Supplier<Component> label, IntConsumer step) { return cycle(tip, label, step, () -> step.accept(1)); }

    /** 真ん中を押したときの動作を指定できる版(一覧から選ぶ画面を開くのに使う)。 */
    private Cell cycle(String tip, Supplier<Component> label, IntConsumer step, Runnable onMiddle) {
        return tipped(tip, (x, y, w) -> {
            addRenderableWidget(withTip(Button.builder(Component.literal("<"), b -> { step.accept(-1); refresh(); })).bounds(x, y, 20, 20).build());
            Button mid = addRenderableWidget(withTip(Button.builder(label.get(), b -> { onMiddle.run(); refresh(); })).bounds(x + 22, y, w - 44, 20).build());
            addRenderableWidget(withTip(Button.builder(Component.literal(">"), b -> { step.accept(1); refresh(); })).bounds(x + w - 20, y, 20, 20).build());
            refreshers.add(() -> mid.setMessage(label.get()));
        });
    }

    private Cell slider(String tip, Component label, int min, int max, IntSupplier get, String unit, IntConsumer set) {
        return tipped(tip, (x, y, w) -> {
            Slider sl = new Slider(x, y, w, 20, label, min, max, get.getAsInt(), unit, set);
            tipWidget(sl);
            addRenderableWidget(sl);
        });
    }

    private void openPicker(Component title, List<Component> options, int current, IntConsumer pick) {
        McCompat.show(minecraft, new PickerScreen(this, title, options, current, pick));
    }

    // ================= HUDタブ =================
    private List<Line> hudLines(HudConfig c) {
        List<Line> r = new ArrayList<>();
        r.add(line(
            toggle("hud.enabled", () -> T.c("hud.enabled", T.onoff(c.hudEnabled)), () -> c.hudEnabled = !c.hudEnabled),
            slider("hud.opacity", T.c("hud.opacity"), 0, 100, () -> c.hudAlphaPercent, "%", v -> c.hudAlphaPercent = v)));
        r.add(line(cycle("hud.theme", () -> T.c("hud.theme", themeName(c)), d -> {
            List<Theme> l = Themes.choices();
            int i = Math.max(0, themeIndex(l, c.theme));
            c.theme = l.get(Math.floorMod(i + d, l.size())).id();
            SkinManager.rebuildHud();
            rebuildWidgets(); // 「カスタム」の調整行が出入りする
        }, () -> {
            List<Theme> l = Themes.choices();
            List<Component> names = new ArrayList<>();
            for (Theme t : l) names.add(T.theme(t));
            openPicker(T.c("picker.theme"), names, themeIndex(l, c.theme), i -> {
                c.theme = l.get(i).id();
                SkinManager.rebuildHud();
            });
        })));
        if (CustomTheme.ID.equals(c.theme)) {
            r.add(line(
                customCycle(c, "custom.hue", () -> c.customHue, 15, true, v -> c.customHue = v),
                customCycle(c, "custom.sat", () -> c.customSat, 10, false, v -> c.customSat = v)));
            r.add(line(
                customCycle(c, "custom.val", () -> c.customVal, 10, false, v -> c.customVal = v),
                customCycle(c, "custom.shift", () -> c.customShift, 15, true, v -> c.customShift = v)));
            r.add(line(cycle("custom.bg", () -> T.c("custom.bg", c.customBg.isEmpty() ? T.c("bg.none") : T.lit(c.customBg)), d -> {
                List<String> names = new ArrayList<>();
                names.add("");
                names.addAll(SkinManager.library().listNames());
                c.customBg = names.get(Math.floorMod(Math.max(0, names.indexOf(c.customBg)) + d, names.size()));
                SkinManager.rebuildHud();
                rebuildWidgets(); // 画像を選んだ/外したときに、位置・拡大率の行が出入りする
            })));
            if (!c.customBg.isEmpty()) { // 画像の位置と拡大率(1行にまとめて小さく。真ん中を押すと初期値に戻る)
                r.add(line(
                    bgStep(c, "custom.bgx", () -> c.customBgX, 4, -200, 200, 0, true, v -> c.customBgX = v),
                    bgStep(c, "custom.bgy", () -> c.customBgY, 2, -40, 40, 0, true, v -> c.customBgY = v),
                    bgStep(c, "custom.bgscale", () -> c.customBgScale, 10, 20, 400, 100, true, v -> c.customBgScale = v)));
            }
        }
        Theme curTheme = Themes.byId(c.theme);
        if (curTheme != null && curTheme.isMotif()) { // マイクラモチーフはホットバー等がテーマ固有の絵なので、スタイルは使われない
            r.add(line(note("hud.style.motif", () -> T.c("hud.style.motif"))));
        } else {
            r.add(line(cycle("hud.style", () -> T.c("hud.style", styleName(c)), d -> {
                int i = Math.max(0, Styles.ALL.indexOf(Styles.byId(c.style)));
                c.style = Styles.ALL.get(Math.floorMod(i + d, Styles.ALL.size())).id();
                SkinManager.rebuildHud();
            }, () -> {
                List<Component> names = new ArrayList<>();
                for (Style s : Styles.ALL) names.add(T.style(s));
                openPicker(T.c("picker.style"), names, Styles.ALL.indexOf(Styles.byId(c.style)), i -> {
                    c.style = Styles.ALL.get(i).id();
                    SkinManager.rebuildHud();
                });
            })));
        }
        r.add(line(
            toggle("hud.hunger", () -> T.c("hud.hunger", T.c(c.foodDrainFromLeft ? "hud.hunger.left" : "hud.hunger.right")),
                () -> c.foodDrainFromLeft = !c.foodDrainFromLeft),
            toggle("hud.lowhealth", () -> T.c("hud.lowhealth", T.onoff(c.lowHealthWarning)), () -> c.lowHealthWarning = !c.lowHealthWarning)));
        r.add(line( // HUD全体の位置とサイズ(1行にまとめて小さく。真ん中を押すと初期値)
            bgStep(c, "hud.posx", () -> c.hudOffsetX, 4, -300, 300, 0, false, v -> c.hudOffsetX = v),
            bgStep(c, "hud.posy", () -> c.hudOffsetY, 2, -200, 200, 0, false, v -> c.hudOffsetY = v),
            bgStep(c, "hud.size", () -> c.hudScale, 10, 50, 200, 100, false, v -> c.hudScale = v)));
        r.add(header(T.c("sec.icons")));
        r.add(line(
            iconCycle("icon.health", () -> c.healthIcon, v -> c.healthIcon = v),
            iconCycle("icon.food", () -> c.foodIcon, v -> c.foodIcon = v)));
        r.add(line(
            iconCycle("icon.armor", () -> c.armorIcon, v -> c.armorIcon = v),
            iconCycle("icon.air", () -> c.airIcon, v -> c.airIcon = v)));
        r.add(header(T.c("sec.presets")));
        r.add(line(
            cycle("preset.entry", () -> T.c("preset.entry", selectedPreset == null ? T.c("bg.none") : T.lit(selectedPreset)), d -> {
                List<String> n = new ArrayList<>();
                n.add("");
                n.addAll(c.hudPresets.keySet());
                String cur = selectedPreset == null ? "" : selectedPreset;
                String next = n.get(Math.floorMod(Math.max(0, n.indexOf(cur)) + d, n.size()));
                selectedPreset = next.isEmpty() ? null : next;
            }, () -> {
                HudPreset p = selectedPreset == null ? null : c.hudPresets.get(selectedPreset);
                if (p == null) { setStatus(T.c("preset.selectfirst")); return; }
                HudPresets.apply(c, p);
                SkinManager.rebuildHud();
                setStatus(T.c("preset.loaded", selectedPreset));
                rebuildWidgets();
            }),
            button("preset.save", () -> T.c("preset.save"), () -> {
                String name = HudPresets.uniqueName(c);
                c.hudPresets.put(name, HudPresets.snapshot(c));
                selectedPreset = name;
                setStatus(T.c("preset.saved", name));
            })));
        r.add(line(
            button("preset.delete", () -> T.c("preset.delete"), () -> {
                if (selectedPreset == null || c.hudPresets.remove(selectedPreset) == null) { setStatus(T.c("preset.selectfirst")); return; }
                setStatus(T.c("preset.deleted", selectedPreset));
                selectedPreset = null;
            }),
            button("icon.reset", () -> T.c("icon.reset"), () -> {
                c.healthIcon = ""; c.foodIcon = ""; c.armorIcon = ""; c.airIcon = "";
                SkinManager.rebuildHud();
            })));
        return r;
    }

    /** 数値1つ分(HUD背景画像の位置・拡大率、HUD全体の位置・サイズ)。< > で一定幅ずつ、真ん中を押すと初期値。rebake=trueなら、変えるたびにHUDの絵を作り直す。 */
    private Cell bgStep(HudConfig c, String key, IntSupplier get, int step, int min, int max, int reset, boolean rebake, IntConsumer set) {
        return cycle(key, () -> T.c(key, get.getAsInt()), d -> {
            set.accept(Math.max(min, Math.min(max, get.getAsInt() + d * step)));
            if (rebake) SkinManager.rebuildHud();
        }, () -> {
            set.accept(reset);
            if (rebake) SkinManager.rebuildHud();
        });
    }

    /** カスタムテーマの数値1つ分。< > で一定幅ずつ増減(色相は一周する)。押すたびにHUDを作り直す。 */
    private Cell customCycle(HudConfig c, String key, IntSupplier get, int step, boolean wrap, IntConsumer set) {
        return cycle(key, () -> T.c(key, get.getAsInt()), d -> {
            int v = get.getAsInt() + d * step;
            set.accept(wrap ? Math.floorMod(v, 360) : v);
            HudPresets.syncCustom(c);
            SkinManager.rebuildHud();
        });
    }

    private static int themeIndex(List<Theme> l, String id) {
        for (int i = 0; i < l.size(); i++) if (l.get(i).id().equals(id)) return i;
        return -1;
    }

    /** アイコン1種類分。<> で順送り、真ん中を押すと一覧から選ぶ。 */
    private Cell iconCycle(String labelKey, Supplier<String> get, Consumer<String> set) {
        return cycle(labelKey, () -> T.c(labelKey, IconOptions.label(get.get())), d -> {
            set.accept(IconOptions.step(get.get(), d));
            SkinManager.rebuildHud();
        }, () -> {
            List<String> specs = IconOptions.all();
            List<Component> names = new ArrayList<>();
            for (String s : specs) names.add(IconOptions.label(s));
            openPicker(T.c("picker.icon", T.c(labelKey + ".name")), names,
                specs.indexOf(get.get() == null ? "" : get.get()), i -> {
                    set.accept(specs.get(i));
                    SkinManager.rebuildHud();
                });
        });
    }

    private static Component themeName(HudConfig c) { Theme t = Themes.byId(c.theme); return t == null ? T.lit(c.theme) : T.theme(t); }
    private static Component styleName(HudConfig c) { Style s = Styles.byId(c.style); return s == null ? T.lit(c.style) : T.style(s); }

    // ================= 背景タブ(編集中プロファイルの見た目) =================
    private ContainerProfile p() { return HudConfig.get().profiles.get(editProfile); }

    private Cell profileCycle(HudConfig c) {
        return cycle("bg.editing", () -> T.c("bg.editing", editProfile + (editProfile.equals(c.defaultProfile) ? " " + T.c("prof.is_default").getString() : "")), d -> {
            List<String> n = c.profileNames();
            editProfile = n.get(Math.floorMod(Math.max(0, n.indexOf(editProfile)) + d, n.size()));
            rebuildWidgets();
        });
    }

    private List<Line> backgroundLines(HudConfig c) {
        List<Line> r = new ArrayList<>();
        r.add(line(profileCycle(c)));
        r.add(line(
            cycle("bg.image", () -> T.c("bg.image", p().image.isEmpty() ? T.c("bg.none") : T.lit(p().image)), d -> {
                List<String> names = new ArrayList<>();
                names.add("");
                names.addAll(SkinManager.library().listNames());
                p().image = names.get(Math.floorMod(Math.max(0, names.indexOf(p().image)) + d, names.size()));
            }),
            cycle("bg.fit", () -> T.c("bg.fit", p().fit), d -> {
                String[] f = {"COVER", "CONTAIN", "STRETCH"};
                int i = 0; for (int k = 0; k < 3; k++) if (f[k].equals(p().fit)) i = k;
                p().fit = f[Math.floorMod(i + d, 3)];
            })));
        r.add(line(
            slider("bg.scale", T.c("bg.scale"), 10, 400, () -> p().scalePercent, "%", v -> p().scalePercent = v),
            slider("bg.opacity", T.c("bg.opacity"), 0, 100, () -> p().alphaPercent, "%", v -> p().alphaPercent = v)));
        r.add(line(
            slider("bg.offx", T.c("bg.offx"), -300, 300, () -> p().offsetX, "", v -> p().offsetX = v),
            slider("bg.offy", T.c("bg.offy"), -300, 300, () -> p().offsetY, "", v -> p().offsetY = v)));
        r.add(line(
            slider("bg.gifspeed", T.c("bg.gifspeed"), 10, 500, () -> p().gifSpeedPercent, "%", v -> p().gifSpeedPercent = v),
            slider("bg.playerbox", T.c("bg.playerbox"), 0, 100, () -> p().playerAreaAlphaPercent, "%", v -> p().playerAreaAlphaPercent = v)));
        r.add(line(
            toggle("bg.slotframes", () -> T.c("bg.slotframes", T.onoff(p().drawSlotFrames)), () -> p().drawSlotFrames = !p().drawSlotFrames),
            slider("bg.slotframealpha", T.c("bg.slotframealpha"), 0, 100, () -> p().slotFrameAlphaPercent, "%", v -> p().slotFrameAlphaPercent = v)));
        r.add(line(
            button("io.openimages", () -> T.c("io.openimages"), this::openImagesFolder),
            button("io.reload", () -> T.c("io.reload"), () -> { SkinManager.rebuildAll(); setStatus(T.c("io.reloaded")); })));
        return r;
    }

    private void openImagesFolder() {
        var dir = HudConfig.imagesDir();
        try {
            McCompat.openFolder(dir);
            setStatus(T.c("io.openimages.opened"));
        } catch (java.io.IOException e) {
            AnimatedHudClient.LOGGER.warn("cannot open folder {}", dir, e);
            setStatus(T.c("io.openimages.failed"));
        }
    }

    // ================= プロファイルタブ(全体設定・管理・コンテナ別割り当て) =================
    private List<Line> profileLines(HudConfig c) {
        List<Line> r = new ArrayList<>();
        r.add(line(
            toggle("prof.art", () -> T.c("prof.art", T.onoff(c.containerEnabled)), () -> c.containerEnabled = !c.containerEnabled),
            toggle("prof.creative", () -> T.c("prof.creative", T.onoff(c.creativeScreenEnabled)), () -> c.creativeScreenEnabled = !c.creativeScreenEnabled)));
        r.add(line(cycle("prof.default", () -> T.c("prof.default", c.defaultProfile), d -> {
            List<String> n = c.profileNames();
            c.defaultProfile = n.get(Math.floorMod(Math.max(0, n.indexOf(c.defaultProfile)) + d, n.size()));
        })));

        r.add(header(T.c("sec.manage")));
        r.add(line(profileCycle(c)));
        r.add(line(
            tipped("prof.new", (x, y, w) -> addRenderableWidget(withTip(Button.builder(T.c("prof.new"), b -> { editProfile = c.createProfile(); rebuildWidgets(); })).bounds(x, y, w, 20).build())),
            tipped("prof.copy", (x, y, w) -> addRenderableWidget(withTip(Button.builder(T.c("prof.copy"), b -> { editProfile = c.duplicateProfile(editProfile); rebuildWidgets(); })).bounds(x, y, w, 20).build())),
            tipped("prof.delete", (x, y, w) -> addRenderableWidget(withTip(Button.builder(T.c("prof.delete"), b -> {
                if (c.deleteProfile(editProfile)) { editProfile = c.defaultProfile; setStatus(T.c("prof.deleted")); rebuildWidgets(); }
                else setStatus(T.c("prof.lastone"));
            })).bounds(x, y, w, 20).build()))));
        r.add(line(tipped("prof.rename", (x, y, w) -> {
            nameBox = addRenderableWidget(new EditBox(font, x, y, w - 64, 20, Component.empty()));
            tipWidget(nameBox);
            nameBox.setMaxLength(24);
            nameBox.setValue(editProfile);
            addRenderableWidget(withTip(Button.builder(T.c("prof.rename"), b -> {
                if (c.renameProfile(editProfile, nameBox.getValue())) { editProfile = nameBox.getValue().trim(); setStatus(T.c("prof.renamed")); rebuildWidgets(); }
                else setStatus(T.c("prof.badname"));
            })).bounds(x + w - 60, y, 60, 20).build());
        })));
        r.add(line(button("prof.makedefault", () -> T.c("prof.makedefault"), () -> c.defaultProfile = editProfile)));

        r.add(header(T.c("sec.assign")));
        for (String key : ContainerKeys.allKeys()) {
            r.add(line(button("assign", () -> {
                String n = c.assignments.get(key);
                return T.c("assign.entry", ContainerKeys.displayName(key), n == null ? T.c("assign.default", c.defaultProfile) : T.lit(n));
            }, () -> {
                List<String> opts = new ArrayList<>();
                opts.add("");
                opts.addAll(c.profileNames());
                String cur = c.assignments.getOrDefault(key, "");
                String next = opts.get((Math.max(0, opts.indexOf(cur)) + 1) % opts.size());
                if (next.isEmpty()) c.assignments.remove(key); else c.assignments.put(key, next);
            })));
        }
        r.add(header(T.c("sec.reset")));
        r.add(line(button("io.reset", () -> T.c(resetArmed ? "io.reset.confirm" : "io.reset"), () -> {
            if (!resetArmed) { resetArmed = true; return; }
            resetArmed = false;
            HudConfig.resetToDefaults();
            SkinManager.rebuildAll();
            editProfile = null;
            selectedPreset = null;
            undo = null;
            setStatus(T.c("io.resetdone"));
            rebuildWidgets();
        })));
        return r;
    }

    // ================= ランダム =================
    /** 今のタブの「選ぶ系」の設定を、全選択肢から無作為に選び直す。数値スライダーとON/OFFは触らない。1段階だけ元に戻せる。 */
    private void randomize(HudConfig c) {
        switch (currentTab) {
            case HUD -> {
                HudPreset before = HudPresets.snapshot(c);
                List<Theme> themes = Themes.choices();
                Theme t = themes.get(rng.nextInt(themes.size()));
                c.theme = t.id();
                if (CustomTheme.ID.equals(t.id())) { // カスタムは色の4値も無作為に(極端に暗い/薄い値は避ける)
                    c.customHue = rng.nextInt(24) * 15;
                    c.customSat = 20 + rng.nextInt(9) * 10;
                    c.customVal = 60 + rng.nextInt(5) * 10;
                    c.customShift = rng.nextInt(24) * 15;
                    HudPresets.syncCustom(c);
                    List<String> bgs = new ArrayList<>();
                    bgs.add("");
                    bgs.addAll(SkinManager.library().listNames());
                    c.customBg = bgs.get(rng.nextInt(bgs.size()));
                }
                c.style = Styles.ALL.get(rng.nextInt(Styles.ALL.size())).id();
                List<String> icons = IconOptions.all();
                c.healthIcon = icons.get(rng.nextInt(icons.size()));
                c.foodIcon = icons.get(rng.nextInt(icons.size()));
                c.armorIcon = icons.get(rng.nextInt(icons.size()));
                c.airIcon = icons.get(rng.nextInt(icons.size()));
                SkinManager.rebuildHud();
                undo = () -> { HudPresets.apply(c, before); SkinManager.rebuildHud(); };
                setStatus(T.c("random.hud"));
            }
            case BACKGROUND -> {
                final String name = editProfile;
                final ContainerProfile before = p().copy();
                List<String> images = new ArrayList<>();
                images.add("");
                images.addAll(SkinManager.library().listNames());
                p().image = images.get(rng.nextInt(images.size()));
                String[] fits = {"COVER", "CONTAIN", "STRETCH"};
                p().fit = fits[rng.nextInt(fits.length)];
                undo = () -> { if (c.profiles.containsKey(name)) c.profiles.put(name, before); };
                setStatus(T.c("random.bg"));
            }
            default -> { }
        }
        rebuildWidgets();
    }

    @Override
    public void onClose() {
        HudConfig.save();
        McCompat.show(minecraft, parent);
    }

    /** 整数スライダー。 */
    private static final class Slider extends AbstractSliderButton {
        private final Component label;
        private final String unit;
        private final int min, max;
        private final IntConsumer onChange;

        Slider(int x, int y, int w, int h, Component label, int min, int max, int value, String unit, IntConsumer onChange) {
            super(x, y, w, h, Component.empty(), (double) (value - min) / (max - min));
            this.label = label; this.unit = unit; this.min = min; this.max = max; this.onChange = onChange;
            updateMessage();
        }

        private int current() { return min + (int) Math.round(value * (max - min)); }

        @Override protected void updateMessage() { setMessage(Component.empty().append(label).append(Component.literal(": " + current() + unit))); }
        @Override protected void applyValue() { onChange.accept(current()); }
    }
}
