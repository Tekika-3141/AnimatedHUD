import com.tekika.animatedhud.core.*;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Map;

/**
 * MODのアイコン(Mod Menuなどに出る正方形の画像)を作る。MC不要・Mojangの素材は使わない。
 *   javac -d out src/main/java/com/tekika/animatedhud/core/*.java tools/IconMaker.java
 *   java -cp out IconMaker src/main/resources/assets/animatedhud/icon.png 128
 *   java -cp out IconMaker docs/icon_512.png 512      (配布ページ用の大きい版)
 */
public class IconMaker {
    public static void main(String[] a) throws Exception {
        String out = a.length > 0 ? a[0] : "icon.png";
        int size = a.length > 1 ? Integer.parseInt(a[1]) : 128;
        double k = size / 128.0;
        BufferedImage im = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = im.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.scale(k, k);

        // 背景: 角丸の正方形(濃い紫のグラデーション)
        RoundRectangle2D.Double bg = new RoundRectangle2D.Double(0, 0, 128, 128, 28, 28);
        g.setPaint(new GradientPaint(0, 0, new Color(0x5B3A8A), 128, 128, new Color(0x2A1740)));
        g.fill(bg);

        // ハートだけ: このMODのHUDと同じ絵(Sakura Moon の体力アイコン)をドットのまま拡大
        Map<String, BufferedImage> baked = PresetBaker.bake(Themes.byId("sakura_moon"), Styles.ALL.get(0), null, null, null, null);
        BufferedImage heart = baked.get("health_full");
        int hs = 88;
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(heart, (128 - hs) / 2, (128 - hs) / 2, hs, hs, null);
        g.dispose();
        ImageIO.write(im, "png", new File(out));
        System.out.println("wrote " + out + " " + size + "x" + size);
    }

    static BufferedImage tintShadow(BufferedImage src) {
        BufferedImage o = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < src.getHeight(); y++) for (int x = 0; x < src.getWidth(); x++)
            if ((src.getRGB(x, y) >>> 24) > 0) o.setRGB(x, y, 0x55300040);
        return o;
    }

    /** 半径 r のしゃぼん玉。中心は透け、縁に虹色の膜、左上に三日月の映り込み。selected なら白い輪を足す。 */
    static void bubble(Graphics2D g, double cx, double cy, double r, boolean selected) {
        double d = r * 2, x = cx - r, y = cy - r;
        g.setPaint(new RadialGradientPaint(new Point2D.Double(cx, cy), (float) r, new float[]{0f, 0.6f, 0.85f, 1f},
            new Color[]{new Color(170, 130, 230, 120), new Color(140, 100, 205, 140), new Color(255, 190, 235, 150), new Color(255, 225, 245, 230)}));
        g.fill(new Ellipse2D.Double(x, y, d, d));
        int[] film = {0xFF8AD8, 0x8AE8FF, 0xFFF08A, 0xA8FF9A};
        g.setStroke(new BasicStroke(1.8f));
        for (int i = 0; i < 24; i++) {
            double pos = i / 24.0 * film.length;
            int i0 = (int) pos % film.length;
            float f = (float) (pos - Math.floor(pos));
            Color c0 = new Color(film[i0]), c1 = new Color(film[(i0 + 1) % film.length]);
            Color c = new Color((int) (c0.getRed() * (1 - f) + c1.getRed() * f), (int) (c0.getGreen() * (1 - f) + c1.getGreen() * f), (int) (c0.getBlue() * (1 - f) + c1.getBlue() * f), 170);
            g.setColor(c);
            g.draw(new Arc2D.Double(x + 1.6, y + 1.6, d - 3.2, d - 3.2, i * 15 - 1, 17, Arc2D.OPEN));
        }
        g.setStroke(new BasicStroke(0.8f));
        g.setColor(new Color(255, 255, 255, 210));
        g.draw(new Ellipse2D.Double(x + 0.4, y + 0.4, d - 0.8, d - 0.8));
        Area moon = new Area(new Ellipse2D.Double(x + 2.4, y + 2.4, d - 4.8, d - 4.8));
        moon.subtract(new Area(new Ellipse2D.Double(x + 4.4, y + 4.8, d - 6.4, d - 6.6)));
        moon.intersect(new Area(new Rectangle2D.Double(x, y, d * 0.62, d * 0.62)));
        g.setColor(new Color(255, 255, 255, 240));
        g.fill(moon);
        g.fill(new Ellipse2D.Double(x + 2.0, y + d * 0.55, 1.6, 1.6));
        if (selected) {
            g.setStroke(new BasicStroke(2.2f));
            g.setColor(new Color(255, 255, 255, 235));
            g.draw(new Ellipse2D.Double(x - 2.2, y - 2.2, d + 4.4, d + 4.4));
        }
    }

    /** 4方向のきらめき(中心が太く先が細い星)。 */
    static void sparkle(Graphics2D g, double cx, double cy, double r) {
        Path2D.Double p = new Path2D.Double();
        double w = r * 0.22;
        p.moveTo(cx, cy - r); p.quadTo(cx + w, cy - w, cx + r, cy); p.quadTo(cx + w, cy + w, cx, cy + r);
        p.quadTo(cx - w, cy + w, cx - r, cy); p.quadTo(cx - w, cy - w, cx, cy - r);
        g.setColor(new Color(255, 255, 255, 235));
        g.fill(p);
        g.setColor(new Color(255, 255, 255, 70));
        g.fill(new Ellipse2D.Double(cx - r * 0.9, cy - r * 0.9, r * 1.8, r * 1.8));
    }
}
