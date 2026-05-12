import java.io.*;
import java.net.*;

/**
 * This class handles the client's connection to the game server.
 * It connects to the server, receives the assigned player number, sends local
 * game data, and listens for updates from the other player.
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
public class GameClient {

    private Socket socket;
    private DataInputStream in;
    private DataOutputStream out;
    private int playerNumber;
    private GameCanvas gameCanvas;

    /**
     * Connects the client to the server.
     * 
     * @param host server host address
     * @param port server port number
     */
    public GameClient(String host, int port) {
        try {
            socket = new Socket(host, port);
            in = new DataInputStream(socket.getInputStream());
            out = new DataOutputStream(socket.getOutputStream());
            playerNumber = in.readInt();
            System.out.println("Connected as Player " + playerNumber);
        } catch (IOException ex) {
            System.out.println("IOException from GameClient constructor");
        }
    }

    /**
     * Sets the game canvas that will be updated by incoming network messages.
     * 
     * @param gameCanvas game canvas
     */
    public void setGameCanvas(GameCanvas gameCanvas) {
        this.gameCanvas = gameCanvas;
    }

    /**
     * Returns the assigned player number.
     * 
     * @return player number
     */
    public int getPlayerNumber() {
        return playerNumber;
    }

    /**
     * Sends a movement update to the server.
     * 
     * @param x player's x-coordinate
     * @param y player's y-coordinate
     */
    public void sendMove(int x, int y) {
        if (out == null)
            return;
        try {
            out.writeUTF("MOVE " + x + " " + y);
            out.flush();
        } catch (IOException ex) {
            System.out.println("IOException while sending move");
        }
    }

    /**
     * Sends the player's name to the server.
     * 
     * @param name player's name
     */
    public void sendName(String name) {
        if (out == null)
            return;
        try {
            out.writeUTF("NAME " + name);
            out.flush();
        } catch (IOException ex) {
            System.out.println("IOException while sending name");
        }
    }

    /**
     * Sends the collectible positions to the other player.
     * 
     * @param data string representation of collectibles
     */
    public void sendSpawn(String data) {
        if (out == null)
            return;
        try {
            out.writeUTF("SPAWN " + data);
            out.flush();
        } catch (IOException ex) {
            System.out.println("IOException while sending spawn");
        }
    }

    /**
     * Sends a collection event to other players.
     * 
     * @param collectibleId ID of the collected item
     * @param newScore      the player's new total score
     */
    public void sendCollection(int collectibleId, int newScore) {
        if (out == null)
            return;
        try {
            out.writeUTF("COLLECT " + collectibleId + " " + newScore);
            out.flush();
        } catch (IOException ex) {
            System.out.println("IOException while sending collection");
        }
    }

    /**
     * Sends a round transition event.
     * 
     * @param roundNumber new round number
     */
    public void sendRound(int roundNumber) {
        if (out == null)
            return;
        try {
            out.writeUTF("ROUND " + roundNumber);
            out.flush();
        } catch (IOException ex) {
            System.out.println("IOException while sending round");
        }
    }

    /**
     * Starts listening for messages from the server.
     * 
     */
    public void startListening() {
        if (in == null)
            return;
        Thread listener = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    while (true) {
                        String message = in.readUTF();
                        handleMessage(message);
                    }
                } catch (IOException ex) {
                    System.out.println("Disconnected from server.");
                }
            }
        });
        listener.start();
    }

    /**
     * Processes incoming messages from the server.
     * 
     * @param message incoming message
     */
    /**
     * [Reference: 4] Custom string-based protocol for routing multiplayer game data
     */
    private void handleMessage(String message) {
        String[] parts = message.split(" "); // [Reference: 4] String splitting for protocol
        if (parts.length < 2)
            return;

        int senderID = Integer.parseInt(parts[0]);
        String command = parts[1];

        if (command.equals("MOVE") && parts.length == 4) {
            int x = Integer.parseInt(parts[2]);
            int y = Integer.parseInt(parts[3]);
            if (gameCanvas != null) {
                gameCanvas.updateRemotePlayerPosition(senderID, x, y);
            }
        } else if (command.equals("NAME") && parts.length == 3) {
            String remoteName = parts[2];
            if (gameCanvas != null) {
                if (gameCanvas.updateRemotePlayerName(senderID, remoteName)) {
                    gameCanvas.syncName();
                }
            }
        } else if (command.equals("COLLECT") && parts.length == 4) {
            int collId = Integer.parseInt(parts[2]);
            int score = Integer.parseInt(parts[3]);
            if (gameCanvas != null) {
                gameCanvas.handleRemoteCollection(senderID, collId, score);
            }
        } else if (command.equals("SPAWN") && parts.length == 3) {
            String data = parts[2];
            if (gameCanvas != null) {
                gameCanvas.handleSpawn(data);
            }
        } else if (command.equals("ROUND") && parts.length == 3) {
            int round = Integer.parseInt(parts[2]);
            if (gameCanvas != null) {
                gameCanvas.startRound(round);
            }
        }
    }
}