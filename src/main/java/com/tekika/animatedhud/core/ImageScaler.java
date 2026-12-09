package com.tekika.animatedhud.core;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/** 大きなGIFでVRAMを食い潰さないよう、メモリ予算に収まるまで縮小する。 */
public final class ImageScaler {
    private ImageScaler() {}

    public static AnimatedImage fitToBudget(AnimatedImage src, long maxBytes, int maxSide) {
        double s = Math.min(1.0, (double) maxSide / Math.max(src.width, src.height));
        double bytes = (double) src.width * src.height * 4 * src.frames.size() * s * s;
        if (bytes > maxBytes) s *= Math.sqrt(maxBytes / bytes);
        if (s >= 0.999) return src;
        int nw = Math.max(1, (int) Math.round(src.width * s)), nh = Math.max(1, (int) Math.round(src.height * s));
        List<BufferedImage> out = new ArrayList<>(src.frames.size());
        for (BufferedImage f : src.frames) out.add(scale(f, nw, nh));
        return new AnimatedImage(out, src.delaysMs);
    }

    /** コマ数が多すぎるGIFを、等間隔に間引いて maxFrames 以内にする(間引いたコマの待ち時間は足す)。 */
    public static AnimatedImage limitFrames(AnimatedImage src, int maxFrames) {
        int n = src.frames.size();
        if (n <= maxFrames) return src;
        int step = (int) Math.ceil(n / (double) maxFrames);
        List<BufferedImage> frames = new ArrayList<>();
        List<Integer> delays = new ArrayList<>();
        for (int i = 0; i < n; i += step) {
            int d = 0;
            for (int k = i; k < Math.min(n, i + step); k++) d += src.delaysMs[k];
            frames.add(src.frames.get(i));
            delays.add(d);
        }
        int[] dl = new int[delays.size()];
        for (int i = 0; i < dl.length; i++) dl[i] = delays.get(i);
        return new AnimatedImage(frames, dl);
    }

    public static BufferedImage scale(BufferedImage src, int w, int h) {
        BufferedImage o = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = o.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();
        return o;
    }
}
