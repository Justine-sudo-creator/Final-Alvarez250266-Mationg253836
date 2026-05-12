import java.awt.*;
import java.awt.geom.*;

/**
 * The Tree class represents a graphical obstacle in the game.
 * It extends DrawingObject and consists of a trunk and a leafy canopy.
 *
 * @author Justine T. Mationg (253836)
 * @author Adrian Adam Alvarez (250266)
 * @version 2026-05-12
 */
public class Tree extends DrawingObject {
    private double x, y, size;

    public Tree(double x, double y, double size) {
        this.x = x;
        this.y = y;
        this.size = size;
    }

    @Override
    public void draw(Graphics2D g2d) {
        // Save the old color
        Color oldColor = g2d.getColor();

        // Draw Trunk
        g2d.setColor(new Color(101, 67, 33)); // Dark Brown
        Rectangle2D.Double trunk = new Rectangle2D.Double(x + size * 0.4, y + size * 0.6, size * 0.2, size * 0.4);
        g2d.fill(trunk);

        // Draw Leaves (Canopy) - 3 layers of green for depth
        g2d.setColor(new Color(34, 139, 34)); // Forest Green
        Ellipse2D.Double bottomLayer = new Ellipse2D.Double(x, y + size * 0.2, size, size * 0.5);
        g2d.fill(bottomLayer);

        g2d.setColor(new Color(34, 139, 34)); // Lime Green
        Ellipse2D.Double midLayer = new Ellipse2D.Double(x + size * 0.1, y + size * 0.1, size * 0.8, size * 0.4);
        g2d.fill(midLayer);

        g2d.setColor(new Color(34, 139, 34)); // Light Green
        Ellipse2D.Double topLayer = new Ellipse2D.Double(x + size * 0.2, y, size * 0.6, size * 0.3);
        g2d.fill(topLayer);

        // Outlines
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(1));
        g2d.draw(trunk);
        g2d.draw(bottomLayer);
        g2d.draw(midLayer);
        g2d.draw(topLayer);

        // Restore color
        g2d.setColor(oldColor);
    }

    @Override
    public void adjust(double distance) {
        // Static object
    }

    @Override
    public double getX() {
        return x;
    }

    public Rectangle getBounds() { // [Reference: 6] Collision Bounds
        // Narrower hitbox for the trunk and center of the leaves
        // This prevents "air collisions" with the corners of the canopy
        int padding = (int)(size * 0.15);
        return new Rectangle((int)x + padding, (int)y + padding, (int)size - 2 * padding, (int)size - 2 * padding);
    }
}
