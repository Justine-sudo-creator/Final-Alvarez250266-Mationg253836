import javax.swing.*;
import java.awt.*;

/**
This class sets up the main window used by a player during the game.
It creates the frame, displays the menu screen first, and later switches to the game canvas for gameplay.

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
public class GameFrame extends JFrame {
    private MenuPanel menuPanel;
    private GameCanvas gameCanvas;
    private GameClient gameClient;
    private String serverIP;

    /**
    Creates the main game frame and shows the menu screen first.
    */
    public GameFrame(String serverIP) {
        this.serverIP = serverIP;
        setTitle("Completing the Squares");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        menuPanel = new MenuPanel(this);
        add(menuPanel);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    /**
    Starts the actual game after the player enters a name.

    @param playerName local player's name
    */
    public void startGame(String playerName) {
        gameClient = new GameClient(serverIP, 51734);

        Player localPlayer = new Player(gameClient.getPlayerNumber(), playerName);
        gameCanvas = new GameCanvas(localPlayer, gameClient);
        gameClient.setGameCanvas(gameCanvas);
        gameClient.startListening();

        remove(menuPanel);
        add(gameCanvas);
        revalidate();
        repaint();

        gameCanvas.requestFocusInWindow();
    }

    /**
    Returns the game canvas.

    @return game canvas
    */
    public GameCanvas getGameCanvas() {
        return gameCanvas;
    }
}