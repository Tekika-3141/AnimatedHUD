package com.tekika.animatedhud;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AnimatedHudClient implements ClientModInitializer {
    public static final String MOD_ID = "animatedhud";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static boolean openRequested = false;

    @Override
    public void onInitializeClient() {
        HudConfig.load();
        HudRenderer.register();
        OpenConfigKey.register();

        // チャット画面が閉じた後に設定画面を開く(コマンド実行直後にsetScreenすると消されるため)
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (OpenConfigKey.consumeClick()) { // 設定画面を開くキー
                if (McCompat.screen(mc) == null) McCompat.show(mc, new ConfigScreen(null));
            }
            if (openRequested && McCompat.screen(mc) == null) {
                openRequested = false;
                McCompat.show(mc, new ConfigScreen(null));
            }
        });

        // 【バージョン依存ポイント⑤】ClientCommandRegistrationCallback のラムダ引数/パッケージ
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(LiteralArgumentBuilder.<FabricClientCommandSource>literal("animatedhud")
                .executes(ctx -> { openRequested = true; return 1; })
                .then(LiteralArgumentBuilder.<FabricClientCommandSource>literal("reload")
                    .executes(ctx -> {
                        Minecraft.getInstance().execute(() -> { HudConfig.load(); SkinManager.rebuildAll(); });
                        return 1;
                    }))));
        LOGGER.info("Animated HUD loaded. Images folder: {}", HudConfig.imagesDir());
    }
}
