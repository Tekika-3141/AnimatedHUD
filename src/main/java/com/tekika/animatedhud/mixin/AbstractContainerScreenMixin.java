package com.tekika.animatedhud.mixin;

import com.tekika.animatedhud.ContainerArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 【バージョン依存ポイント④ ─ 一番壊れやすい所】
 * AbstractContainerScreen#extractContents の中で、super(Screen#extractRenderState = ウィジェット)の描画直後・
 * スロット/アイテム描画直前に画像を差し込む。26.3のバイトコード(dumpAcs)で確認済みの構造。
 * もし target が合わず起動時にMixinエラーになったら、ここの target 文字列だけ直せばよい。
 */
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {
    @Shadow protected int leftPos;
    @Shadow protected int topPos;
    @Shadow protected int imageWidth;
    @Shadow protected int imageHeight;

    @Inject(
        method = "extractContents", // 26.3: ここで super(背景+ウィジェット)→ラベル→スロット→アイテムの順に描く
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/Screen;extractRenderState",
            shift = At.Shift.AFTER
        ),
        require = 0 // 差し込み先が見つからなくても起動はさせる(その場合は背景画像だけ出ない)
    )
    private void animatedhud$drawArt(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        ContainerArt.draw((AbstractContainerScreen<?>) (Object) this, graphics, leftPos, topPos, imageWidth, imageHeight);
    }
}
