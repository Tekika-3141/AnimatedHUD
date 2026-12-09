package com.tekika.animatedhud;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.Optional;

/**
 * ゲーム本体(とリソースパック)のテクスチャを実行時に読む。マイクラ系テーマはこれで「本物のテクスチャ」を使う。
 * Mojangの素材をMODに同梱しないための方式。読めなければnull(その場合は手続き生成の絵にフォールバック)。
 * path は "textures/block/stone.png" のような形。
 */
final class GameTextures {
    private GameTextures() {}

    static BufferedImage load(String path) {
        try {
            Optional<Resource> r = Minecraft.getInstance().getResourceManager().getResource(Identifier.fromNamespaceAndPath("minecraft", path));
            if (r.isEmpty()) return null;
            try (InputStream in = r.get().open()) {
                return ImageIO.read(in);
            }
        } catch (Throwable t) {
            return null;
        }
    }
}
