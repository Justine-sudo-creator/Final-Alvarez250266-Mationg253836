import java.io.*;
import java.net.*;

public class GameServer {

    private ServerSocket ss;
    private int numPlayers;
    private final int maxPlayers;
    private ClientHandler[] players;

    /**
     * This class contains the code that manages the game server's functionality.
     * It accepts client connections and relays game data between the two players
     * during the match.
     * 
     * @author Justine T. Mationg (253836)
     * @author Adrian Adam Alvarez (250266)
     * @version 2026-04-06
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
    public GameServer() {
        System.out.println("Game Server");
        numPlayers = 0;
        maxPlayers = 4;
        players = new ClientHandler[maxPlayers];

        try {
            ss = new ServerSocket(51734);
        } catch (IOException ex) {
            System.out.println("IOException from GameServer constructor");
        }
    }

    /**
     * Waits for players to connect to the server.
     * After two players connect, the server starts both client threads.
     * 
     */
    public void acceptConnections() {
        try {
            System.out.println("Waiting for connections...");

            while (numPlayers < maxPlayers) {
                Socket s = ss.accept();
                numPlayers++;

                ClientHandler player = new ClientHandler(s, numPlayers);
                players[numPlayers - 1] = player;
                player.start();

                System.out.println("Player #" + numPlayers + " has connected.");
            }

            System.out.println("Game now has 2 players. No longer accepting connections.");
        } catch (IOException ex) {
            System.out.println("IOException from acceptConnections");
        }
    }

    /**
     * Sends a message to the other connected player.
     * 
     * @param message            message to send
     * @param senderPlayerNumber player number of the sender
     */
    public void sendToOtherPlayer(String message, int senderPlayerNumber) {
        String prefixedMessage = senderPlayerNumber + " " + message;
        for (int i = 0; i < maxPlayers; i++) {
            if (players[i] != null && players[i].getPlayerNumber() != senderPlayerNumber) {
                players[i].sendMessage(prefixedMessage);
            }
        }
    }

    /**
     * Starts the server program.
     * 
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        GameServer gs = new GameServer();
        gs.acceptConnections();
    }

    /**
     * This inner class handles communication between the server and one client.
     * It assigns the client a player number and keeps listening for game data to
     * relay to the other player.
     */
    private class ClientHandler extends Thread {
        private Socket socket;
        private DataInputStream in;
        private DataOutputStream out;
        private int playerNumber;

        /**
         * Creates a handler for one connected client.
         * 
         * @param socket       connected client socket
         * @param playerNumber assigned player number
         */
        public ClientHandler(Socket socket, int playerNumber) {
            this.socket = socket;
            this.playerNumber = playerNumber;

            try {
                in = new DataInputStream(socket.getInputStream());
                out = new DataOutputStream(socket.getOutputStream());
                out.writeInt(playerNumber);
                out.flush();
            } catch (IOException ex) {
                System.out.println("IOException from ClientHandler constructor");
            }
        }

        /**
         * Returns the player number of this client.
         * 
         * @return player number
         */
        public int getPlayerNumber() {
            return playerNumber;
        }

        /**
         * Sends a message to this client.
         * 
         * @param message message to send
         */
        public void sendMessage(String message) {
            try {
                out.writeUTF(message);
                out.flush();
            } catch (IOException ex) {
                System.out.println("IOException while sending message to player " + playerNumber);
            }
        }

        /**
         * Keeps listening for messages from this client and forwards them to the other
         * player.
         */
        @Override
        public void run() {
            try {
                while (true) {
                    /** [Reference: 4] Server relays messages with sender ID headers */
                    String message = in.readUTF();
                    System.out.println("Message from Player " + playerNumber + ": " + message);
                    sendToOtherPlayer(message, playerNumber);
                }
            } catch (IOException ex) {
                System.out.println("Player " + playerNumber + " disconnected.");
            } finally {
                for (int i = 0; i < maxPlayers; i++) {
                    if (players[i] == this) {
                        players[i] = null;
                        numPlayers--;
                        break;
                    }
                }
                try {
                    socket.close();
                } catch (IOException ex) {
                    System.out.println("Could not close socket for player " + playerNumber);
                }
            }
        }
    }
}