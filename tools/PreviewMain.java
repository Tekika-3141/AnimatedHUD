import com.tekika.animatedhud.core.*;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.List;

/** MCなしでテーマ/スタイル/アイコンを並べたプレビューを作る。
 *  java tools/PreviewMain.java themes out.png [style]   : 全テーマ(指定スタイル、既定glass)
 *  java tools/PreviewMain.java styles out.png [theme]   : 全スタイル(指定テーマ、既定sakura_moon)
 *  java tools/PreviewMain.java custom out.png [style]   : カスタムテーマの色相違い
 *  java tools/PreviewMain.java icons out.png            : 全アイコン形状(empty/half/full) */
public class PreviewMain {
    static final int S = PresetBaker.S;

    public static void main(String[] a) throws Exception {
        // 開発用: -Dmc.textures=<assets/minecraft のフォルダ> を渡すと、マイクラ系テーマにゲーム本体のテクスチャを使う(確認用。MODには同梱しない)
        String texDir = System.getProperty("mc.textures");
        if (texDir != null) {
            java.nio.file.Path root = java.nio.file.Path.of(texDir);
            Motifs.setProvider(path -> {
                try { java.io.File f = root.resolve(path).toFile(); return f.exists() ? javax.imageio.ImageIO.read(f) : null; }
                catch (Exception e) { return null; }
            });
        }
        String mode = a[0];
        BufferedImage sheet;
        if (mode.equals("icons")) sheet = icons();
        else if (mode.equals("custom")) { // カスタムテーマ: 色相を30度ずつ(彩度・明るさ・ずれは既定)
            Style s = Styles.byId(a.length > 2 ? a[2] : "glass");
            List<Object[]> cells = new ArrayList<>();
            for (int h = 0; h < 360; h += 30) {
                CustomTheme.set(h, CustomTheme.sat, CustomTheme.val, CustomTheme.shift);
                cells.add(new Object[]{"Custom hue " + h + " / " + s.name(), CustomTheme.build(), s});
            }
            sheet = grid(cells, 2);
        } else if (mode.equals("motifs")) { // マイクラモチーフだけ
            List<Object[]> cells = new ArrayList<>();
            for (Theme t : Themes.ALL) if (t.isMotif()) cells.add(new Object[]{t.name(), t, Styles.ALL.get(0)});
            sheet = grid(cells, 2);
        } else if (mode.equals("styles")) {
            Theme t = Themes.byId(a.length > 2 ? a[2] : "sakura_moon");
            List<Object[]> cells = new ArrayList<>();
            for (Style s : Styles.ALL) cells.add(new Object[]{t.name() + " / " + s.name(), t, s});
            sheet = grid(cells, 2);
        } else {
            Style s = Styles.byId(a.length > 2 ? a[2] : "glass");
            List<Object[]> cells = new ArrayList<>();
            for (Theme t : Themes.ALL) cells.add(new Object[]{t.name() + " / " + s.name(), t, s});
            sheet = grid(cells, 2);
        }
        ImageIO.write(sheet, "png", new File(a[1]));
        System.out.println("wrote " + a[1] + " " + sheet.getWidth() + "x" + sheet.getHeight());
    }

    static BufferedImage grid(List<Object[]> cells, int cols) {
        int cellW = 182 * S + 40, cellH = 62 * S + 30;
        int rows = (cells.size() + cols - 1) / cols;
        BufferedImage sheet = new BufferedImage(cols * cellW, rows * cellH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = sheet.createGraphics();
        g.setColor(new Color(0x7FA6D6)); g.fillRect(0, 0, sheet.getWidth(), sheet.getHeight());
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        for (int i = 0; i < cells.size(); i++) {
            Object[] c = cells.get(i);
            int ox = (i % cols) * cellW + 20, oy = (i / cols) * cellH + 24;
            g.setColor(Color.WHITE); g.setFont(new Font("SansSerif", Font.BOLD, 16)); g.drawString((String) c[0], ox, oy - 6);
            Map<String, BufferedImage> s = PresetBaker.bake((Theme) c[1], (Style) c[2], null, null, null, null);
            for (int k = 0; k < 10; k++) {
                g.drawImage(s.get(k < 7 ? "armor_full" : k == 7 ? "armor_half" : "armor_empty"), ox + k * 8 * S, oy, null);
                g.drawImage(s.get(k < 7 ? "health_full" : k == 7 ? "health_half" : "health_empty"), ox + k * 8 * S, oy + 10 * S, null);
                g.drawImage(s.get(k < 5 ? "food_full" : k == 5 ? "food_half_r" : "food_empty"), ox + (182 - 9 - k * 8) * S, oy + 10 * S, null);
                g.drawImage(s.get(k < 6 ? "air_full" : "air_empty"), ox + (182 - 9 - k * 8) * S, oy, null);
            }
            g.drawImage(s.get("xp_bg"), ox, oy + 20 * S, null);
            BufferedImage f = s.get("xp_fill");
            g.drawImage(f.getSubimage(0, 0, (int) (f.getWidth() * 0.6), f.getHeight()), ox, oy + 20 * S, null);
            g.drawImage(s.get("hotbar"), ox, oy + 27 * S, null);
            g.drawImage(s.get("selection"), ox + (-1 + 20 * 3) * S, oy + 27 * S - S, null);
            // 仮のアイテム(読みやすさの確認用): 16x16の色付きの塊を一部のスロットに
            int[] itemColors = {0xFFE5E5E5, 0xFF9B59D0, 0xFFE8C040, 0xFF50B0F0, 0xFFE05050};
            for (int k = 0; k < 5; k++) {
                int ix = ox + (3 + 20 * (k * 2)) * S, iy = oy + 27 * S + 3 * S;
                g.setColor(new Color(0xFF202020)); g.fillRect(ix + 2 * S, iy + 1 * S, 12 * S, 14 * S);
                g.setColor(new Color(itemColors[k])); g.fillRect(ix + 3 * S, iy + 2 * S, 10 * S, 12 * S);
                g.setColor(new Color(255, 255, 255, 90)); g.fillRect(ix + 3 * S, iy + 2 * S, 10 * S, 2 * S);
            }
        }
        g.dispose();
        return sheet;
    }

    static BufferedImage icons() {
        Theme t = Themes.byId("sakura_moon");
        int cols = 6, cell = 3 * 9 * S + 60;
        int rows = (Icons.SHAPES.size() + cols - 1) / cols;
        BufferedImage sheet = new BufferedImage(cols * cell, rows * (9 * S + 40), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = sheet.createGraphics();
        g.setColor(new Color(0x34384A)); g.fillRect(0, 0, sheet.getWidth(), sheet.getHeight());
        g.setFont(new Font("SansSerif", Font.PLAIN, 13));
        for (int i = 0; i < Icons.SHAPES.size(); i++) {
            IconShape sh = Icons.SHAPES.get(i);
            Map<String, BufferedImage> m = PresetBaker.bake(t, Styles.ALL.get(0), IconSel.of(sh), null, null, null);
            int ox = (i % cols) * cell + 10, oy = (i / cols) * (9 * S + 40) + 22;
            g.setColor(Color.WHITE); g.drawString(sh.name(), ox, oy - 6);
            g.drawImage(m.get("health_full"), ox, oy, null);
            g.drawImage(m.get("health_half"), ox + 9 * S + 4, oy, null);
            g.drawImage(m.get("health_empty"), ox + 2 * (9 * S + 4), oy, null);
        }
        g.dispose();
        return sheet;
    }
}
