package com.tekika.animatedhud;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/**
 * Mod Menu から設定画面を開くためのエントリポイント(fabric.mod.json の "modmenu")。
 * Mod Menu の型を参照するのはこのクラスだけ。Mod Menu が無い環境ではこのクラスは読み込まれない。
 * Mod Menu の「設定」ボタンは、parent(Mod Menu の画面)付きで ConfigScreen を開く。
 */
public final class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return ConfigScreen::new;
    }
}
