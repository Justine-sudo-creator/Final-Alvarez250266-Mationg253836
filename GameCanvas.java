import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

/**
 * This class serves as the custom drawing area of the game.
 * It is responsible for rendering the game world, handling animation updates,
 * and processing local player input.
 * 
 * @author Justine T. Mationg (253836)
 * @author Adrian Adam Alvarez (250266)
 * @version 2026-05-12
 * 
 *          I have not discussed the Java language code in my program
 *          with anyone other than my instructor or the teaching assistants
 *          assigned to this course.
 * 
 *          I have not used Java language code obtained from another student,
 *          or any other unauthorized source, either modified or unmodified.
 * 
 *          If any Java language code or documentation used in my program
 *          was obtained from another source, such as a textbook or website,
 *          that has been clearly noted with a proper citation in the comments
 *          of my program.
 */
public class GameCanvas extends JComponent implements ActionListener {
    public static final int CANVAS_WIDTH = 1024;
    public static final int CANVAS_HEIGHT = 768;

    private javax.swing.Timer timer;
    private Player localPlayer;
    /** [Reference: 1] ConcurrentHashMap for thread-safe player management */
    private java.util.Map<Integer, Player> remotePlayers;
    private GameClient gameClient;
    /**
     * [Reference: 1] synchronizedList to prevent ConcurrentModificationException
     */
    private java.util.List<Collectible> collectibles;
    private java.util.List<Tree> scatteredTrees;
    private ArrayList<Rectangle> walls;
    private Random random;
    private boolean practiceRound;
    private int lastX, lastY;
    private int roundNumber;
    private long roundStartTime;
    private static final long ROUND_DURATION = 30000; // 30 seconds [Reference: 5]
    private boolean gameOver;
    private String winnerName;

    /**
     * Creates the game canvas and initializes the first round.
     * 
     * @param localPlayer  player controlled on this machine
     * @param remotePlayer player displayed as the opponent
     * @param gameClient   client used for networking
     */
    public GameCanvas(Player localPlayer, GameClient gameClient) {
        this.localPlayer = localPlayer;
        this.remotePlayers = new java.util.concurrent.ConcurrentHashMap<>();
        this.gameClient = gameClient;
        this.collectibles = java.util.Collections.synchronizedList(new ArrayList<Collectible>());
        this.scatteredTrees = java.util.Collections.synchronizedList(new ArrayList<Tree>());
        this.walls = new ArrayList<Rectangle>();
        this.random = new Random();
        this.practiceRound = true;

        setPreferredSize(new Dimension(CANVAS_WIDTH, CANVAS_HEIGHT));
        setFocusable(true);
        addKeyListener(new KeyHandler());

        this.roundNumber = 0;
        this.practiceRound = true;
        this.roundStartTime = System.currentTimeMillis();
        this.gameOver = false;
        this.winnerName = "";

        if (gameClient != null && gameClient.getPlayerNumber() == 1) {
            spawnRoundCollectibles();
            spawnTrees();
        }

        if (gameClient != null) {
            gameClient.sendName(localPlayer.getName());
            if (gameClient.getPlayerNumber() == 1) {
                sendSpawnData();
            }
        }

        this.lastX = localPlayer.getX();
        this.lastY = localPlayer.getY();

        /** [Reference: 2] Swing Timer drives the real-time game loop */
        timer = new javax.swing.Timer(16, this);
        timer.start();
    }

    public final void spawnRoundCollectibles() {
        synchronized (collectibles) {
            collectibles.clear();

            spawnCollectiblesForPlayer(localPlayer.getPlayerId());
            for (Integer id : remotePlayers.keySet()) {
                spawnCollectiblesForPlayer(id);
            }
        }
    }

    /**
     * Spawns additional collectibles for a specific player ID.
     * 
     * @param playerID player to spawn for
     */
    public void spawnCollectiblesForPlayer(int playerID) {
        synchronized (collectibles) {
            int idCounter = collectibles.size() > 0 ? collectibles.get(collectibles.size() - 1).getCollectibleId() + 1
                    : 0;
            int numItems = 20;
            int size = 10;

            for (int i = 0; i < numItems; i++) {
                int x, y;
                Rectangle bounds;
                boolean overlaps;
                do {
                    x = random.nextInt(CANVAS_WIDTH - 60) + 30;
                    y = random.nextInt(CANVAS_HEIGHT - 60) + 30;
                    bounds = new Rectangle(x, y, size, size);
                    overlaps = false;
                    for (Rectangle wall : walls) {
                        if (bounds.intersects(wall)) { // [Reference: 6] Collision Detection
                            overlaps = true;
                            break;
                        }
                    }
                } while (overlaps);

                Color c = Color.BLACK;
                switch (playerID) {
                    case 1:
                        c = Color.YELLOW;
                        break;
                    case 2:
                        c = Color.BLUE;
                        break;
                    case 3:
                        c = Color.GREEN;
                        break;
                    case 4:
                        c = Color.ORANGE;
                        break;
                    default:
                        c = Color.MAGENTA;
                        break;
                }
                collectibles.add(new Collectible(x, y, size, c, playerID, idCounter++));
            }
        }
    }
    
    public void spawnTrees() {
        synchronized (scatteredTrees) {
            scatteredTrees.clear();
            int numTrees = 10;
            int size = 40;

            for (int i = 0; i < numTrees; i++) {
                int x, y;
                Rectangle bounds;
                boolean overlaps;
                do {
                    x = random.nextInt(CANVAS_WIDTH - 80) + 40;
                    y = random.nextInt(CANVAS_HEIGHT - 80) + 40;
                    bounds = new Rectangle(x, y, size, size);
                    overlaps = false;
                    for (Rectangle wall : walls) {
                        if (bounds.intersects(wall)) {
                            overlaps = true;
                            break;
                        }
                    }

                    if (bounds.intersects(localPlayer.getBounds())) overlaps = true;
                } while (overlaps);

                scatteredTrees.add(new Tree(x, y, size));
            }
        }
    }

    /**
     * Loads a sample maze layout for later rounds.
     */
    /**
     * Transitions to a specific round with a new maze.
     * 
     * @param round new round number
     */
    public void startRound(int round) {
        if (round > 5) {
            endGame();
            return;
        }

        this.roundNumber = round;
        this.roundStartTime = System.currentTimeMillis();
        this.practiceRound = (round == 0);

        walls.clear();
        
        // Map Borders
        walls.add(new Rectangle(-20, 0, 20, CANVAS_HEIGHT)); // Left
        walls.add(new Rectangle(CANVAS_WIDTH, 0, 20, CANVAS_HEIGHT)); // Right
        walls.add(new Rectangle(0, -20, CANVAS_WIDTH, 20)); // Top
        walls.add(new Rectangle(0, CANVAS_HEIGHT, CANVAS_WIDTH, 20)); // Bottom

        if (round == 1) {
            // Layout 1: Vertical Bars
            walls.add(new Rectangle(250, 0, 30, 500));
            walls.add(new Rectangle(500, 268, 30, 500));
            walls.add(new Rectangle(750, 0, 30, 500));
        } else if (round == 2) {
            // Layout 2: Cross with small gaps
            walls.add(new Rectangle(0, 374, 450, 20));
            walls.add(new Rectangle(574, 374, 450, 20));
            walls.add(new Rectangle(502, 0, 20, 320));
            walls.add(new Rectangle(502, 448, 20, 320));
        } else if (round == 3) {
            // Layout 3: Columns
            for (int i = 0; i < 4; i++) {
                walls.add(new Rectangle(150 + i * 200, (i % 2 == 0) ? 0 : 200, 40, 568));
            }
        } else if (round == 4) {
            // Layout 4: Central Box with wings
            walls.add(new Rectangle(350, 250, 324, 268)); // Center
            walls.add(new Rectangle(100, 100, 150, 30));
            walls.add(new Rectangle(774, 100, 150, 30));
            walls.add(new Rectangle(100, 638, 150, 30));
            walls.add(new Rectangle(774, 638, 150, 30));
        } else if (round == 5) {
            // Layout 5: The Grid (Most Complicated)
            for (int i = 1; i < 5; i++) {
                for (int j = 1; j < 4; j++) {
                    walls.add(new Rectangle(i * 200 - 50, j * 200 - 50, 100, 100));
                }
            }
        }

        localPlayer.resetToSpawn();
        for (Player p : remotePlayers.values()) {
            p.resetToSpawn();
        }

        if (gameClient != null && gameClient.getPlayerNumber() == 1) {
            spawnRoundCollectibles();
            spawnTrees();
            sendSpawnData();
            gameClient.sendRound(round);
        }
        repaint();
    }

    /**
     * Ends the game and declares a winner.
     */
    private void endGame() {
        gameOver = true;
        practiceRound = false;
        walls.clear();
        collectibles.clear();

        int maxSquares = localPlayer.getCollectedSquares();
        winnerName = localPlayer.getName();

        for (Player p : remotePlayers.values()) {
            if (p.getCollectedSquares() > maxSquares) {
                maxSquares = p.getCollectedSquares();
                winnerName = p.getName();
            } else if (p.getCollectedSquares() == maxSquares) {
                winnerName += " & " + p.getName(); // Tie
            }
        }

        if (gameClient != null && gameClient.getPlayerNumber() == 1) {
            gameClient.sendRound(99); // 99 indicates game over
        }
        repaint();
    }

    /**
     * Updates the remote player's position based on network data.
     * 
     * @param x new x-coordinate
     * @param y new y-coordinate
     */
    /**
     * Updates a remote player's position based on network data.
     * 
     * @param id player ID
     * @param x  new x-coordinate
     * @param y  new y-coordinate
     */
    public void updateRemotePlayerPosition(int id, int x, int y) {
        getOrCreateRemotePlayer(id).setPosition(x, y);
        repaint();
    }

    /**
     * Updates a remote player's name based on network data.
     * 
     * @param id   player ID
     * @param name new name
     * @return true if the name was changed
     */
    public boolean updateRemotePlayerName(int id, String name) {
        Player p = getOrCreateRemotePlayer(id);
        if (p.getName().equals(name)) {
            return false;
        }
        p.setName(name);

        // If we are Player 1, spawn collectibles for the new player
        if (gameClient != null && gameClient.getPlayerNumber() == 1) {
            spawnCollectiblesForPlayer(id);
        }

        repaint();
        return true;
    }

    private Player getOrCreateRemotePlayer(int id) {
        if (!remotePlayers.containsKey(id)) {
            remotePlayers.put(id, new Player(id, "Player " + id));
        }
        return remotePlayers.get(id);
    }

    /**
     * Sends the local player's name to the server again to ensure syncing.
     */
    public void syncName() {
        if (gameClient != null) {
            gameClient.sendName(localPlayer.getName());
            // Also send current position and score to sync new joiners
            gameClient.sendMove(localPlayer.getX(), localPlayer.getY());
            gameClient.sendCollection(-1, localPlayer.getCollectedSquares());

            if (gameClient.getPlayerNumber() == 1) {
                sendSpawnData();
            }
        }
    }

    /**
     * Sends the current collectible layout to the other player.
     */
    private void sendSpawnData() {
        StringBuilder sb = new StringBuilder();
        synchronized (collectibles) {
            for (int i = 0; i < collectibles.size(); i++) {
                Collectible c = collectibles.get(i);
                sb.append(c.getX()).append(",")
                        .append(c.getY()).append(",")
                        .append(c.getOwnerId()).append(",")
                        .append(c.getCollectibleId());
                if (i < collectibles.size() - 1)
                    sb.append("|");
            }
        }
        sb.append(";");
        synchronized (scatteredTrees) {
            for (int i = 0; i < scatteredTrees.size(); i++) {
                Tree t = scatteredTrees.get(i);
                // Explicitly cast to int to avoid decimal points in network string
                sb.append((int)t.getX()).append(",")
                        .append((int)t.getBounds().getY());
                if (i < scatteredTrees.size() - 1)
                    sb.append("|");
            }
        }
        gameClient.sendSpawn(sb.toString());
    }

    /**
     * Handles collectible data received from another player.
     * 
     * @param data string representation of collectibles
     */
    public void handleSpawn(String data) {
        String[] sections = data.split(";");
        if (sections.length < 1) return;

        synchronized (collectibles) {
            collectibles.clear();
            String[] items = sections[0].split("\\|");
            for (String item : items) {
                if (item.isEmpty()) continue;
                String[] p = item.split(",");
                if (p.length != 4)
                    continue;
                int x = Integer.parseInt(p[0]);
                int y = Integer.parseInt(p[1]);
                int ownerId = Integer.parseInt(p[2]);
                int collId = Integer.parseInt(p[3]);

                Color c;
                switch (ownerId) {
                    case 1:
                        c = Color.YELLOW;
                        break;
                    case 2:
                        c = Color.BLUE;
                        break;
                    case 3:
                        c = Color.GREEN;
                        break;
                    case 4:
                        c = Color.ORANGE;
                        break;
                    default:
                        c = Color.MAGENTA;
                        break;
                }

                collectibles.add(new Collectible(x, y, 20, c, ownerId, collId));
            }
        }

        if (sections.length > 1) {
            synchronized (scatteredTrees) {
                scatteredTrees.clear();
                String[] treeItems = sections[1].split("\\|");
                for (String treeItem : treeItems) {
                    if (treeItem.isEmpty()) continue;
                    String[] p = treeItem.split(",");
                    if (p.length != 2) continue;
                    int tx = Integer.parseInt(p[0]);
                    int ty = Integer.parseInt(p[1]);
                    scatteredTrees.add(new Tree(tx, ty, 40));
                }
            }
        }
        repaint();
    }

    /**
     * Handles a collection event from another player.
     * 
     * @param id            player ID who collected
     * @param collectibleId ID of the item collected
     * @param newScore      new total score for that player
     */
    public void handleRemoteCollection(int id, int collectibleId, int newScore) {
        synchronized (collectibles) {
            for (int i = 0; i < collectibles.size(); i++) {
                if (collectibles.get(i).getCollectibleId() == collectibleId) {
                    collectibles.remove(i);
                    break;
                }
            }
        }
        Player p = getOrCreateRemotePlayer(id);
        p.setCollectedSquares(newScore); // Direct score sync
        repaint();
    }

    /**
     * Handles timer updates for movement and collision checks.
     * 
     * @param e action event from the timer
     */
    /**
     * [Reference: 3] Authoritative timer logic for game state
     * synchronization
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (gameOver)
            return;

        localPlayer.update(CANVAS_WIDTH, CANVAS_HEIGHT);

        checkWallCollision(localPlayer);
        checkTreeCollision(localPlayer);

        if (!practiceRound) {
            // Future round-specific logic
        }

        checkCollectibleCollection(localPlayer);

        // Timer-based round transition (Authoritative: Player 1)
        if (gameClient != null && gameClient.getPlayerNumber() == 1) {
            long elapsed = System.currentTimeMillis() - roundStartTime; // [Reference: 5]
            if (elapsed >= ROUND_DURATION) {
                startRound(roundNumber + 1);
            }
        }

        if (gameClient != null) {
            int currentX = localPlayer.getX();
            int currentY = localPlayer.getY();
            if (currentX != lastX || currentY != lastY) {
                gameClient.sendMove(currentX, currentY);
                lastX = currentX;
                lastY = currentY;
            }
        }

        repaint();
    }

    /**
     * Checks whether a player hits any wall and resets the player if needed.
     * 
     * @param player player to check
     */
    private void checkWallCollision(Player player) {
        for (Rectangle wall : walls) {
            if (player.getBounds().intersects(wall)) {
                player.resetToSpawn();
                break;
            }
        }
    }

    private void checkTreeCollision(Player player) {
        synchronized (scatteredTrees) {
            for (Tree tree : scatteredTrees) {
                if (player.getBounds().intersects(tree.getBounds())) {
                    player.resetToSpawn();
                    break;
                }
            }
        }
    }

    /**
     * Checks whether a player collects any valid collectible.
     * 
     * @param player player to check
     */
    private void checkCollectibleCollection(Player player) {
        synchronized (collectibles) {
            for (int i = 0; i < collectibles.size(); i++) {
                Collectible collectible = collectibles.get(i);
                if (player.getBounds().intersects(collectible.getBounds())
                        && collectible.getOwnerId() == player.getPlayerId()) {

                    player.addSquares(1);
                    if (gameClient != null) {
                        gameClient.sendCollection(collectible.getCollectibleId(), player.getCollectedSquares());
                    }

                    collectibles.remove(i);
                    i--;
                }
            }
        }
    }

    /**
     * Draws the current game state.
     * 
     * @param g graphics context
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (gameOver) {
            g.setColor(new Color(0, 0, 0, 200));
            g.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 50));
            g.drawString("GAME OVER", CANVAS_WIDTH / 2 - 150, CANVAS_HEIGHT / 2 - 50);
            g.setFont(new Font("Arial", Font.PLAIN, 30));
            g.drawString("Winner: " + winnerName, CANVAS_WIDTH / 2 - 150, CANVAS_HEIGHT / 2 + 20);
            return;
        }

        g.setColor(Color.LIGHT_GRAY);
        g.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);

        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.PLAIN, 12));
        long elapsed = System.currentTimeMillis() - roundStartTime;
        long remaining = Math.max(0, (ROUND_DURATION - elapsed) / 1000);

        g.drawString("Round: " + roundNumber + (practiceRound ? " (Practice)" : ""), 20, 20);
        g.drawString("Time Remaining: " + remaining + "s", 20, 40);
        g.drawString(localPlayer.getName() + " Square-Gems: " + localPlayer.getCollectedSquares(), 20, 60);

        int yOffset = 80;
        for (Player p : remotePlayers.values()) {
            g.drawString(p.getName() + " Square-Gems: " + p.getCollectedSquares(), 20, yOffset);
            yOffset += 20;
        }

        for (Rectangle wall : walls) {
            g.setColor(Color.decode("#993341"));
            g.fillRect(wall.x, wall.y, wall.width, wall.height);
            g.setColor(Color.BLACK);
            g.drawRect(wall.x, wall.y, wall.width, wall.height);
        }

        synchronized (collectibles) {
            for (Collectible collectible : collectibles) {
                collectible.draw(g);
            }
        }

        localPlayer.draw(g);
        for (Player p : remotePlayers.values()) {
            p.draw(g);
        }

        // Draw Scattered Trees
        Graphics2D g2d = (Graphics2D) g.create();
        try {
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            synchronized (scatteredTrees) {
                for (Tree tree : scatteredTrees) {
                    tree.draw(g2d);
                }
            }
        } finally {
            g2d.dispose();
        }
    }

    /**
     * This inner class handles keyboard input for the local player.
     * It listens for key presses and releases and updates the player's movement
     * state accordingly.
     */
    private class KeyHandler extends KeyAdapter {
        /**
         * Responds when a key is pressed.
         * 
         * @param e key event
         */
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
            } else if (key == KeyEvent.VK_UP) {
                localPlayer.setMovingUp(true);
            } else if (key == KeyEvent.VK_DOWN) {
                localPlayer.setMovingDown(true);
            } else if (key == KeyEvent.VK_LEFT) {
                localPlayer.setMovingLeft(true);
            } else if (key == KeyEvent.VK_RIGHT) {
                localPlayer.setMovingRight(true);
            }
        }

        /**
         * Responds when a key is released.
         * 
         * @param e key event
         */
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
            } else if (key == KeyEvent.VK_UP) {
                localPlayer.setMovingUp(false);
            } else if (key == KeyEvent.VK_DOWN) {
                localPlayer.setMovingDown(false);
            } else if (key == KeyEvent.VK_LEFT) {
                localPlayer.setMovingLeft(false);
            } else if (key == KeyEvent.VK_RIGHT) {
                localPlayer.setMovingRight(false);
            }
        }
    }
}