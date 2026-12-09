package com.tekika.animatedhud;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * 【バージョン依存ポイント①】BufferedImage -> Minecraftテクスチャ。
 * NativeImageのピクセル設定APIは版ごとに変わるので、PNGに通して NativeImage.read() で読む(安定API)。
 * DynamicTextureのコンストラクタ(ラベル有無)が合わなければここだけ直す。
 */
final class McTextures {
    private McTextures() {}

    static Identifier register(String path, BufferedImage img) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ImageIO.write(img, "png", bos);
        NativeImage ni = NativeImage.read(new ByteArrayInputStream(bos.toByteArray()));
        Identifier id = Identifier.fromNamespaceAndPath(AnimatedHudClient.MOD_ID, path);
        DynamicTexture tex = new DynamicTexture(() -> id.toString(), ni); // 古い版: new DynamicTexture(ni)
        Minecraft.getInstance().getTextureManager().register(id, tex);
        return id;
    }

    static void release(Identifier id) {
        Minecraft.getInstance().getTextureManager().release(id);
    }
}
