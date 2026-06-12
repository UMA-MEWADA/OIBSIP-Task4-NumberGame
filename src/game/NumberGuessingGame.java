package game;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

/**
 * Number Guessing Game
 * OIBSIP Internship Task 2
 * Author: Uma Mewada
 */
public class NumberGuessingGame extends JFrame {

    // Colors
    private static final Color DARK_BG  = new Color(15, 23, 42);
    private static final Color CARD_BG  = new Color(30, 41, 59);
    private static final Color GREEN    = new Color(34, 197, 94);
    private static final Color RED      = new Color(239, 68, 68);
    private static final Color BLUE     = new Color(59, 130, 246);
    private static final Color GOLD     = new Color(234, 179, 8);
    private static final Color PURPLE   = new Color(139, 92, 246);
    private static final Color WHITE    = Color.WHITE;
    private static final Color GRAY     = new Color(148, 163, 184);
    private static final Color ORANGE   = new Color(249, 115, 22);

    // Game variables
    private int secretNumber;
    private int attemptsLeft;
    private int totalScore;
    private int currentRound;
    private int totalRounds = 3;
    private static final int MAX_ATTEMPTS = 7;
    private static final int MIN_NUM = 1;
    private static final int MAX_NUM = 100;
    private boolean gameOver = false;

    // UI components
    private JLabel roundLabel, scoreLabel, attemptsLabel;
    private JLabel hintLabel, rangeLabel, resultLabel;
    private JTextField guessField;
    private JButton guessBtn, newRoundBtn, newGameBtn;
    private JPanel attemptsPanel;
    private JProgressBar progressBar;
    private JLabel secretReveal;
    private JList<String> historyList;
    private DefaultListModel<String> historyModel;

    private Random random = new Random();

    public NumberGuessingGame() {
        initUI();
        startNewGame();
    }

    private void initUI() {
        setTitle("Number Guessing Game — OIBSIP Task 2 — Uma Mewada");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(580, 700);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel main = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, DARK_BG, 0, getHeight(), new Color(10, 20, 50)));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        // ── HEADER ──────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(20, 30, 55));
        header.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 2, 0, GOLD),
            new EmptyBorder(12, 20, 12, 20)
        ));

        JLabel titleLbl = new JLabel("🎮  NUMBER GUESSING GAME");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLbl.setForeground(GOLD);

        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        headerRight.setOpaque(false);

        roundLabel = new JLabel("Round: 1/3");
        roundLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        roundLabel.setForeground(WHITE);

        scoreLabel = new JLabel("Score: 0");
        scoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        scoreLabel.setForeground(GOLD);

        headerRight.add(roundLabel);
        headerRight.add(scoreLabel);
        header.add(titleLbl, BorderLayout.WEST);
        header.add(headerRight, BorderLayout.EAST);

        // ── GAME AREA ────────────────────────────────────────
        JPanel gameArea = new JPanel();
        gameArea.setLayout(new BoxLayout(gameArea, BoxLayout.Y_AXIS));
        gameArea.setOpaque(false);
        gameArea.setBorder(new EmptyBorder(16, 20, 10, 20));

        // Range info
        JPanel rangeBadge = new JPanel(new FlowLayout(FlowLayout.CENTER));
        rangeBadge.setOpaque(false);
        rangeLabel = new JLabel("Guess a number between 1 and 100");
        rangeLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        rangeLabel.setForeground(BLUE);
        rangeBadge.add(rangeLabel);

        // Question mark visual
        JPanel questionCard = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(60, 30, 130), getWidth(), getHeight(), new Color(30, 20, 80)));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            }
        };
        questionCard.setPreferredSize(new Dimension(140, 100));
        questionCard.setMaximumSize(new Dimension(140, 100));
        questionCard.setLayout(new GridBagLayout());
        questionCard.setOpaque(false);
        questionCard.setAlignmentX(Component.CENTER_ALIGNMENT);

        secretReveal = new JLabel("?");
        secretReveal.setFont(new Font("Segoe UI", Font.BOLD, 52));
        secretReveal.setForeground(GOLD);
        questionCard.add(secretReveal);

        // Hint label
        hintLabel = new JLabel("Enter your guess below!", SwingConstants.CENTER);
        hintLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        hintLabel.setForeground(WHITE);
        hintLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Result label
        resultLabel = new JLabel(" ", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        resultLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Attempts progress
        JPanel attemptsInfoRow = new JPanel(new BorderLayout());
        attemptsInfoRow.setOpaque(false);
        attemptsLabel = new JLabel("Attempts left: " + MAX_ATTEMPTS);
        attemptsLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        attemptsLabel.setForeground(GREEN);

        JLabel maxAttempts = new JLabel("Max: " + MAX_ATTEMPTS);
        maxAttempts.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        maxAttempts.setForeground(GRAY);
        attemptsInfoRow.add(attemptsLabel, BorderLayout.WEST);
        attemptsInfoRow.add(maxAttempts, BorderLayout.EAST);

        progressBar = new JProgressBar(0, MAX_ATTEMPTS);
        progressBar.setValue(MAX_ATTEMPTS);
        progressBar.setStringPainted(false);
        progressBar.setForeground(GREEN);
        progressBar.setBackground(new Color(40, 55, 80));
        progressBar.setBorder(null);
        progressBar.setPreferredSize(new Dimension(0, 10));

        // Guess input area
        JPanel inputCard = new JPanel();
        inputCard.setLayout(new BoxLayout(inputCard, BoxLayout.Y_AXIS));
        inputCard.setBackground(CARD_BG);
        inputCard.setBorder(new CompoundBorder(
            new LineBorder(new Color(139, 92, 246, 80), 1, true),
            new EmptyBorder(16, 20, 16, 20)
        ));
        inputCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel guessLbl = new JLabel("Your Guess:");
        guessLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        guessLbl.setForeground(GRAY);
        guessLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        guessField = new JTextField();
        guessField.setBackground(new Color(20, 30, 55));
        guessField.setForeground(WHITE);
        guessField.setCaretColor(GOLD);
        guessField.setFont(new Font("Segoe UI", Font.BOLD, 20));
        guessField.setHorizontalAlignment(JTextField.CENTER);
        guessField.setBorder(new CompoundBorder(
            new LineBorder(new Color(139, 92, 246, 100), 1, true),
            new EmptyBorder(10, 12, 10, 12)
        ));
        guessField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        guessField.setAlignmentX(Component.LEFT_ALIGNMENT);
        guessField.addActionListener(e -> makeGuess());

        // Number pad buttons
        JPanel numPad = new JPanel(new GridLayout(1, 5, 8, 0));
        numPad.setOpaque(false);
        numPad.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        numPad.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (int n : new int[]{10, 25, 50, 75, 100}) {
            JButton nb = quickNumBtn(n);
            numPad.add(nb);
        }

        guessBtn = makeButton("🎯  GUESS!", PURPLE, WHITE);
        guessBtn.addActionListener(e -> makeGuess());
        guessBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

        inputCard.add(guessLbl);
        inputCard.add(Box.createVerticalStrut(6));
        inputCard.add(guessField);
        inputCard.add(Box.createVerticalStrut(8));
        inputCard.add(new JLabel("Quick pick:") {{
            setFont(new Font("Segoe UI", Font.PLAIN, 11));
            setForeground(GRAY);
            setAlignmentX(Component.LEFT_ALIGNMENT);
        }});
        inputCard.add(Box.createVerticalStrut(4));
        inputCard.add(numPad);
        inputCard.add(Box.createVerticalStrut(10));
        inputCard.add(guessBtn);

        // History panel
        JPanel historyCard = new JPanel(new BorderLayout());
        historyCard.setBackground(CARD_BG);
        historyCard.setBorder(new CompoundBorder(
            new LineBorder(new Color(59, 130, 246, 60), 1, true),
            new EmptyBorder(10, 12, 10, 12)
        ));
        historyCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel histTitle = new JLabel("📜  Guess History");
        histTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        histTitle.setForeground(BLUE);
        historyModel = new DefaultListModel<>();
        historyList = new JList<>(historyModel);
        historyList.setBackground(new Color(20, 30, 50));
        historyList.setForeground(WHITE);
        historyList.setFont(new Font("Courier New", Font.PLAIN, 12));
        historyList.setFixedCellHeight(24);
        historyList.setBorder(null);
        JScrollPane histScroll = new JScrollPane(historyList);
        histScroll.setBorder(null);
        histScroll.setPreferredSize(new Dimension(0, 70));
        histScroll.setBackground(new Color(20, 30, 50));

        historyCard.add(histTitle, BorderLayout.NORTH);
        historyCard.add(histScroll, BorderLayout.CENTER);

        // Action buttons
        JPanel actionBtns = new JPanel(new GridLayout(1, 2, 12, 0));
        actionBtns.setOpaque(false);
        actionBtns.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        actionBtns.setAlignmentX(Component.LEFT_ALIGNMENT);

        newRoundBtn = makeButton("▶  Next Round", BLUE, WHITE);
        newRoundBtn.setVisible(false);
        newRoundBtn.addActionListener(e -> startNewRound());

        newGameBtn = makeButton("🔄  New Game", GREEN, DARK_BG);
        newGameBtn.addActionListener(e -> startNewGame());

        actionBtns.add(newRoundBtn);
        actionBtns.add(newGameBtn);

        // Assemble game area
        gameArea.add(rangeBadge);
        gameArea.add(Box.createVerticalStrut(8));
        questionCard.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel qWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        qWrapper.setOpaque(false);
        qWrapper.add(questionCard);
        gameArea.add(qWrapper);

        gameArea.add(Box.createVerticalStrut(8));
        hintLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        gameArea.add(hintLabel);
        resultLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        gameArea.add(resultLabel);
        gameArea.add(Box.createVerticalStrut(10));
        attemptsInfoRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        gameArea.add(attemptsInfoRow);
        gameArea.add(Box.createVerticalStrut(4));
        progressBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        gameArea.add(progressBar);
        gameArea.add(Box.createVerticalStrut(12));
        gameArea.add(inputCard);
        gameArea.add(Box.createVerticalStrut(10));
        gameArea.add(historyCard);
        gameArea.add(Box.createVerticalStrut(10));
        gameArea.add(actionBtns);

        JScrollPane scrollPane = new JScrollPane(gameArea);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        main.add(header, BorderLayout.NORTH);
        main.add(scrollPane, BorderLayout.CENTER);
        setContentPane(main);
    }

    // ── GAME LOGIC ───────────────────────────────────────────

    private void startNewGame() {
        totalScore = 0;
        currentRound = 1;
        gameOver = false;
        historyModel.clear();
        startNewRound();
        updateHeader();
    }

    private void startNewRound() {
        secretNumber = random.nextInt(MAX_NUM - MIN_NUM + 1) + MIN_NUM;
        attemptsLeft = MAX_ATTEMPTS;
        historyModel.clear();
        gameOver = false;

        guessField.setText("");
        guessField.setEnabled(true);
        guessBtn.setEnabled(true);
        newRoundBtn.setVisible(false);
        secretReveal.setText("?");
        secretReveal.setForeground(GOLD);

        hintLabel.setText("I'm thinking of a number between " + MIN_NUM + " and " + MAX_NUM + "!");
        hintLabel.setForeground(WHITE);
        resultLabel.setText(" ");
        rangeLabel.setText("Range: " + MIN_NUM + " — " + MAX_NUM);

        progressBar.setValue(MAX_ATTEMPTS);
        progressBar.setForeground(GREEN);
        attemptsLabel.setText("Attempts left: " + attemptsLeft);
        attemptsLabel.setForeground(GREEN);

        updateHeader();
    }

    private void makeGuess() {
        if (gameOver) return;

        String input = guessField.getText().trim();
        if (input.isEmpty()) {
            shake();
            return;
        }

        int guess;
        try {
            guess = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            hintLabel.setText("⚠ Please enter a valid number!");
            hintLabel.setForeground(ORANGE);
            guessField.setText("");
            return;
        }

        if (guess < MIN_NUM || guess > MAX_NUM) {
            hintLabel.setText("⚠ Number must be between " + MIN_NUM + " and " + MAX_NUM + "!");
            hintLabel.setForeground(ORANGE);
            guessField.setText("");
            return;
        }

        attemptsLeft--;
        progressBar.setValue(attemptsLeft);

        // Update progress bar color
        if (attemptsLeft <= 2) progressBar.setForeground(RED);
        else if (attemptsLeft <= 4) progressBar.setForeground(ORANGE);
        else progressBar.setForeground(GREEN);

        attemptsLabel.setText("Attempts left: " + attemptsLeft);
        if (attemptsLeft <= 2) attemptsLabel.setForeground(RED);
        else if (attemptsLeft <= 4) attemptsLabel.setForeground(ORANGE);
        else attemptsLabel.setForeground(GREEN);

        if (guess == secretNumber) {
            // Correct!
            int points = calculatePoints(attemptsLeft);
            totalScore += points;
            secretReveal.setText("" + secretNumber);
            secretReveal.setForeground(GREEN);
            hintLabel.setText("🎉 CORRECT! You got it in " + (MAX_ATTEMPTS - attemptsLeft) + " attempts!");
            hintLabel.setForeground(GREEN);
            resultLabel.setText("+" + points + " points earned!");
            resultLabel.setForeground(GOLD);
            historyModel.addElement("✅ Guess " + guess + " — CORRECT! +" + points + " pts");
            endRound(true);
        } else if (attemptsLeft == 0) {
            // Out of attempts
            secretReveal.setText("" + secretNumber);
            secretReveal.setForeground(RED);
            hintLabel.setText("😔 Out of attempts! The number was " + secretNumber);
            hintLabel.setForeground(RED);
            resultLabel.setText("Better luck next round!");
            resultLabel.setForeground(ORANGE);
            historyModel.addElement("❌ Guess " + guess + " — Out of attempts! Answer: " + secretNumber);
            endRound(false);
        } else if (guess < secretNumber) {
            hintLabel.setText("📈 Too LOW! Try a higher number.");
            hintLabel.setForeground(BLUE);
            resultLabel.setText("Your guess " + guess + " is LOWER than the secret number!");
            resultLabel.setForeground(BLUE);
            historyModel.addElement("🔼 Guess " + guess + " — Too LOW (" + attemptsLeft + " left)");
            rangeLabel.setText("Range: " + (guess + 1) + " — " + MAX_NUM + " (updated hint)");
        } else {
            hintLabel.setText("📉 Too HIGH! Try a lower number.");
            hintLabel.setForeground(ORANGE);
            resultLabel.setText("Your guess " + guess + " is HIGHER than the secret number!");
            resultLabel.setForeground(ORANGE);
            historyModel.addElement("🔽 Guess " + guess + " — Too HIGH (" + attemptsLeft + " left)");
            rangeLabel.setText("Range: " + MIN_NUM + " — " + (guess - 1) + " (updated hint)");
        }

        guessField.setText("");
        updateHeader();
        historyList.ensureIndexIsVisible(historyModel.size() - 1);
    }

    private void endRound(boolean won) {
        gameOver = true;
        guessField.setEnabled(false);
        guessBtn.setEnabled(false);

        if (currentRound < totalRounds) {
            newRoundBtn.setText("▶  Round " + (currentRound + 1) + " →");
            newRoundBtn.setVisible(true);
            currentRound++;
        } else {
            // Game finished — show final score
            showFinalScore();
        }
    }

    private void showFinalScore() {
        String grade;
        Color gradeColor;
        if (totalScore >= 200) { grade = "🏆 EXCELLENT!"; gradeColor = GOLD; }
        else if (totalScore >= 120) { grade = "🥈 GOOD!"; gradeColor = GREEN; }
        else if (totalScore >= 60) { grade = "🥉 AVERAGE"; gradeColor = BLUE; }
        else { grade = "😔 BETTER LUCK NEXT TIME"; gradeColor = GRAY; }

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(DARK_BG);
        panel.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel gameOverLbl = new JLabel("🎮  GAME OVER!", SwingConstants.CENTER);
        gameOverLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        gameOverLbl.setForeground(GOLD);
        gameOverLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel scoreLbl = new JLabel("Final Score: " + totalScore + " points", SwingConstants.CENTER);
        scoreLbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        scoreLbl.setForeground(WHITE);
        scoreLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel gradeLbl = new JLabel(grade, SwingConstants.CENTER);
        gradeLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        gradeLbl.setForeground(gradeColor);
        gradeLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel roundsLbl = new JLabel("Rounds played: " + totalRounds, SwingConstants.CENTER);
        roundsLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        roundsLbl.setForeground(GRAY);
        roundsLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(gameOverLbl);
        panel.add(Box.createVerticalStrut(12));
        panel.add(scoreLbl);
        panel.add(Box.createVerticalStrut(8));
        panel.add(gradeLbl);
        panel.add(Box.createVerticalStrut(6));
        panel.add(roundsLbl);

        JOptionPane.showMessageDialog(this, panel, "Game Over!", JOptionPane.PLAIN_MESSAGE);
    }

    private int calculatePoints(int attemptsRemaining) {
        // More points for fewer attempts used
        switch (attemptsRemaining) {
            case 6: return 100; // Got it in 1 attempt!
            case 5: return 80;
            case 4: return 60;
            case 3: return 40;
            case 2: return 30;
            case 1: return 20;
            default: return 10;
        }
    }

    private void updateHeader() {
        roundLabel.setText("Round: " + Math.min(currentRound, totalRounds) + "/" + totalRounds);
        scoreLabel.setText("Score: " + totalScore);
    }

    // ── HELPERS ──────────────────────────────────────────────

    private JButton quickNumBtn(int num) {
        JButton btn = new JButton(String.valueOf(num)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? new Color(50, 65, 100) : new Color(35, 50, 80));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                g2.dispose(); super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(GRAY);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> { guessField.setText(String.valueOf(num)); guessField.requestFocus(); });
        return btn;
    }

    private JButton makeButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? bg.darker() : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose(); super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(fg);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    private void shake() {
        Point orig = getLocation();
        Timer timer = new Timer(30, null);
        int[] count = {0};
        int[] offsets = {-8, 8, -6, 6, -3, 3, 0};
        timer.addActionListener(e -> {
            if (count[0] < offsets.length) setLocation(orig.x + offsets[count[0]++], orig.y);
            else { timer.stop(); setLocation(orig); }
        });
        timer.start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new NumberGuessingGame().setVisible(true));
    }
}
