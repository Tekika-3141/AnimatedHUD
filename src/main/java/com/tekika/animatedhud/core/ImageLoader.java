package com.tekika.animatedhud.core;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.metadata.IIOMetadataNode;
import javax.imageio.stream.ImageInputStream;
import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** png / jpg / bmp / gif(アニメ対応) を読む。webpはImageIOのwebpプラグインがあれば読める。 */
public final class ImageLoader {
    private ImageLoader() {}

    public static AnimatedImage load(Path path) throws IOException {
        if (!java.nio.file.Files.isRegularFile(path)) throw new IOException("file not found: " + path.getFileName());
        try (ImageInputStream in = ImageIO.createImageInputStream(path.toFile())) {
            if (in == null) throw new IOException("cannot open " + path);
            Iterator<ImageReader> it = ImageIO.getImageReaders(in);
            if (!it.hasNext()) throw new IOException("unsupported format: " + path.getFileName());
            ImageReader r = it.next();
            try {
                r.setInput(in, false);
                if ("gif".equalsIgnoreCase(r.getFormatName())) return loadGif(r);
                BufferedImage img = r.read(0);
                return new AnimatedImage(List.of(toArgb(img)), new int[]{100});
            } finally {
                r.dispose();
            }
        }
    }

    private static BufferedImage toArgb(BufferedImage src) {
        if (src.getType() == BufferedImage.TYPE_INT_ARGB) return src;
        BufferedImage o = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = o.createGraphics();
        g.drawImage(src, 0, 0, null);
        g.dispose();
        return o;
    }

    private static AnimatedImage loadGif(ImageReader r) throws IOException {
        int n = r.getNumImages(true);
        int w = 0, h = 0;
        IIOMetadata sm = r.getStreamMetadata();
        if (sm != null) {
            IIOMetadataNode root = (IIOMetadataNode) sm.getAsTree("javax_imageio_gif_stream_1.0");
            IIOMetadataNode lsd = child(root, "LogicalScreenDescriptor");
            if (lsd != null) {
                w = Integer.parseInt(lsd.getAttribute("logicalScreenWidth"));
                h = Integer.parseInt(lsd.getAttribute("logicalScreenHeight"));
            }
        }
        BufferedImage first = r.read(0);
        if (w <= 0 || h <= 0) { w = first.getWidth(); h = first.getHeight(); }

        BufferedImage canvas = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        List<BufferedImage> frames = new ArrayList<>();
        int[] delays = new int[n];
        for (int i = 0; i < n; i++) {
            BufferedImage fr = i == 0 ? first : r.read(i);
            IIOMetadataNode root = (IIOMetadataNode) r.getImageMetadata(i).getAsTree("javax_imageio_gif_image_1.0");
            IIOMetadataNode desc = child(root, "ImageDescriptor");
            IIOMetadataNode gce = child(root, "GraphicControlExtension");
            int left = desc == null ? 0 : Integer.parseInt(desc.getAttribute("imageLeftPosition"));
            int top = desc == null ? 0 : Integer.parseInt(desc.getAttribute("imageTopPosition"));
            String disposal = gce == null ? "none" : gce.getAttribute("disposalMethod");
            int delayCs = gce == null ? 10 : Integer.parseInt(gce.getAttribute("delayTime"));
            delays[i] = delayCs <= 1 ? 100 : delayCs * 10; // ブラウザと同じ扱い

            BufferedImage snapshot = null;
            if ("restoreToPrevious".equals(disposal)) snapshot = copy(canvas);

            Graphics2D g = canvas.createGraphics();
            g.setComposite(AlphaComposite.SrcOver);
            g.drawImage(fr, left, top, null);
            g.dispose();
            frames.add(copy(canvas));

            if ("restoreToBackgroundColor".equals(disposal)) {
                Graphics2D c = canvas.createGraphics();
                c.setComposite(AlphaComposite.Clear);
                c.fillRect(left, top, fr.getWidth(), fr.getHeight());
                c.dispose();
            } else if (snapshot != null) {
                canvas = snapshot;
            }
        }
        return new AnimatedImage(frames, delays);
    }

    private static BufferedImage copy(BufferedImage s) {
        BufferedImage o = new BufferedImage(s.getWidth(), s.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = o.createGraphics();
        g.setComposite(AlphaComposite.Src);
        g.drawImage(s, 0, 0, null);
        g.dispose();
        return o;
    }

    private static IIOMetadataNode child(IIOMetadataNode parent, String name) {
        for (int i = 0; i < parent.getLength(); i++) {
            if (parent.item(i).getNodeName().equalsIgnoreCase(name)) return (IIOMetadataNode) parent.item(i);
        }
        return null;
    }
}
