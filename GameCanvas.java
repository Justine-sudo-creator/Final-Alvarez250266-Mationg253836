import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

/**
This class serves as the custom drawing area of the game.
It is responsible for rendering the game world, handling animation updates, and processing local player input.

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
public class GameCanvas extends JComponent implements ActionListener {
    public static final int CANVAS_WIDTH = 1024;
    public static final int CANVAS_HEIGHT = 768;

    private javax.swing.Timer timer;
    private Player localPlayer;
    private Player remotePlayer;
    private ArrayList<Collectible> collectibles;
    private ArrayList<Rectangle> walls;
    private Random random;
    private boolean practiceRound;

    public GameCanvas(Player localPlayer, Player remotePlayer) {
        this.localPlayer = localPlayer;
        this.remotePlayer = remotePlayer;
        this.collectibles = new ArrayList<Collectible>();
        this.walls = new ArrayList<Rectangle>();
        this.random = new Random();
        this.practiceRound = true;

        setPreferredSize(new Dimension(CANVAS_WIDTH, CANVAS_HEIGHT));
        setFocusable(true);
        addKeyListener(new KeyHandler());

        spawnPracticeCollectibles();

        timer = new javax.swing.Timer(16, this);
        timer.start();
    }

    public final void spawnPracticeCollectibles() {
        collectibles.clear();

        for (int i = 0; i < 5; i++) {
            collectibles.add(new Collectible(
                random.nextInt(CANVAS_WIDTH - 40),
                random.nextInt(CANVAS_HEIGHT - 40),
                20,
                Color.RED,
                1
            ));
        }

        for (int i = 0; i < 5; i++) {
            collectibles.add(new Collectible(
                random.nextInt(CANVAS_WIDTH - 40),
                random.nextInt(CANVAS_HEIGHT - 40),
                20,
                Color.BLUE,
                2
            ));
        }
    }

    public void loadSampleMaze() {
        practiceRound = false;
        walls.clear();

        walls.add(new Rectangle(200, 100, 20, 500));
        walls.add(new Rectangle(400, 0, 20, 400));
        walls.add(new Rectangle(600, 200, 20, 500));
        walls.add(new Rectangle(700, 150, 200, 20));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        localPlayer.update(CANVAS_WIDTH, CANVAS_HEIGHT);

        if (!practiceRound) {
            checkWallCollision(localPlayer);
        }

        checkCollectibleCollection(localPlayer);
        repaint();
    }

    private void checkWallCollision(Player player) {
        for (Rectangle wall : walls) {
            if (player.getBounds().intersects(wall)) {
                player.resetToSpawn();
                break;
            }
        }
    }

    private void checkCollectibleCollection(Player player) {
        ArrayList<Collectible> collected = new ArrayList<Collectible>();

        for (Collectible collectible : collectibles) {
            if (player.getBounds().intersects(collectible.getBounds())
                    && collectible.getOwnerId() == player.getPlayerId()) {
                collected.add(collectible);
                player.addSquares(1);
            }
        }

        collectibles.removeAll(collected);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.setColor(Color.WHITE);
        g.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);

        g.setColor(Color.BLACK);
        g.drawString("Practice Round: " + practiceRound, 20, 20);
        g.drawString(localPlayer.getName() + " Squares: " + localPlayer.getCollectedSquares(), 20, 40);
        g.drawString(remotePlayer.getName() + " Squares: " + remotePlayer.getCollectedSquares(), 20, 60);

        g.setColor(Color.DARK_GRAY);
        for (Rectangle wall : walls) {
            g.fillRect(wall.x, wall.y, wall.width, wall.height);
        }

        for (Collectible collectible : collectibles) {
            collectible.draw(g);
        }

        localPlayer.draw(g);
        remotePlayer.draw(g);
    }

    private class KeyHandler extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            int key = e.getKeyCode();

            if (key == KeyEvent.VK_W) {
                localPlayer.setMovingUp(true);
            } else if (key == KeyEvent.VK_S) {
                localPlayer.setMovingDown(true);
            } else if (key == KeyEvent.VK_A) {
                localPlayer.setMovingLeft(true);
            } else if (key == KeyEvent.VK_D) {
                localPlayer.setMovingRight(true);
            }
        }

        @Override
        public void keyReleased(KeyEvent e) {
            int key = e.getKeyCode();

            if (key == KeyEvent.VK_W) {
                localPlayer.setMovingUp(false);
            } else if (key == KeyEvent.VK_S) {
                localPlayer.setMovingDown(false);
            } else if (key == KeyEvent.VK_A) {
                localPlayer.setMovingLeft(false);
            } else if (key == KeyEvent.VK_D) {
                localPlayer.setMovingRight(false);
            }
        }
    }
}