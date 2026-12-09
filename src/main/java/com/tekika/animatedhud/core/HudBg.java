package com.tekika.animatedhud.core;

/**
 * 「カスタム」テーマのHUD背景画像(GIFならアニメーション)とその配置。
 * x/y はホットバー上のピクセル(GUIピクセル)単位、scalePercent は「枠を覆う大きさ」を100%とした拡大率。
 */
public record HudBg(AnimatedImage image, int x, int y, int scalePercent) {}
