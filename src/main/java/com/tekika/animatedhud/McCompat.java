package com.tekika.animatedhud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** 【バージョン依存ポイント⑥】26.2以降は画面操作が Minecraft.gui に移動(gui.screen() / gui.setScreen())。 */
final class McCompat {
    private McCompat() {}

    static Screen screen(Minecraft mc) { return mc.gui.screen(); }

    static void show(Minecraft mc, Screen s) { mc.gui.setScreen(s); }

    /** OS標準のファイラーを起動してフォルダーを開く。失敗は呼び出し側に通知する。 */
    static void openFolder(Path dir) throws IOException {
        Files.createDirectories(dir);
        String os = System.getProperty("os.name", "").toLowerCase();
        String[] cmd;
        if (os.contains("win")) {
            String windowsDir = System.getenv("WINDIR");
            String explorer = windowsDir == null || windowsDir.isBlank()
                ? "explorer.exe"
                : Path.of(windowsDir, "explorer.exe").toString();
            cmd = new String[]{explorer, dir.toAbsolutePath().toString()};
        } else if (os.contains("mac")) {
            cmd = new String[]{"open", dir.toAbsolutePath().toString()};
        } else {
            cmd = new String[]{"xdg-open", dir.toAbsolutePath().toString()};
        }
        new ProcessBuilder(cmd).start();
    }

    /** 実時間(ミリ秒)。GIFのコマ選択用。 */
    static long millis() { return System.nanoTime() / 1_000_000L; }
}
