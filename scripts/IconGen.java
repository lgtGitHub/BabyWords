import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;

public class IconGen {

    public static void main(String[] args) throws Exception {
        File resDir = new File(args[0]);
        int[] sizes = {48, 72, 96, 144, 192};
        String[] dens = {"mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi"};
        for (int i = 0; i < sizes.length; i++) {
            File dir = new File(resDir, "mipmap-" + dens[i]);
            dir.mkdirs();
            ImageIO.write(render(sizes[i]), "png", new File(dir, "ic_launcher.png"));
        }
        ImageIO.write(render(512), "png", new File(resDir.getParentFile(), "icon-512.png"));
        System.out.println("icons generated");
    }

    private static BufferedImage render(int px) {
        BufferedImage img = new BufferedImage(px, px, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double u = px / 108.0;

        g.setColor(new Color(0x4C7DF0));
        g.fill(new RoundRectangle2D.Double(0, 0, px, px, 0.18 * px, 0.18 * px));

        g.setColor(Color.WHITE);
        g.fill(new RoundRectangle2D.Double(30 * u, 36 * u, 48 * u, 36 * u, 10 * u, 10 * u));
        Polygon tail = new Polygon(
                new int[]{x(49, u), x(49, u), x(58, u)},
                new int[]{y(72, u), y(83, u), y(72, u)}, 3);
        g.fill(tail);

        g.setColor(new Color(0x4C7DF0));
        g.fillOval(x(43, u), y(54, u), sz(4, u), sz(4, u));
        g.setColor(new Color(0x2ECC71));
        g.fillOval(x(54, u), y(54, u), sz(4, u), sz(4, u));
        g.setColor(new Color(0xF5A623));
        g.fillOval(x(65, u), y(54, u), sz(4, u), sz(4, u));

        g.dispose();
        return img;
    }

    private static int x(double v, double u) { return (int) Math.round((v - 4) * u); }
    private static int y(double v, double u) { return (int) Math.round((v - 4) * u); }
    private static int sz(double r, double u) { return (int) Math.round(2 * r * u); }
}
