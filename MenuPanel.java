import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
This class represents the menu screen shown before the game starts.
It displays the game title, a name input field, and a play button so the player can begin through a proper in-game interface.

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
public class MenuPanel extends JPanel {
    private GameFrame parentFrame;
    private JTextField nameField;
    private JButton playButton;
    private JLabel titleLabel;
    private JLabel subtitleLabel;
    private JLabel controlsLabel;

    /**
    Creates the menu panel and connects it to the main game frame.

    @param parentFrame main frame that will switch to the game screen
    */
    public MenuPanel(GameFrame parentFrame) {
        this.parentFrame = parentFrame;

        setLayout(null);
        setBackground(new Color(245, 245, 245));
        setPreferredSize(new Dimension(GameCanvas.CANVAS_WIDTH, GameCanvas.CANVAS_HEIGHT));

        titleLabel = new JLabel("COMPLETING THE SQUARES", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 36));
        titleLabel.setBounds(212, 120, 600, 50);

        subtitleLabel = new JLabel("Collect your color. Dodge walls. Beat your rival.", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 20));
        subtitleLabel.setBounds(232, 180, 560, 30);

        nameField = new JTextField();
        nameField.setFont(new Font("Arial", Font.PLAIN, 22));
        nameField.setHorizontalAlignment(JTextField.CENTER);
        nameField.setBounds(362, 280, 300, 45);

        playButton = new JButton("PLAY");
        playButton.setFont(new Font("Arial", Font.BOLD, 24));
        playButton.setBounds(412, 350, 200, 55);

        controlsLabel = new JLabel("Use WASD to move. Collect only your own color.", SwingConstants.CENTER);
        controlsLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        controlsLabel.setBounds(252, 440, 520, 25);

        add(titleLabel);
        add(subtitleLabel);
        add(nameField);
        add(playButton);
        add(controlsLabel);

        playButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                startGame();
            }
        });

        nameField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                startGame();
            }
        });
    }

    /**
    Starts the game using the entered player name.
    */
    private void startGame() {
        String playerName = nameField.getText().trim();

        if (playerName.isEmpty()) {
            playerName = "Player";
        }

        parentFrame.startGame(playerName);
    }
}