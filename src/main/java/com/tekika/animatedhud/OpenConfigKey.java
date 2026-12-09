package com.tekika.animatedhud;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * 設定画面を開くキー(初期値は ; 。オプション > コントロール > キー設定 から変更できる)。
 * 【バージョン依存ポイント⑦】KeyMapping のコンストラクタは版で引数が変わる(26.3のSDL3移行で InputConstants.Type も変わった)ため、
 * コンストラクタは引数の型を見て実行時に組み立てる。失敗してもMOD全体は動く(キーが登録されないだけ)。
 */
final class OpenConfigKey {
    private OpenConfigKey() {}

    private static KeyMapping key;

    static void register() {
        try {
            KeyMapping.Category cat = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(AnimatedHudClient.MOD_ID, "main"));
            KeyMapping km = create("key.animatedhud.open_config", defaultKeyCode(), cat);
            if (km != null) key = KeyMappingHelper.registerKeyMapping(km);
            else AnimatedHudClient.LOGGER.warn("Open-settings key was not registered (no matching KeyMapping constructor)");
        } catch (Throwable t) {
            AnimatedHudClient.LOGGER.warn("Open-settings key was not registered", t);
        }
    }

    /** 押された回数ぶん true を返す(while で使う)。 */
    static boolean consumeClick() { return key != null && key.consumeClick(); }

    /** 既定のキー: ; (セミコロン)。定数名は実行時に探し、無ければGLFWの値 59。 */
    private static int defaultKeyCode() {
        try {
            return InputConstants.class.getField("KEY_SEMICOLON").getInt(null);
        } catch (Throwable t) {
            return 59;
        }
    }

    private static KeyMapping create(String name, int code, KeyMapping.Category cat) throws Exception {
        for (Constructor<?> c : KeyMapping.class.getConstructors()) {
            Class<?>[] p = c.getParameterTypes();
            if (p.length < 3 || p[0] != String.class || p[p.length - 1] != KeyMapping.Category.class) continue;
            Object[] args = new Object[p.length];
            args[0] = name;
            args[p.length - 1] = cat;
            boolean ok = true;
            for (int i = 1; i < p.length - 1; i++) {
                if (p[i] == int.class) args[i] = code;
                else {
                    args[i] = keyboardType(p[i]);
                    if (args[i] == null) ok = false;
                }
            }
            if (ok) return (KeyMapping) c.newInstance(args);
        }
        return null;
    }

    /** InputConstants.Type のキーボード用の値(名前が版で KEYSYM / KEY / KEYBOARD と変わるので探す)。 */
    private static Object keyboardType(Class<?> type) throws Exception {
        String[] names = {"KEYBOARD", "KEY", "KEYSYM"};
        if (type.isEnum()) {
            for (String n : names) for (Object o : type.getEnumConstants()) if (((Enum<?>) o).name().equals(n)) return o;
            return null;
        }
        for (String n : names) {
            try {
                Field f = type.getField(n);
                if (type.isAssignableFrom(f.getType())) return f.get(null);
            } catch (NoSuchFieldException ignored) { }
        }
        return null;
    }
}
