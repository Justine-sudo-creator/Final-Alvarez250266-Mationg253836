import java.awt.*;

/**
Represents a collectible square placed on the map.
Each square belongs to a specific player color and should only be collected by
the matching player.

@author Justine T. Mationg (253836)
@author Adrian Adam Alvarez (250266)
@version 2026-05-12
	
I have not discussed the Java language code in my program
with anyone other than my instructor or the teaching assistants
assigned to this course.
	
I have not used Java language code obtained from another student,
or any other unauthorized source, either modified or unmodified.
	
If any Java language code or documentation used in my program
was obtained from another source, such as a textbook or website,
that has been clearly noted with a proper citation in the comments
of my program.

*/
public class Collectible extends GameObject {
    private int ownerId;
    private int collectibleId;
    private Gem interior;

    public Collectible(int x, int y, int size, Color color, int ownerId, int collectibleId) {
        super(x, y, size, size, color);
        this.ownerId = ownerId;
        this.collectibleId = collectibleId;

        interior = new Gem(x, y, size, color);
    }

    public int getCollectibleId() {
        return collectibleId;
    }

    @Override
    public void draw(Graphics g) {
        // Create a copy of the graphics context to prevent state contamination
        Graphics2D g2d = (Graphics2D) g.create();
        try {
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            interior.draw(g2d);
        } finally {
            // Always dispose of created graphics to free resources
            g2d.dispose();
        }
    }

    public int getOwnerId() {
        return ownerId;
    }
    
}
