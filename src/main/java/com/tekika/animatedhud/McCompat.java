package com.tekika.animatedhud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

import java.nio.file.Path;

/** 【バージョン依存ポイント⑥】26.2以降は画面操作が Minecraft.gui に移動(gui.screen() / gui.setScreen())。 */
final class McCompat {
    private McCompat() {}

    static Screen screen(Minecraft mc) { return mc.gui.screen(); }

    static void show(Minecraft mc, Screen s) { mc.gui.setScreen(s); }

    /** Util(パッケージが版で変わる)に頼らず、OSのファイラーで開く。 */
    static void openFolder(Path dir) {
        try {
            java.nio.file.Files.createDirectories(dir);
            String os = System.getProperty("os.name", "").toLowerCase();
            String[] cmd = os.contains("win") ? new String[]{"explorer", dir.toString()}
                : os.contains("mac") ? new String[]{"open", dir.toString()}
                : new String[]{"xdg-open", dir.toString()};
            new ProcessBuilder(cmd).start();
        } catch (Exception e) {
            AnimatedHudClient.LOGGER.warn("cannot open folder {}", dir, e);
        }
    }

    /** 実時間(ミリ秒)。GIFのコマ選択用。 */
    static long millis() { return System.nanoTime() / 1_000_000L; }
}
