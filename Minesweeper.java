
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Random;
import javax.sound.sampled.*;
import javax.swing.*;

public class Minesweeper extends JFrame {

    private int size;
    private int minesCount;
    private JButton[][] buttons;
    private int[][] board;
    private boolean[][] revealed;
    private boolean[][] mines;
    private JButton restartButton;
    private JButton exitButton;
    private JButton tutorialButton;
    private final Timer timer;
    private int elapsedTime;
    private int score;
    private JLabel timerLabel;
    private JLabel scoreLabel;
    private JLabel oneUpMeterLabel;
    private int oneUpCount;
    private boolean firstClick;
    private boolean gameOver;
    private boolean has1up;
    private boolean hintUsed;
    private Clip musicClip;
    private boolean[][] flaggedState;

    public Minesweeper() {
        setTitle("Minesweeper The Clean One");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(600, 600);
        setResizable(false);

        elapsedTime = 0;
        firstClick = true;
        score = 0;
        oneUpCount = 0;
        gameOver = false;
        has1up = false;
        hintUsed = false;

        timer = new Timer(1000, e -> {
            elapsedTime++;
            timerLabel.setText("Time: " + elapsedTime);
        });

        selectDifficulty();
        initializeGame();
        initializeButtons();
        setVisible(true);
        playBackgroundMusic("src/massobeats.wav");
    }

    private void selectDifficulty() {
        String[] options = {"Easy", "Medium", "Hard"};
        int choice = JOptionPane.showOptionDialog(this, "Select Difficulty", "Minesweeper",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);

        switch (choice) {
            case 0 -> {
                size = 8;
                minesCount = 10;
            }
            case 1 -> {
                size = 10;
                minesCount = 20;
            }
            case 2 -> {
                size = 12;
                minesCount = 30;
            }
            default -> {
                size = 8;
                minesCount = 10;
            }
        }
    }

    private void initializeGame() {
        board = new int[size][size];
        revealed = new boolean[size][size];
        mines = new boolean[size][size];
        flaggedState = new boolean[size][size];
        placeMines();
        calculateNumbers();
    }

    private void initializeButtons() {
        getContentPane().removeAll();
        setLayout(new BorderLayout());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(size, size));
        buttonPanel.setBackground(new Color(173, 216, 230));

        buttons = new JButton[size][size];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                buttons[i][j] = new JButton();
                buttons[i][j].setPreferredSize(new Dimension(50, 50));
                buttons[i][j].setFont(new Font("Courier New", Font.BOLD, 14));

                buttons[i][j].setBackground(new Color(255, 228, 225));
                buttons[i][j].setForeground(new Color(0, 0, 0));
                buttons[i][j].addActionListener(new ButtonClickListener(i, j));

                final int row = i;
                final int col = j;
                buttons[i][j].addMouseListener(new MouseAdapter() {
                    @Override
                    public void mousePressed(MouseEvent e) {
                        if (SwingUtilities.isRightMouseButton(e)) {
                            toggleFlag(row, col);
                        }
                    }
                });

                buttonPanel.add(buttons[i][j]);
            }
        }

        add(createControlPanel(), BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);

        revalidate();
        repaint();
    }

    private JPanel createControlPanel() {
        JPanel controlPanel = new JPanel(new BorderLayout());
        controlPanel.setBackground(new Color(173, 216, 230));

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(new Color(173, 216, 230));

        timerLabel = new JLabel("Time: 0");
        timerLabel.setFont(new Font("Courier New", Font.BOLD, 12));

        scoreLabel = new JLabel("Score: " + score);
        scoreLabel.setFont(new Font("Courier New", Font.BOLD, 12));

        oneUpMeterLabel = new JLabel("1UPs: " + oneUpCount);
        oneUpMeterLabel.setFont(new Font("Courier New", Font.BOLD, 12));
        oneUpMeterLabel.setForeground(new Color(0, 0, 0));

        leftPanel.add(timerLabel);
        leftPanel.add(scoreLabel);
        leftPanel.add(oneUpMeterLabel);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.setBackground(new Color(173, 216, 230));

        restartButton = new JButton("Restart");
        exitButton = new JButton("Exit");
        tutorialButton = new JButton("Tutorial");

        JButton hintButton = new JButton("Hint");
        hintButton.setFont(new Font("Courier New", Font.BOLD, 12));
        hintButton.addActionListener(e -> useHint());

        restartButton.setFont(new Font("Courier New", Font.BOLD, 12));
        exitButton.setFont(new Font("Courier New", Font.BOLD, 12));
        tutorialButton.setFont(new Font("Courier New", Font.BOLD, 12));

        restartButton.addActionListener(e -> restartGame());
        exitButton.addActionListener(e -> System.exit(0));
        tutorialButton.addActionListener(e -> showTutorial());

        rightPanel.add(restartButton);
        rightPanel.add(hintButton);
        rightPanel.add(tutorialButton);
        rightPanel.add(exitButton);

        controlPanel.add(leftPanel, BorderLayout.WEST);
        controlPanel.add(rightPanel, BorderLayout.EAST);

        return controlPanel;
    }

    private void showTutorial() {
        String tutorialMessage = """
                                 Minesweeper Tutorial:
                                 
                                 1. The objective of the game is to clear a grid of hidden mines without detonating any of them.
                                 2. Click on a square to reveal it. If it contains a mine, you lose the game.
                                 3. If a square does not contain a mine, it will display a number indicating how many mines are adjacent to it.
                                 4. Right-click on a square to place a flag to mark it as a suspected mine.
                                 5. You win the game by revealing all squares that do not contain mines.
                                 6. Use the 'Restart' button to start a new game at any time.
                                 7. Easy mode has 10 mines, Medium mode has 20, and Hard mode has 30 mines.""";
        JOptionPane.showMessageDialog(this, tutorialMessage, "How to Play", JOptionPane.INFORMATION_MESSAGE);
    }

    private void restartGame() {
        selectDifficulty();
        initializeGame();
        initializeButtons();

        elapsedTime = 0;
        score = 0;
        firstClick = true;
        oneUpCount = 0;
        timerLabel.setText("Time: 0");
        scoreLabel.setText("Score: " + score);
        oneUpMeterLabel.setText("1UPs: " + oneUpCount);

        timer.stop();

        gameOver = false;
        has1up = false;

        hintUsed = false;

        flaggedState = new boolean[size][size];
    }

    private void toggleFlag(int row, int col) {

        if (revealed[row][col]) {
            return;
        }

        JButton button = buttons[row][col];
        if (!revealed[row][col]) {

            ImageIcon flagIcon = new ImageIcon("src/flag.png");
            Image flagImage = flagIcon.getImage();
            Image scaledFlagImage = flagImage.getScaledInstance(button.getWidth(), button.getHeight(), Image.SCALE_SMOOTH);
            ImageIcon scaledFlagIcon = new ImageIcon(scaledFlagImage);

            if (button.getIcon() == null) {

                button.setIcon(scaledFlagIcon);
                button.setBackground(new Color(144, 238, 144));
                score += 100;
                flaggedState[row][col] = true;
            } else {

                button.setIcon(null);
                button.setBackground(new Color(255, 228, 225));
                score -= 100;
                flaggedState[row][col] = false;
            }

            scoreLabel.setText("Score: " + score);
        }
    }

    private void initializeFlaggedState() {

        flaggedState = new boolean[size][size];
    }

    private void useHint() {
        if (hintUsed) {
            JOptionPane.showMessageDialog(this, "You have already used your hint.", "Hint Used", JOptionPane.WARNING_MESSAGE);
            return;
        }

        hintUsed = true;

        ImageIcon mineIcon = new ImageIcon("src/mine.png");
        Image mineImage = mineIcon.getImage();
        Image scaledImage = mineImage.getScaledInstance(buttons[0][0].getWidth(), buttons[0][0].getHeight(), Image.SCALE_SMOOTH);
        ImageIcon scaledMineIcon = new ImageIcon(scaledImage);

        boolean[][] flagged = new boolean[size][size];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {

                flagged[i][j] = (buttons[i][j].getIcon() != null);
            }
        }

        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (mines[i][j] && !flagged[i][j]) {
                    buttons[i][j].setIcon(scaledMineIcon);
                    buttons[i][j].setBackground(new Color(255, 182, 193));
                }
            }
        }

        Timer hintTimer = new Timer(500, e -> {

            for (int i = 0; i < size; i++) {
                for (int j = 0; j < size; j++) {
                    if (mines[i][j] && !flagged[i][j]) {
                        buttons[i][j].setIcon(null);
                        buttons[i][j].setBackground(new Color(255, 228, 225));
                    }
                    if (flagged[i][j]) {

                        ImageIcon flagIcon = new ImageIcon("src/flag.png");
                        Image flagImage = flagIcon.getImage();
                        Image scaledFlagImage = flagImage.getScaledInstance(buttons[0][0].getWidth(), buttons[0][0].getHeight(), Image.SCALE_SMOOTH);
                        ImageIcon scaledFlagIcon = new ImageIcon(scaledFlagImage);
                        buttons[i][j].setIcon(scaledFlagIcon);
                        buttons[i][j].setBackground(new Color(144, 238, 144));
                    }
                }
            }
        });

        hintTimer.setRepeats(false);
        hintTimer.start();
    }

    private void placeMines() {
        Random rand = new Random();
        int count = 0;
        while (count < minesCount) {
            int x = rand.nextInt(size);
            int y = rand.nextInt(size);
            if (!mines[x][y]) {
                mines[x][y] = true;
                count++;
            }
        }
    }

    private void calculateNumbers() {
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (mines[i][j]) {
                    board[i][j] = -1;
                } else {
                    board[i][j] = countAdjacentMines(i, j);
                }
            }
        }
    }

    private int countAdjacentMines(int x, int y) {
        int count = 0;
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (isInBounds(x + i, y + j) && mines[x + i][y + j]) {
                    count++;
                }
            }
        }
        return count;
    }

    private boolean isInBounds(int x, int y) {
        return x >= 0 && x < size && y >= 0 && y < size;
    }

    private class ButtonClickListener implements ActionListener {

        private final int row;
        private final int col;

        public ButtonClickListener(int row, int col) {
            this.row = row;
            this.col = col;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (gameOver) {
                return;
            }

            if (flaggedState[row][col]) {
                return;
            }

            if (firstClick) {
                timer.start();
                firstClick = false;
            }

            ImageIcon mineIcon = new ImageIcon("src/mine.png");
            Image mineImage = mineIcon.getImage();
            Image scaledImage = mineImage.getScaledInstance(buttons[0][0].getWidth(), buttons[0][0].getHeight(), Image.SCALE_SMOOTH);
            ImageIcon scaledMineIcon = new ImageIcon(scaledImage);

            if (mines[row][col]) {
                if (oneUpCount > 0) {
                    oneUpCount--;
                    oneUpMeterLabel.setText("1UPs: " + oneUpCount);
                    buttons[row][col].setText("");
                    buttons[row][col].setIcon(scaledMineIcon);
                    JOptionPane.showMessageDialog(null, "You hit a mine, but your 1UP saved you!");
                    return;
                } else {

                    buttons[row][col].setText("");
                    buttons[row][col].setIcon(scaledMineIcon);
                    JOptionPane.showMessageDialog(null, "Game Over! You hit a mine.");
                    revealAllMines();
                    disableAllButtons();
                    timer.stop();

                    gameOver = true;
                    showEndGameScreen("Game Over! You hit a mine.");

                }
            } else {
                animatedReveal(row, col);
                checkWinCondition();
            }
        }
    }

    private ImageIcon loadImageIcon(String fileName) {
        ImageIcon icon = null;
        try {
            icon = new ImageIcon(getClass().getResource(fileName));
        } catch (Exception e) {
            System.err.println("Error loading image: " + e.getMessage());
        }
        return icon;
    }

    private void animatedReveal(int startX, int startY) {
        Queue<int[]> revealQueue = new LinkedList<>();
        revealQueue.add(new int[]{startX, startY});

        Timer revealTimer = new Timer(100, e -> {
            if (revealQueue.isEmpty()) {
                ((Timer) e.getSource()).stop();
                checkWinCondition();
                return;
            }

            int[] square = revealQueue.poll();
            int x = square[0];
            int y = square[1];

            if (isInBounds(x, y) && !revealed[x][y] && !mines[x][y]) {
                revealed[x][y] = true;
                buttons[x][y].setBackground(new Color(240, 240, 240));

                score += 50;
                scoreLabel.setText("Score: " + score);

                if (board[x][y] > 0) {
                    buttons[x][y].setText(String.valueOf(board[x][y]));
                } else if (board[x][y] == 0) {

                    for (int i = -1; i <= 1; i++) {
                        for (int j = -1; j <= 1; j++) {
                            if (isInBounds(x + i, y + j) && !revealed[x + i][y + j]) {
                                revealQueue.add(new int[]{x + i, y + j});
                            }
                        }
                    }
                }

                if (board[x][y] == 0 && new Random().nextInt(10) == 0) {
                    trigger1upPowerUp();
                }
            }
        });

        revealTimer.start();
    }

    private void trigger1upPowerUp() {
        if (oneUpCount < 3) {
            oneUpCount++;
            oneUpMeterLabel.setText("1UPs: " + oneUpCount);
            JOptionPane.showMessageDialog(this, "1UP Power-Up! You now have an extra life.");
        }
    }

    private void revealAllMines() {

        ImageIcon mineIcon = new ImageIcon("src/mine.png");
        Image mineImage = mineIcon.getImage();
        Image scaledImage = mineImage.getScaledInstance(buttons[0][0].getWidth(), buttons[0][0].getHeight(), Image.SCALE_SMOOTH);
        ImageIcon scaledMineIcon = new ImageIcon(scaledImage);

        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (mines[i][j]) {
                    buttons[i][j].setIcon(scaledMineIcon);
                    buttons[i][j].setBackground(new Color(255, 182, 193));
                }
            }
        }
    }

    private void disableAllButtons() {
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                buttons[i][j].setEnabled(false);
            }
        }
    }

    private void checkWinCondition() {
        int revealedCount = 0;
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (revealed[i][j]) {
                    revealedCount++;
                }
            }
        }

        if (revealedCount == size * size - minesCount) {
            JOptionPane.showMessageDialog(this, "You win! You cleared all mines.");
            disableAllButtons();
            timer.stop();
        }
    }

    private void showEndGameScreen(String message) {
        String endMessage = message + "\n\n" +
                            "Final Score: " + score + "\n" +
                            "Time Elapsed: " + elapsedTime + " seconds";
        JOptionPane.showMessageDialog(this, endMessage, "Game Over", JOptionPane.INFORMATION_MESSAGE);
        disableAllButtons();
    }
    

    private void playBackgroundMusic(String filePath) {
        try {
            File musicFile = new File(filePath);
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(musicFile);
            musicClip = AudioSystem.getClip();
            musicClip.open(audioStream);
            musicClip.loop(Clip.LOOP_CONTINUOUSLY);
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.err.println("Error playing background music: " + e.getMessage());
        }
    }

    private void stopBackgroundMusic() {
        if (musicClip != null && musicClip.isRunning()) {
            musicClip.stop();
        }
    }

    @Override
    public void dispose() {
        stopBackgroundMusic();
        super.dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Minesweeper::new);
    }
}
