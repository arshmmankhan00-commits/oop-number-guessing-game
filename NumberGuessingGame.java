import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

// ============================================================
// ABSTRACT BASE CLASS - defines what every "game screen" must do
// ============================================================
abstract class GameScreen extends JPanel {
    protected Color bgColor;
    public GameScreen(Color bg) {
        this.bgColor = bg;
        setBackground(bg);
    }
    public abstract void reset(); // every screen can be reset
}

// ============================================================
// PLAYER CLASS - holds player data (encapsulation)
// ============================================================
class Player {
    private String name;
    private int score;
    private int attempts;

    public Player(String name) {
        this.name = name;
        this.score = 0;
        this.attempts = 0;
    }

    public String getName()      { return name; }
    public int getScore()        { return score; }
    public int getAttempts()     { return attempts; }

    public void addScore(int points) { score += points; }
    public void incrementAttempts()  { attempts++; }
    public void resetAttempts()      { attempts = 0; }

    @Override
    public String toString() {
        return name + " | Score: " + score;
    }
}

// ============================================================
// GAME LOGIC CLASS - handles game rules separately from UI
// ============================================================
class GameLogic {
    private int secretNumber;
    private int maxAttempts;
    private Random random;

    public GameLogic(int maxAttempts) {
        this.maxAttempts = maxAttempts;
        this.random = new Random();
        generateNewNumber();
    }

    public void generateNewNumber() {
        secretNumber = random.nextInt(100) + 1; // 1 to 100
    }

    public String checkGuess(int guess) {
        if (guess < secretNumber)  return "TOO LOW! Try higher.";
        if (guess > secretNumber)  return "TOO HIGH! Try lower.";
        return "CORRECT!";
    }

    public boolean isCorrect(int guess) {
        return guess == secretNumber;
    }

    public int calculateScore(int attemptsUsed) {
        return Math.max(10, (maxAttempts - attemptsUsed + 1) * 10);
    }

    public int getMaxAttempts() { return maxAttempts; }
    public int getSecretNumber() { return secretNumber; }
}

// ============================================================
// HOME SCREEN - extends GameScreen (inheritance)
// ============================================================
class HomeScreen extends GameScreen {
    private JTextField nameField;
    private JButton startButton;
    private GameApp app;

    public HomeScreen(GameApp app) {
        super(new Color(30, 30, 50));
        this.app = app;
        setLayout(new GridBagLayout());
        buildUI();
    }

    private void buildUI() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel title = new JLabel("NUMBER GUESSER", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 32));
        title.setForeground(new Color(100, 220, 255));
        gbc.gridx = 0; gbc.gridy = 0;
        add(title, gbc);

        // Subtitle
        JLabel sub = new JLabel("Guess the number between 1 and 100", SwingConstants.CENTER);
        sub.setFont(new Font("Arial", Font.PLAIN, 14));
        sub.setForeground(Color.LIGHT_GRAY);
        gbc.gridy = 1;
        add(sub, gbc);

        // Name input
        nameField = new JTextField("Enter your name");
        nameField.setFont(new Font("Arial", Font.PLAIN, 16));
        nameField.setHorizontalAlignment(JTextField.CENTER);
        nameField.setBackground(new Color(50, 50, 80));
        nameField.setForeground(Color.LIGHT_GRAY);
        nameField.setBorder(BorderFactory.createLineBorder(new Color(100, 220, 255), 2));
        nameField.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (nameField.getText().equals("Enter your name"))
                    nameField.setText("");
            }
        });
        gbc.gridy = 2;
        add(nameField, gbc);

        // Start button
        startButton = new JButton("START GAME");
        startButton.setFont(new Font("Arial", Font.BOLD, 16));
        startButton.setBackground(new Color(100, 220, 255));
        startButton.setForeground(new Color(20, 20, 40));
        startButton.setFocusPainted(false);
        startButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        startButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty() || name.equals("Enter your name"))
                name = "Player";
            app.startGame(name);
        });
        gbc.gridy = 3;
        add(startButton, gbc);
    }

    @Override
    public void reset() {
        nameField.setText("Enter your name");
    }
}

// ============================================================
// GAME SCREEN - extends GameScreen (inheritance)
// ============================================================
class PlayScreen extends GameScreen {
    private GameApp app;
    private Player player;
    private GameLogic logic;

    private JLabel playerLabel, attemptsLabel, feedbackLabel;
    private JTextField guessField;
    private JButton guessButton, quitButton;
    private JProgressBar attemptsBar;

    public PlayScreen(GameApp app) {
        super(new Color(20, 40, 30));
        this.app = app;
        this.logic = new GameLogic(7); // 7 max attempts
        setLayout(new GridBagLayout());
        buildUI();
    }

    private void buildUI() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 15, 8, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Player info
        playerLabel = new JLabel("Player: -", SwingConstants.CENTER);
        playerLabel.setFont(new Font("Arial", Font.BOLD, 18));
        playerLabel.setForeground(new Color(100, 255, 150));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(playerLabel, gbc);

        // Instruction
        JLabel instruct = new JLabel("I'm thinking of a number (1-100). Guess it!", SwingConstants.CENTER);
        instruct.setFont(new Font("Arial", Font.PLAIN, 13));
        instruct.setForeground(Color.LIGHT_GRAY);
        gbc.gridy = 1;
        add(instruct, gbc);

        // Attempts bar
        attemptsBar = new JProgressBar(0, 7);
        attemptsBar.setValue(7);
        attemptsBar.setStringPainted(true);
        attemptsBar.setString("7 attempts left");
        attemptsBar.setForeground(new Color(100, 255, 150));
        attemptsBar.setBackground(new Color(50, 50, 50));
        gbc.gridy = 2;
        add(attemptsBar, gbc);

        // Feedback
        feedbackLabel = new JLabel("Enter your guess below!", SwingConstants.CENTER);
        feedbackLabel.setFont(new Font("Arial", Font.BOLD, 16));
        feedbackLabel.setForeground(Color.YELLOW);
        gbc.gridy = 3;
        add(feedbackLabel, gbc);

        // Guess input
        guessField = new JTextField();
        guessField.setFont(new Font("Arial", Font.PLAIN, 20));
        guessField.setHorizontalAlignment(JTextField.CENTER);
        guessField.setBackground(new Color(40, 60, 50));
        guessField.setForeground(Color.WHITE);
        guessField.setBorder(BorderFactory.createLineBorder(new Color(100, 255, 150), 2));
        guessField.addActionListener(e -> handleGuess()); // Enter key submits
        gbc.gridy = 4;
        add(guessField, gbc);

        // Buttons row
        guessButton = new JButton("GUESS");
        guessButton.setFont(new Font("Arial", Font.BOLD, 14));
        guessButton.setBackground(new Color(100, 255, 150));
        guessButton.setForeground(new Color(20, 40, 30));
        guessButton.setFocusPainted(false);
        guessButton.addActionListener(e -> handleGuess());
        gbc.gridy = 5; gbc.gridwidth = 1;
        add(guessButton, gbc);

        quitButton = new JButton("QUIT");
        quitButton.setFont(new Font("Arial", Font.BOLD, 14));
        quitButton.setBackground(new Color(255, 100, 100));
        quitButton.setForeground(Color.WHITE);
        quitButton.setFocusPainted(false);
        quitButton.addActionListener(e -> app.showHome());
        gbc.gridx = 1; gbc.gridy = 5;
        add(quitButton, gbc);

        attemptsLabel = new JLabel("", SwingConstants.CENTER);
        attemptsLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        attemptsLabel.setForeground(Color.GRAY);
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        add(attemptsLabel, gbc);
    }

    private void handleGuess() {
        String text = guessField.getText().trim();
        try {
            int guess = Integer.parseInt(text);
            if (guess < 1 || guess > 100) {
                feedbackLabel.setForeground(Color.ORANGE);
                feedbackLabel.setText("Please enter a number between 1 and 100!");
                return;
            }
            player.incrementAttempts();
            int attemptsLeft = logic.getMaxAttempts() - player.getAttempts();

            // Update progress bar
            attemptsBar.setValue(attemptsLeft);
            attemptsBar.setString(attemptsLeft + " attempts left");
            if (attemptsLeft <= 2) attemptsBar.setForeground(Color.RED);

            String result = logic.checkGuess(guess);

            if (logic.isCorrect(guess)) {
                int points = logic.calculateScore(player.getAttempts());
                player.addScore(points);
                feedbackLabel.setForeground(new Color(100, 255, 150));
                feedbackLabel.setText("🎉 " + result + " +" + points + " pts!");
                app.showResult(true);
            } else if (player.getAttempts() >= logic.getMaxAttempts()) {
                feedbackLabel.setForeground(Color.RED);
                feedbackLabel.setText("No attempts left! The number was " + logic.getSecretNumber());
                app.showResult(false);
            } else {
                feedbackLabel.setForeground(Color.YELLOW);
                feedbackLabel.setText(result);
                attemptsLabel.setText("Attempts used: " + player.getAttempts());
            }
            guessField.setText("");
        } catch (NumberFormatException ex) {
            feedbackLabel.setForeground(Color.ORANGE);
            feedbackLabel.setText("Please enter a valid number!");
        }
    }

    public void setupPlayer(Player p) {
        this.player = p;
        player.resetAttempts();
        logic.generateNewNumber();
        playerLabel.setText("Player: " + player.getName() + "  |  Score: " + player.getScore());
        feedbackLabel.setForeground(Color.YELLOW);
        feedbackLabel.setText("Enter your guess below!");
        attemptsBar.setValue(7);
        attemptsBar.setString("7 attempts left");
        attemptsBar.setForeground(new Color(100, 255, 150));
        attemptsLabel.setText("");
        guessField.setText("");
    }

    @Override
    public void reset() { guessField.setText(""); }

    public Player getPlayer() { return player; }
}

// ============================================================
// RESULT SCREEN - extends GameScreen (inheritance)
// ============================================================
class ResultScreen extends GameScreen {
    private GameApp app;
    private JLabel resultLabel, scoreLabel, messageLabel;
    private JButton playAgainButton, homeButton;

    public ResultScreen(GameApp app) {
        super(new Color(30, 20, 50));
        this.app = app;
        setLayout(new GridBagLayout());
        buildUI();
    }

    private void buildUI() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 15, 12, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        resultLabel = new JLabel("", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Arial", Font.BOLD, 28));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(resultLabel, gbc);

        messageLabel = new JLabel("", SwingConstants.CENTER);
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        messageLabel.setForeground(Color.LIGHT_GRAY);
        gbc.gridy = 1;
        add(messageLabel, gbc);

        scoreLabel = new JLabel("", SwingConstants.CENTER);
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 20));
        scoreLabel.setForeground(new Color(200, 180, 255));
        gbc.gridy = 2;
        add(scoreLabel, gbc);

        playAgainButton = new JButton("PLAY AGAIN");
        playAgainButton.setFont(new Font("Arial", Font.BOLD, 14));
        playAgainButton.setBackground(new Color(100, 220, 255));
        playAgainButton.setForeground(new Color(20, 20, 40));
        playAgainButton.setFocusPainted(false);
        playAgainButton.addActionListener(e -> app.playAgain());
        gbc.gridy = 3; gbc.gridwidth = 1;
        add(playAgainButton, gbc);

        homeButton = new JButton("HOME");
        homeButton.setFont(new Font("Arial", Font.BOLD, 14));
        homeButton.setBackground(new Color(180, 100, 255));
        homeButton.setForeground(Color.WHITE);
        homeButton.setFocusPainted(false);
        homeButton.addActionListener(e -> app.showHome());
        gbc.gridx = 1; gbc.gridy = 3;
        add(homeButton, gbc);
    }

    public void showResult(boolean won, Player player) {
        if (won) {
            resultLabel.setText("🎉 YOU WIN!");
            resultLabel.setForeground(new Color(100, 255, 150));
            messageLabel.setText("Great job, " + player.getName() + "!");
        } else {
            resultLabel.setText("💀 GAME OVER");
            resultLabel.setForeground(new Color(255, 100, 100));
            messageLabel.setText("Better luck next time, " + player.getName() + "!");
        }
        scoreLabel.setText("Total Score: " + player.getScore() + " pts");
    }

    @Override
    public void reset() {}
}

// ============================================================
// MAIN APP - controls which screen is visible (composition)
// ============================================================
public class NumberGuessingGame extends JFrame {
    private CardLayout cardLayout;
    private JPanel container;

    private HomeScreen homeScreen;
    private PlayScreen playScreen;
    private ResultScreen resultScreen;

    private Player currentPlayer;

    public NumberGuessingGame() {
        setTitle("Number Guessing Game");
        setSize(420, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        cardLayout = new CardLayout();
        container = new JPanel(cardLayout);

        // Pass 'this' as GameApp interface so screens can call app methods
        homeScreen   = new HomeScreen(this);
        playScreen   = new PlayScreen(this);
        resultScreen = new ResultScreen(this);

        container.add(homeScreen,   "HOME");
        container.add(playScreen,   "PLAY");
        container.add(resultScreen, "RESULT");

        add(container);
        setVisible(true);
        showHome();
    }

    // ---- Navigation methods called by screens ----

    public void showHome() {
        homeScreen.reset();
        cardLayout.show(container, "HOME");
    }

    public void startGame(String playerName) {
        if (currentPlayer == null || !currentPlayer.getName().equals(playerName)) {
            currentPlayer = new Player(playerName);
        }
        playScreen.setupPlayer(currentPlayer);
        cardLayout.show(container, "PLAY");
    }

    public void showResult(boolean won) {
        resultScreen.showResult(won, currentPlayer);
        cardLayout.show(container, "RESULT");
    }

    public void playAgain() {
        startGame(currentPlayer.getName()); // reuse same player, score carries over
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(NumberGuessingGame::new);
    }
}

// ============================================================
// INTERFACE - GameApp (used by screens to navigate)
// This is included as inner functionality via the JFrame itself
// ============================================================
