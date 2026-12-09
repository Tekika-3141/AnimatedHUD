package com.tekika.animatedhud;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Method;

/**
 * 画面下HUDをプリセットの絵で置き換える。Mixin不要: Fabric APIのHudElementRegistry.replaceElementのみ使用。
 * 【バージョン依存ポイント③】original.extractRenderState(...) のメソッド名、g.item / g.itemDecorations / g.text / g.pose()、
 * Inventory#getSelectedSlot、MobEffects.POISON/WITHER、Player#hasEffect/getAbsorptionAmount/isFullyFrozen は
 * MC版で変わることがある。
 * 位置はバニラと同じ座標(体力 h-39 / 防具・空気 h-49 / 経験値 h-29 / ホットバー h-22)を基準に、
 * 設定の位置・サイズ(画面下中央を基準)を pose で掛ける。
 */
public final class HudRenderer {
    private HudRenderer() {}

    public static void register() {
        HudElementRegistry.replaceElement(VanillaHudElements.HOTBAR, o -> (g, dt) -> {
            if (!(ours(true) && draw(g, () -> hotbar(g)))) o.extractRenderState(g, dt);
        });
        HudElementRegistry.replaceElement(VanillaHudElements.HEALTH_BAR, o -> (g, dt) -> {
            if (!(ours(false) && draw(g, () -> health(g)))) o.extractRenderState(g, dt);
        });
        HudElementRegistry.replaceElement(VanillaHudElements.ARMOR_BAR, o -> (g, dt) -> {
            if (!(ours(false) && draw(g, () -> armor(g)))) o.extractRenderState(g, dt);
        });
        HudElementRegistry.replaceElement(VanillaHudElements.FOOD_BAR, o -> (g, dt) -> {
            if (!(ours(false) && !(Minecraft.getInstance().player.getVehicle() instanceof LivingEntity) && draw(g, () -> food(g)))) o.extractRenderState(g, dt);
        });
        // 騎乗中の乗り物の体力(馬など): 満腹度の位置に、橙色に染めたハートで描く
        HudElementRegistry.replaceElement(VanillaHudElements.MOUNT_HEALTH, o -> (g, dt) -> {
            if (!(ours(true) && Minecraft.getInstance().player.getVehicle() instanceof LivingEntity && draw(g, () -> mountHealth(g)))) o.extractRenderState(g, dt); // クリエイティブでも表示される要素なので ours(true)
        });
        HudElementRegistry.replaceElement(VanillaHudElements.AIR_BAR, o -> (g, dt) -> {
            if (!(ours(false) && draw(g, () -> air(g)))) o.extractRenderState(g, dt);
        });
        HudElementRegistry.replaceElement(VanillaHudElements.INFO_BAR, o -> (g, dt) -> {
            Minecraft mc = Minecraft.getInstance();
            if (ours(true)) {
                // 騎乗中でジャンプできる乗り物ならジャンプバー(クリエイティブでも)。そうでなければ経験値バー(経験値があるモードのみ)
                float prog = mc.player.isPassenger() ? jumpCharge(mc.player) : -1f;
                if (prog < 0f && mc.gameMode.hasExperience()) prog = mc.player.experienceProgress;
                final float shown = prog;
                if (shown >= 0f && draw(g, () -> bar(g, shown))) return;
            }
            o.extractRenderState(g, dt);
        });
        // 経験値のレベル数字: 位置・サイズの設定に追従させるため、こちらで描く(騎乗中も)
        HudElementRegistry.replaceElement(VanillaHudElements.EXPERIENCE_LEVEL, o -> (g, dt) -> {
            Minecraft mc = Minecraft.getInstance();
            if (ours(true) && mc.gameMode.hasExperience()) {
                if (mc.player.experienceLevel <= 0 || draw(g, () -> level(g, mc))) return;
            }
            o.extractRenderState(g, dt);
        });
    }

    /** 自前の描画中に例外が出たら、そのセッションは自前の描画をやめてバニラのHUDに戻す(クラッシュさせない)。 */
    private static boolean broken = false;

    /** 位置・サイズの設定を掛けて自前で描く。例外が出たら false(→呼び出し側がバニラの描画に切り替える)。 */
    private static boolean draw(GuiGraphicsExtractor g, Runnable r) {
        try {
            layout(g, r);
            return true;
        } catch (Throwable t) {
            if (!broken) AnimatedHudClient.LOGGER.error("HUD drawing failed; falling back to the vanilla HUD for this session", t);
            broken = true;
            return false;
        }
    }

    /** anyMode=falseならサバイバル/アドベンチャーのみ(体力等はそれ以外で非表示)。 */
    private static boolean ours(boolean anyMode) {
        Minecraft mc = Minecraft.getInstance();
        HudConfig c = HudConfig.get();
        if (broken || !c.hudEnabled || mc.player == null || mc.gameMode == null) return false;
        SkinManager.ensureInit();
        if (!SkinManager.presetReady()) return false;
        if (mc.gameMode.getPlayerMode() == net.minecraft.world.level.GameType.SPECTATOR) return false;
        return anyMode || mc.gameMode.canHurtPlayer();
    }

    /** 位置・サイズの設定を掛けて描く。基準は画面下中央(サイズを変えても下端と中央は動かない)。 */
    private static void layout(GuiGraphicsExtractor g, Runnable draw) {
        HudConfig c = HudConfig.get();
        if (c.hudScale == 100 && c.hudOffsetX == 0 && c.hudOffsetY == 0) { draw.run(); return; }
        float s = c.hudScale / 100f, ax = g.guiWidth() / 2f, ay = g.guiHeight();
        g.pose().pushMatrix();
        try {
            g.pose().translate(ax + c.hudOffsetX, ay - c.hudOffsetY);
            g.pose().scale(s, s);
            g.pose().translate(-ax, -ay);
            draw.run();
        } finally {
            g.pose().popMatrix();
        }
    }

    static void spr(GuiGraphicsExtractor g, String key, int x, int y, int w, int h) { spr(g, key, x, y, w, h, 1f); }

    /** alphaFactor: 設定の不透明度にさらに掛ける(0〜1)。低体力の脈動に使う。 */
    static void spr(GuiGraphicsExtractor g, String key, int x, int y, int w, int h, float alphaFactor) {
        SkinManager.Sprite s = SkinManager.sprite(key);
        if (s != null) Draw.blit(g, s.id(), x, y, w, h, s.w(), s.h(), s.w(), s.h(), Draw.alpha(Math.round(HudConfig.get().hudAlphaPercent * alphaFactor)));
    }

    private static void hotbar(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        Player p = mc.player;
        int left = g.guiWidth() / 2 - 91, top = g.guiHeight() - 22;
        spr(g, SkinManager.hotbarKey(), left, top, 182, 22);
        int sel = p.getInventory().getSelectedSlot();
        spr(g, "selection", left - 1 + sel * 20, top - 1, 24, 24);
        for (int i = 0; i < 9; i++) item(g, mc, p.getInventory().getItem(i), left + 3 + i * 20, top + 3);

        ItemStack off = p.getOffhandItem();
        if (!off.isEmpty()) {
            int ox = p.getMainArm() == HumanoidArm.RIGHT ? left - 26 : left + 182 + 10;
            g.fill(ox - 3, top, ox + 19, top + 22, 0x99000000);
            item(g, mc, off, ox, top + 3);
        }
    }

    private static void item(GuiGraphicsExtractor g, Minecraft mc, ItemStack s, int x, int y) {
        if (s.isEmpty()) return;
        g.item(s, x, y);
        g.itemDecorations(mc.font, s, x, y);
    }

    /** 経験値バー/ジャンプバー。prog は 0〜1。 */
    private static void bar(GuiGraphicsExtractor g, float prog) {
        int left = g.guiWidth() / 2 - 91, y = g.guiHeight() - 29;
        spr(g, "xp_bg", left, y, 182, 5);
        prog = Math.max(0f, Math.min(1f, prog));
        int w = (int) (182 * prog);
        SkinManager.Sprite f = SkinManager.sprite("xp_fill");
        if (f != null && w > 0) {
            int rw = Math.max(1, (int) (f.w() * prog));
            Draw.blit(g, f.id(), left, y, w, 5, rw, f.h(), f.w(), f.h(), Draw.alpha(HudConfig.get().hudAlphaPercent));
        }
    }

    /** 経験値のレベル数字(バニラと同じ位置・同じ黄緑に黒い縁取り)。 */
    private static void level(GuiGraphicsExtractor g, Minecraft mc) {
        String s = String.valueOf(mc.player.experienceLevel);
        int x = (g.guiWidth() - mc.font.width(s)) / 2, y = g.guiHeight() - 35;
        for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) if (dx != 0 || dy != 0) g.text(mc.font, s, x + dx, y + dy, 0xFF000000, false);
        g.text(mc.font, s, x, y, 0xFF80FF20, false);
    }

    // ---- 騎乗中のジャンプバー(クラス名・メソッド名は版で変わりうるのでリフレクション。取れなければバニラのまま) ----
    private static boolean jumpInit = false;
    private static Class<?> jumpableClass;
    private static Method jumpableVehicle;   // LocalPlayer#jumpableVehicle() (あれば、乗り物がジャンプ可能かの判定に使う)
    private static Method jumpScale;         // LocalPlayer#getJumpRidingScale()
    private static java.lang.reflect.Field jumpScaleField;

    private static void initJump(Player p) {
        jumpInit = true;
        try { jumpableClass = Class.forName("net.minecraft.world.entity.PlayerRideableJumping"); } catch (Throwable t) { jumpableClass = null; }
        for (Class<?> c = p.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            if (jumpScale == null) {
                try { jumpScale = c.getDeclaredMethod("getJumpRidingScale"); jumpScale.setAccessible(true); } catch (Throwable ignored) { }
            }
            if (jumpableVehicle == null) {
                try { jumpableVehicle = c.getDeclaredMethod("jumpableVehicle"); jumpableVehicle.setAccessible(true); } catch (Throwable ignored) { }
            }
            if (jumpScale == null && jumpScaleField == null) {
                try { jumpScaleField = c.getDeclaredField("jumpRidingScale"); jumpScaleField.setAccessible(true); } catch (Throwable ignored) { }
            }
        }
        AnimatedHudClient.LOGGER.info("Jump bar support: interface={}, jumpableVehicle()={}, getJumpRidingScale()={}, field={}",
            jumpableClass != null, jumpableVehicle != null, jumpScale != null, jumpScaleField != null);
    }

    /** ジャンプできる乗り物に乗っていればその溜め具合(0〜1)、そうでなければ -1。 */
    private static float jumpCharge(Player p) {
        try {
            if (!jumpInit) initJump(p);
            Object v = p.getVehicle();
            if (v == null) return -1f;
            boolean jumpable;
            if (jumpableClass != null) jumpable = jumpableClass.isInstance(v);
            else if (jumpableVehicle != null) jumpable = jumpableVehicle.invoke(p) != null;
            else return -1f;
            if (!jumpable) return -1f;
            if (jumpScale != null) return ((Number) jumpScale.invoke(p)).floatValue();
            if (jumpScaleField != null) return jumpScaleField.getFloat(p);
            return 0f; // 溜め具合が取れなくても、ジャンプ可能な乗り物なら空のバーを同じ絵で出す
        } catch (Throwable t) {
            return -1f;
        }
    }

    // ---- 体力 ----
    private static final String[] STATE = {"full", "half", "empty"};
    private static final String[] VARIANT = {"", "poison", "wither", "frozen"};
    private static final String[][] HEALTH_KEY = new String[4][3];
    private static final String[] FLASH_KEY = {"health_flash_full", "health_flash_half", "health_flash_empty"};
    static {
        for (int v = 0; v < 4; v++) for (int st = 0; st < 3; st++)
            HEALTH_KEY[v][st] = (v == 0 || st == 2) ? "health_" + STATE[st] : "health_" + VARIANT[v] + "_" + STATE[st];
    }
    private static float prevHealth = -1f;
    private static long blinkUntil = 0;

    private static int heartRows(Player p) {
        int count = Math.max(1, (int) Math.ceil(p.getMaxHealth() / 2.0)) + (int) Math.ceil(p.getAbsorptionAmount() / 2.0);
        return (count + 9) / 10;
    }

    private static void health(GuiGraphicsExtractor g) {
        Player p = Minecraft.getInstance().player;
        HudConfig c = HudConfig.get();
        long now = System.currentTimeMillis();
        float hpF = p.getHealth();
        if (prevHealth >= 0f && hpF < prevHealth - 0.01f) blinkUntil = now + 700; // ダメージを受けた: ハートをしばらく点滅
        prevHealth = hpF;
        boolean flash = now < blinkUntil && (now / 110) % 2 == 0;

        int hp = (int) Math.ceil(hpF);
        int max = (int) Math.ceil(p.getMaxHealth());
        int count = Math.max(1, (int) Math.ceil(max / 2.0));
        int abs = (int) Math.ceil(p.getAbsorptionAmount());       // 吸収ハート(金色)は、体力の最大数のあとに続く
        int absCount = (int) Math.ceil(abs / 2.0);
        int rows = (count + absCount + 9) / 10;
        int rowH = Math.max(10 - (rows - 2), 3);
        int left = g.guiWidth() / 2 - 91, base = g.guiHeight() - 39;

        // 状態異常(衰弱 > 中毒 > 凍結 の順でバニラと同じ)
        int variant = p.hasEffect(MobEffects.WITHER) ? 2 : p.hasEffect(MobEffects.POISON) ? 1 : p.isFullyFrozen() ? 3 : 0;
        // 低体力の警告: 3ハート以下で、脈打つ(薄くなったり濃くなったり)+ 小さく震える
        boolean low = c.lowHealthWarning && hp > 0 && hp <= 6;
        float pulse = low ? 0.45f + 0.55f * (0.5f + 0.5f * (float) Math.sin(now / 1000.0 * 2 * Math.PI * 1.3)) : 1f;

        for (int i = 0; i < count + absCount; i++) {
            int x = left + (i % 10) * 8, y = base - (i / 10) * rowH;
            if (low && i < count) y += Math.round((float) Math.sin(now / 55.0 + i * 1.9));
            String k;
            if (i >= count) {
                int j = i - count;
                k = abs >= (j + 1) * 2 ? "health_abs_full" : "health_abs_half";
            } else {
                int st = hp >= (i + 1) * 2 ? 0 : hp == i * 2 + 1 ? 1 : 2;
                k = flash ? FLASH_KEY[st] : HEALTH_KEY[variant][st];
            }
            spr(g, k, x, y, 9, 9, pulse);
        }
    }

    /** 乗り物の体力。バニラと同じ並び(右端から左へ10個ずつ、行は上へ)で、最大30ハート。 */
    private static void mountHealth(GuiGraphicsExtractor g) {
        Player p = Minecraft.getInstance().player;
        if (!(p.getVehicle() instanceof LivingEntity v)) return;
        int hearts = Math.min(30, (int) (v.getMaxHealth() + 0.5f) / 2);
        if (hearts <= 0) return;
        int hp = (int) Math.ceil(v.getHealth());
        int right = g.guiWidth() / 2 + 91, base = g.guiHeight() - 39;
        for (int i = 0; i < hearts; i++) {
            int x = right - (i % 10) * 8 - 9, y = base - (i / 10) * 10;
            String k = 2 * i + 1 < hp ? "health_mount_full" : 2 * i + 1 == hp ? "health_mount_half" : "health_empty";
            spr(g, k, x, y, 9, 9);
        }
    }

    private static void armor(GuiGraphicsExtractor g) {
        Player p = Minecraft.getInstance().player;
        int a = p.getArmorValue();
        if (a <= 0) return;
        int rows = heartRows(p);
        int rowH = Math.max(10 - (rows - 2), 3);
        int left = g.guiWidth() / 2 - 91, y = g.guiHeight() - 39 - (rows - 1) * rowH - 10;
        for (int i = 0; i < 10; i++) {
            String k = a >= (i + 1) * 2 ? "armor_full" : a == i * 2 + 1 ? "armor_half" : "armor_empty";
            spr(g, k, left + i * 8, y, 9, 9);
        }
    }

    private static void food(GuiGraphicsExtractor g) {
        Player p = Minecraft.getInstance().player;
        int f = p.getFoodData().getFoodLevel();
        int right = g.guiWidth() / 2 + 91 - 9, y = g.guiHeight() - 39;
        boolean fromLeft = HudConfig.get().foodDrainFromLeft; // true=バニラ(右から満ちて、空は左側から増える)
        for (int i = 0; i < 10; i++) {
            String half = fromLeft ? "food_half_r" : "food_half";
            String k = f >= (i + 1) * 2 ? "food_full" : f == i * 2 + 1 ? half : "food_empty";
            spr(g, k, fromLeft ? right - i * 8 : right - 9 * 8 + i * 8, y, 9, 9);
        }
    }

    private static void air(GuiGraphicsExtractor g) {
        Player p = Minecraft.getInstance().player;
        int max = p.getMaxAirSupply(), air = p.getAirSupply();
        if (!p.isEyeInFluid(net.minecraft.tags.FluidTags.WATER) && air >= max) return;
        int full = (int) Math.ceil(Math.max(0, air) * 10.0 / max);
        int right = g.guiWidth() / 2 + 91 - 9, y = g.guiHeight() - 49;
        for (int i = 0; i < 10; i++) spr(g, i < full ? "air_full" : "air_empty", right - i * 8, y, 9, 9);
    }
}
