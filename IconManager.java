import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.List;
import javax.swing.ImageIcon;

public class IconManager {

    private IconManager() {
        // Utility class — prevent instantiation
    }

    public static List<Image> createInfinityIcons(Color bgColor) {
        return Arrays.asList(
            drawInfinityIcon(16, bgColor),
            drawInfinityIcon(32, bgColor),
            drawInfinityIcon(64, bgColor),
            drawInfinityIcon(128, bgColor)
        );
    }

    public static ImageIcon createInfinityImageIcon(int size, Color bgColor) {
        return new ImageIcon(drawInfinityIcon(size, bgColor));
    }

    private static BufferedImage drawInfinityIcon(int size, Color bgColor) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Rounded square badge
        g2.setColor(bgColor);
        int arc = (int) (size * 0.28);
        g2.fillRoundRect(0, 0, size, size, arc, arc);

        // Infinity loop using cubic Bezier curves
        double cx = size / 2.0;
        double cy = size / 2.0;
        double rx = size * 0.34;
        double ry = size * 0.22;

        Path2D.Double infinity = new Path2D.Double();
        infinity.moveTo(cx, cy);
        infinity.curveTo(cx + rx * 0.5, cy - ry, cx + rx, cy - ry, cx + rx, cy);
        infinity.curveTo(cx + rx, cy + ry, cx + rx * 0.5, cy + ry, cx, cy);
        infinity.curveTo(cx - rx * 0.5, cy - ry, cx - rx, cy - ry, cx - rx, cy);
        infinity.curveTo(cx - rx, cy + ry, cx - rx * 0.5, cy + ry, cx, cy);

        g2.setColor(Color.WHITE);
        float strokeWidth = Math.max(1.6f, size * 0.085f);
        g2.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(infinity);

        g2.dispose();
        return img;
    }
}