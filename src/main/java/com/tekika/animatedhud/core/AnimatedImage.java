package com.tekika.animatedhud.core;

import java.awt.image.BufferedImage;
import java.util.List;

/** 静止画もGIFも同じ型で扱う。静止画は1フレームのAnimatedImage。MC非依存。 */
public final class AnimatedImage {
    public final List<BufferedImage> frames;
    public final int[] delaysMs;
    public final int totalMs;
    public final int width;
    public final int height;

    public AnimatedImage(List<BufferedImage> frames, int[] delaysMs) {
        if (frames.isEmpty()) throw new IllegalArgumentException("no frames");
        this.frames = frames;
        this.delaysMs = delaysMs;
        int t = 0;
        for (int d : delaysMs) t += d;
        this.totalMs = Math.max(1, t);
        this.width = frames.get(0).getWidth();
        this.height = frames.get(0).getHeight();
    }

    public boolean isAnimated() { return frames.size() > 1; }

    /** speed: 1.0 = 元の速さ、2.0 = 2倍速、0.5 = 半分。 */
    public int frameIndexAt(long nowMs, double speed) {
        return indexAt(delaysMs, totalMs, nowMs, speed);
    }

    /** フレーム画像を手放した後でも使えるよう静的版も用意。 */
    public static int indexAt(int[] delaysMs, int totalMs, long nowMs, double speed) {
        if (delaysMs.length <= 1 || speed <= 0) return 0;
        long t = (long) (nowMs * speed) % totalMs;
        int acc = 0;
        for (int i = 0; i < delaysMs.length; i++) {
            acc += delaysMs[i];
            if (t < acc) return i;
        }
        return delaysMs.length - 1;
    }
}
