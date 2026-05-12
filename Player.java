import java.awt.*;
import java.awt.geom.*;
import java.io.*;
import java.net.*;


/**
This class represents a player in the game.
It manages the player's appearance, movement, score, and limited shooting actions during each round.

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
public class Player extends GameObject {
    private int playerID;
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

    private Socket socket;
    
    public Player (int playerID, String name) {
        super(0, 0, 32, 32, Color.BLACK);
        this.playerID = playerID;
        this.name = name;
        this.speed = 3;
        this.collectedSquares = 0;
        this.shotsRemaining = 3;

        // Set spawn position and color based on ID
        switch (playerID) {
            case 1:
                this.spawnX = 40; this.spawnY = 85;
                this.color = Color.YELLOW;
                break;
            case 2:
                this.spawnX = 920; this.spawnY = 680;
                this.color = Color.BLUE;
                break;
            case 3:
                this.spawnX = 920; this.spawnY = 40;
                this.color = Color.GREEN;
                break;
            case 4:
                this.spawnX = 40; this.spawnY = 680;
                this.color = Color.ORANGE;
                break;
            default:
                this.spawnX = 400; this.spawnY = 300;
                this.color = Color.MAGENTA;
                break;
        }
        this.x = spawnX;
        this.y = spawnY;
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
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(color);

        Path2D.Double path = new Path2D.Double();
        path.moveTo(x, y);
        path.lineTo(x + width, y);
        path.lineTo(x + width, y + height / 2.0);
        path.lineTo(x + width / 2.0, y + height / 2.0);
        path.lineTo(x + width / 2.0, y + height);
        path.lineTo(x, y + height);
        path.closePath();

        g2d.fill(path);
        
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(1));
        g2d.draw(path);

        g2d.drawString(name, x, y - 5);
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getPlayerId() {
        return playerID;
    }

    public int getCollectedSquares() {
        return collectedSquares;
    }

    public void setCollectedSquares(int count) {
        this.collectedSquares = count;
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

    public void connectToServer() {
        try {
            socket = new Socket("localhost", 51734);
            DataInputStream in = new DataInputStream(socket.getInputStream());
            new DataOutputStream(socket.getOutputStream());
            playerID = in.readInt();
            System.out.println("You are Player #" + playerID);
            if (playerID == 1) {
                System.out.println("Waiting for Player #2 to connect...");
            }

        } catch(IOException ex) {
            System.out.println("IOException from connectToServer()");
        }
    }
}