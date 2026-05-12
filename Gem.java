import java.awt.*;
import java.awt.geom.*;

/**
 * The Gem class represents a complex graphical collectible.
 * It extends the DrawingObject abstract class and uses multiple shapes
 * to create a 3D faceted effect.
 *
 * @author Justine T. Mationg (253836)
 * @author Adrian Adam Alvarez (250266)
 * @version 2026-05-12
 */
public class Gem extends DrawingObject {
    private double x, y, size;
    private Color color;

    public Gem(double x, double y, double size, Color color) {
        this.x = x;
        this.y = y;
        this.size = size;
        this.color = color;
    }

    @Override
    public void draw(Graphics2D g2d) {
        Path2D.Double diamond = new Path2D.Double();
        diamond.moveTo(x + size / 2.0, y);
        diamond.lineTo(x + size, y + size / 2.0);
        diamond.lineTo(x + size / 2.0, y + size);
        diamond.lineTo(x, y + size / 2.0);
        diamond.closePath();

        g2d.setColor(color);
        g2d.fill(diamond);

        g2d.setColor(color.brighter());
        g2d.draw(new Line2D.Double(x + size / 2.0, y, x + size / 2.0, y + size));
        g2d.draw(new Line2D.Double(x, y + size / 2.0, x + size, y + size / 2.0));

        g2d.setColor(new Color(255, 255, 255, 180));
        g2d.fillRect((int)(x + size * 0.4), (int)(y + size * 0.2), (int)(size * 0.1), (int)(size * 0.1));

        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(1));
        g2d.draw(diamond);
    }

    @Override
    public void adjust(double distance) {
        // No animation needed
    }

    @Override
    public double getX() {
        return x;
    }
}
