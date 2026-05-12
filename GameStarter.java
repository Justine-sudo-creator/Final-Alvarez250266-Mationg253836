import javax.swing.*;
import java.util.Scanner;

/**
 * This class starts the game from the player's side.
 * It contains the main method that launches the game window and shows the menu
 * screen.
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
public class GameStarter {
    /**
     * Starts the client application.
     * 
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter Server IP: ");
        String inputIP = scanner.nextLine().trim();
        final String serverIP = inputIP.isEmpty() ? "localhost" : inputIP;

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new GameFrame(serverIP);
            }
        });
    }
}