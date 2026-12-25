import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;

/** Generates the 1280x640 GitHub social preview from real app screenshots. */
public class SocialPreviewGen {
    private static final int WIDTH = 1280;
    private static final int HEIGHT = 640;

    public static void main(String[] args) throws Exception {
        if (args.length != 4) {
            throw new IllegalArgumentException("Usage: SocialPreviewGen <icon> <records> <stats> <output>");
        }
        BufferedImage icon = ImageIO.read(new File(args[0]));
        BufferedImage records = ImageIO.read(new File(args[1]));
        BufferedImage stats = ImageIO.read(new File(args[2]));
        BufferedImage canvas = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = canvas.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

        g.setPaint(new GradientPaint(0, 0, new Color(0xF8FAFF), WIDTH, HEIGHT, new Color(0xE8EFFF)));
        g.fillRect(0, 0, WIDTH, HEIGHT);
        g.setColor(new Color(76, 125, 240, 18));
        g.fillOval(1010, -180, 430, 430);
        g.setColor(new Color(46, 204, 113, 14));
        g.fillOval(-130, 430, 360, 360);

        g.drawImage(icon, 64, 54, 104, 104, null);
        text(g, "启蒙记录", 190, 113, 50, true, new Color(0x17233B));
        text(g, "BABYWORDS", 193, 153, 21, true, new Color(0x4C7DF0));

        text(g, "记录宝宝每一个新词", 64, 244, 42, true, new Color(0x17233B));
        text(g, "看见每一步成长", 64, 302, 42, true, new Color(0x17233B));
        text(g, "中英词汇 · 日历统计 · PDF 成长报告", 66, 358, 24, false, new Color(0x52627A));

        chip(g, "完全离线", 66, 408, 142, new Color(0xE7EEFF), new Color(0x3D68D5));
        chip(g, "零权限", 222, 408, 124, new Color(0xE4F7ED), new Color(0x16884C));
        chip(g, "仅 62 KB", 360, 408, 142, new Color(0xFFF2D9), new Color(0xA86500));

        g.setColor(new Color(0xD4DEEF));
        g.fillRect(66, 506, 520, 2);
        text(g, "Android 5.0+  ·  原生 Java  ·  零第三方依赖", 66, 556, 21, false, new Color(0x52627A));
        text(g, "github.com/lgtGitHub/BabyWords", 66, 592, 18, false, new Color(0x7A8AA3));

        phone(g, stats, 986, 78, 230, 498);
        phone(g, records, 710, 42, 250, 542);

        g.dispose();
        File output = new File(args[3]);
        output.getParentFile().mkdirs();
        ImageIO.write(canvas, "png", output);
        System.out.println("Social preview generated: " + output.getAbsolutePath());
    }

    private static void text(Graphics2D g, String value, int x, int y, int size,
                             boolean bold, Color color) {
        g.setFont(new Font("Microsoft YaHei UI", bold ? Font.BOLD : Font.PLAIN, size));
        g.setColor(color);
        g.drawString(value, x, y);
    }

    private static void chip(Graphics2D g, String value, int x, int y, int width,
                             Color background, Color foreground) {
        g.setColor(background);
        g.fill(new RoundRectangle2D.Double(x, y, width, 48, 24, 24));
        text(g, value, x + 18, y + 33, 21, true, foreground);
    }

    private static void phone(Graphics2D g, BufferedImage screenshot, int x, int y, int width, int height) {
        for (int i = 16; i >= 4; i -= 4) {
            g.setColor(new Color(38, 62, 110, 5));
            g.fill(new RoundRectangle2D.Double(x - i / 2.0, y + i, width + i, height + i, 34, 34));
        }
        g.setColor(Color.WHITE);
        g.fill(new RoundRectangle2D.Double(x - 5, y - 5, width + 10, height + 10, 32, 32));
        Graphics2D copy = (Graphics2D) g.create();
        copy.clip(new RoundRectangle2D.Double(x, y, width, height, 25, 25));
        copy.drawImage(screenshot, x, y, width, height, null);
        copy.dispose();
        g.setColor(new Color(0xD8E0ED));
        g.setStroke(new BasicStroke(2f));
        g.draw(new RoundRectangle2D.Double(x - 1, y - 1, width + 2, height + 2, 26, 26));
    }
}
