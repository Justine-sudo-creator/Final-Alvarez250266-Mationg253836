import java.awt.*;

/**
This class represents a player in the game.
It manages the player's appearance, movement, score, and limited shooting actions during each round.

@author Justine T. Mationg (253836)
@author Adrian Adam Alvarez (250266)
@version DATE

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
public class Player extends GameObject {
    private int playerId;
    private String name;
    private int spawnX;
    private int spawnY;
    private int speed;
    private int collectedSquares;
    private int shotsRemaining;

    private boolean movingUp;
    private boolean movingDown;
    private boolean movingLeft;
    private boolean movingRight;

    public Player(int playerId, String name, int x, int y, Color color) {
        super(x, y, 32, 32, color);
        this.playerId = playerId;
        this.name = name;
        this.spawnX = x;
        this.spawnY = y;
        this.speed = 5;
        this.collectedSquares = 0;
        this.shotsRemaining = 3;
    }

    public void update(int maxWidth, int maxHeight) {
        int nextX = x;
        int nextY = y;

        if (movingUp) {
            nextY -= speed;
        }
        if (movingDown) {
            nextY += speed;
        }
        if (movingLeft) {
            nextX -= speed;
        }
        if (movingRight) {
            nextX += speed;
        }

        if (nextX >= 0 && nextX + width <= maxWidth) {
            x = nextX;
        }

        if (nextY >= 0 && nextY + height <= maxHeight) {
            y = nextY;
        }
    }

    @Override
    public void draw(Graphics g) {
        g.setColor(color);
        g.fillRect(x, y, width, height);
        g.setColor(Color.BLACK);
        g.drawString(name, x, y - 5);
    }

    public void resetToSpawn() {
        x = spawnX;
        y = spawnY;
    }

    public void addSquares(int amount) {
        collectedSquares += amount;
    }

    public void removeSquares(int amount) {
        collectedSquares -= amount;
        if (collectedSquares < 0) {
            collectedSquares = 0;
        }
    }

    public boolean canShoot() {
        return shotsRemaining > 0;
    }

    public void useShot() {
        if (shotsRemaining > 0) {
            shotsRemaining--;
        }
    }

    public int getPlayerId() {
        return playerId;
    }

    public String getName() {
        return name;
    }

    public int getCollectedSquares() {
        return collectedSquares;
    }

    public int getShotsRemaining() {
        return shotsRemaining;
    }

    public void setMovingUp(boolean movingUp) {
        this.movingUp = movingUp;
    }

    public void setMovingDown(boolean movingDown) {
        this.movingDown = movingDown;
    }

    public void setMovingLeft(boolean movingLeft) {
        this.movingLeft = movingLeft;
    }

    public void setMovingRight(boolean movingRight) {
        this.movingRight = movingRight;
    }
}


hi justine