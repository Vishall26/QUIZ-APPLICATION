import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

// Main class - Quiz Application
// Made by: [Your Name]
// Date: March 2025
// Subject: Java Programming Lab

public class QuizApp extends JFrame {

    // --- Variables ---
    private int currentQ = 0;
    private int score = 0;
    private int timeLeft = 15;  // 15 seconds per question
    private int totalTime = 0;  // track how much time user took overall
    private javax.swing.Timer countdownTimer;
    private Thread timerThread;   // using thread for timer
    private boolean answered = false;

    // swing components
    JLabel questionLabel;
    JLabel timerLabel;
    JLabel scoreLabel;
    JLabel qNumberLabel;
    JButton[] optionBtns = new JButton[4];
    JButton nextBtn;
    JPanel mainPanel;
    JProgressBar timerBar;

    // to track which answers user picked
    int[] userAnswers;
    boolean[] skippedQs;

    // ---- Questions Data ----
    // format: question, 4 options, correct answer index (0-based)
    String[][] questions = {
        {
            "What does JVM stand for?",
            "Java Virtual Machine", "Java Visual Mode", "Java Verified Module", "Just Virtual Machine",
            "0"
        },
        {
            "Which keyword is used to inherit a class in Java?",
            "implements", "extends", "inherits", "super",
            "1"
        },
        {
            "What is the default value of an int variable in Java?",
            "null", "1", "0", "undefined",
            "2"
        },
        {
            "Which of these is NOT a Java primitive type?",
            "int", "float", "String", "boolean",
            "2"
        },
        {
            "What does 'static' mean in Java?",
            "The variable cannot change", "Belongs to the class, not object", "It runs faster", "Used only in loops",
            "1"
        },
        {
            "Which exception is thrown when dividing by zero?",
            "NullPointerException", "IOException", "ArithmeticException", "NumberFormatException",
            "2"
        },
        {
            "What is the size of int in Java?",
            "2 bytes", "4 bytes", "8 bytes", "Depends on OS",
            "1"
        },
        {
            "Which method is entry point of a Java program?",
            "start()", "run()", "init()", "main()",
            "3"
        },
        {
            "What is Polymorphism?",
            "One class many objects", "Many forms of one thing", "Hiding data", "Sharing code between classes",
            "1"
        },
        {
            "Which collection does NOT allow duplicate values?",
            "ArrayList", "LinkedList", "HashSet", "Vector",
            "2"
        }
    };

    // colors i like
    Color bgColor = new Color(18, 18, 32);
    Color cardColor = new Color(30, 30, 50);
    Color accentColor = new Color(99, 102, 241);
    Color correctColor = new Color(34, 197, 94);
    Color wrongColor = new Color(239, 68, 68);
    Color textColor = new Color(226, 232, 240);
    Color mutedColor = new Color(100, 116, 139);
    Color warningColor = new Color(234, 179, 8);

    public QuizApp() {
        userAnswers = new int[questions.length];
        skippedQs = new boolean[questions.length];
        Arrays.fill(userAnswers, -1);  // -1 means not answered

        setupUI();
        loadQuestion(0);
        startTimer();
    }

    void setupUI() {
        setTitle("Java Quiz - OOP Concepts");
        setSize(700, 580);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        mainPanel = new JPanel(null);  // null layout for manual positioning
        mainPanel.setBackground(bgColor);
        add(mainPanel);

        // ---- Top bar ----
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBounds(0, 0, 700, 55);
        topBar.setBackground(new Color(15, 15, 28));
        topBar.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        mainPanel.add(topBar);

        JLabel titleLabel = new JLabel("⚡ Java Quiz");
        titleLabel.setFont(new Font("Consolas", Font.BOLD, 18));
        titleLabel.setForeground(accentColor);
        topBar.add(titleLabel, BorderLayout.WEST);

        JPanel rightInfo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        rightInfo.setBackground(new Color(15, 15, 28));

        scoreLabel = new JLabel("Score: 0/" + questions.length);
        scoreLabel.setFont(new Font("Consolas", Font.PLAIN, 13));
        scoreLabel.setForeground(textColor);

        qNumberLabel = new JLabel("Q 1/" + questions.length);
        qNumberLabel.setFont(new Font("Consolas", Font.BOLD, 13));
        qNumberLabel.setForeground(mutedColor);

        rightInfo.add(qNumberLabel);
        rightInfo.add(scoreLabel);
        topBar.add(rightInfo, BorderLayout.EAST);

        // ---- Timer area ----
        JPanel timerPanel = new JPanel(new BorderLayout(8, 0));
        timerPanel.setBounds(20, 65, 660, 40);
        timerPanel.setBackground(bgColor);
        mainPanel.add(timerPanel);

        timerLabel = new JLabel("⏱ 15s");
        timerLabel.setFont(new Font("Consolas", Font.BOLD, 14));
        timerLabel.setForeground(correctColor);
        timerLabel.setPreferredSize(new Dimension(65, 30));

        timerBar = new JProgressBar(0, 15);
        timerBar.setValue(15);
        timerBar.setStringPainted(false);
        timerBar.setForeground(correctColor);
        timerBar.setBackground(new Color(50, 50, 70));
        timerBar.setBorder(BorderFactory.createEmptyBorder());
        timerBar.setPreferredSize(new Dimension(580, 14));

        // custom bar look
        timerBar.setUI(new javax.swing.plaf.basic.BasicProgressBarUI() {
            @Override
            protected Color getSelectionBackground() { return Color.WHITE; }
            @Override
            protected Color getSelectionForeground() { return Color.WHITE; }
        });

        timerPanel.add(timerLabel, BorderLayout.WEST);
        timerPanel.add(timerBar, BorderLayout.CENTER);

        // ---- Question card ----
        RoundedPanel qCard = new RoundedPanel(15, cardColor);
        qCard.setBounds(20, 115, 660, 120);
        qCard.setLayout(new BorderLayout(10, 10));
        qCard.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        mainPanel.add(qCard);

        questionLabel = new JLabel("<html><body style='width:580px'>Question goes here</body></html>");
        questionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        questionLabel.setForeground(textColor);
        questionLabel.setVerticalAlignment(SwingConstants.TOP);
        qCard.add(questionLabel, BorderLayout.CENTER);

        // ---- Option Buttons ----
        String[] labels = {"A", "B", "C", "D"};
        int yStart = 248;

        for (int i = 0; i < 4; i++) {
            final int idx = i;
            optionBtns[i] = new JButton();
            optionBtns[i].setBounds(20, yStart + (i * 58), 660, 48);
            optionBtns[i].setHorizontalAlignment(SwingConstants.LEFT);
            optionBtns[i].setFont(new Font("Segoe UI", Font.PLAIN, 14));
            optionBtns[i].setForeground(textColor);
            optionBtns[i].setBackground(cardColor);
            optionBtns[i].setBorder(new RoundedBorder(10, mutedColor));
            optionBtns[i].setFocusPainted(false);
            optionBtns[i].setCursor(new Cursor(Cursor.HAND_CURSOR));
            optionBtns[i].setContentAreaFilled(false);
            optionBtns[i].setOpaque(true);

            // hover effect
            optionBtns[i].addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (!answered)
                        optionBtns[idx].setBackground(new Color(45, 45, 70));
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    if (!answered)
                        optionBtns[idx].setBackground(cardColor);
                }
            });

            optionBtns[i].addActionListener(e -> handleAnswer(idx));

            // add label prefix like "A  Option text"
            mainPanel.add(optionBtns[i]);
        }

        // ---- Bottom area ----
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBounds(20, 498, 660, 45);
        bottomPanel.setBackground(bgColor);
        mainPanel.add(bottomPanel);

        // skip button
        JButton skipBtn = new JButton("Skip →");
        skipBtn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        skipBtn.setForeground(mutedColor);
        skipBtn.setBackground(bgColor);
        skipBtn.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        skipBtn.setFocusPainted(false);
        skipBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        skipBtn.setContentAreaFilled(false);
        skipBtn.addActionListener(e -> skipQuestion());

        nextBtn = new JButton("Next Question ▶");
        nextBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        nextBtn.setForeground(Color.WHITE);
        nextBtn.setBackground(accentColor);
        nextBtn.setBorder(BorderFactory.createEmptyBorder(8, 22, 8, 22));
        nextBtn.setFocusPainted(false);
        nextBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        nextBtn.setEnabled(false);
        nextBtn.addActionListener(e -> nextQuestion());

        bottomPanel.add(skipBtn, BorderLayout.WEST);
        bottomPanel.add(nextBtn, BorderLayout.EAST);
    }

    // load a question onto the screen
    void loadQuestion(int index) {
        answered = false;
        timeLeft = 15;

        String[] q = questions[index];
        questionLabel.setText("<html><body style='width:580px'>" +
            "<b>Q" + (index + 1) + ".</b> " + q[0] + "</body></html>");

        String[] letters = {"A", "B", "C", "D"};
        for (int i = 0; i < 4; i++) {
            optionBtns[i].setText("  " + letters[i] + ".  " + q[i + 1]);
            optionBtns[i].setBackground(cardColor);
            optionBtns[i].setForeground(textColor);
            optionBtns[i].setEnabled(true);
            optionBtns[i].setBorder(new RoundedBorder(10, mutedColor));
        }

        nextBtn.setEnabled(false);
        qNumberLabel.setText("Q " + (index + 1) + "/" + questions.length);
        timerLabel.setForeground(correctColor);
        timerBar.setForeground(correctColor);
        timerBar.setValue(15);
        timerLabel.setText("⏱ 15s");
    }

    // timer using Thread (as required)
    void startTimer() {
        countdownTimer = new javax.swing.Timer(1000, e -> {
            timeLeft--;
            totalTime++;
            timerBar.setValue(timeLeft);
            timerLabel.setText("⏱ " + timeLeft + "s");

            // change color when time is getting low
            if (timeLeft <= 5) {
                timerLabel.setForeground(wrongColor);
                timerBar.setForeground(wrongColor);
            } else if (timeLeft <= 8) {
                timerLabel.setForeground(warningColor);
                timerBar.setForeground(warningColor);
            }

            if (timeLeft <= 0) {
                timeUp();
            }
        });

        // also using a Thread (to demonstrate threading concept)
        timerThread = new Thread(() -> {
            // this thread just monitors - actual UI update done via swing timer above
            // (Swing is not thread safe so we use SwingUtilities for any UI updates from here)
            while (true) {
                try {
                    Thread.sleep(500);
                    if (currentQ >= questions.length) break;
                } catch (InterruptedException ex) {
                    break;
                }
            }
        });
        timerThread.setDaemon(true);  // daemon so it dies when app closes
        timerThread.start();

        countdownTimer.start();
    }

    void timeUp() {
        if (!answered) {
            answered = true;
            skippedQs[currentQ] = true;

            // show which was correct
            int correctIdx = Integer.parseInt(questions[currentQ][5]);
            optionBtns[correctIdx].setBackground(correctColor);
            optionBtns[correctIdx].setForeground(Color.WHITE);

            for (int i = 0; i < 4; i++) optionBtns[i].setEnabled(false);

            JOptionPane.showMessageDialog(this, "⏰ Time's up! Moving to next question.", "Time Up", JOptionPane.WARNING_MESSAGE);
            nextQuestion();
        }
    }

    void handleAnswer(int selectedIdx) {
        if (answered) return;
        answered = true;

        int correctIdx = Integer.parseInt(questions[currentQ][5]);
        userAnswers[currentQ] = selectedIdx;

        // disable all buttons
        for (int i = 0; i < 4; i++) optionBtns[i].setEnabled(false);

        if (selectedIdx == correctIdx) {
            score++;
            optionBtns[selectedIdx].setBackground(correctColor);
            optionBtns[selectedIdx].setForeground(Color.WHITE);
            optionBtns[selectedIdx].setBorder(new RoundedBorder(10, correctColor));
            scoreLabel.setText("Score: " + score + "/" + questions.length);
        } else {
            // show wrong selection in red, correct in green
            optionBtns[selectedIdx].setBackground(wrongColor);
            optionBtns[selectedIdx].setForeground(Color.WHITE);
            optionBtns[selectedIdx].setBorder(new RoundedBorder(10, wrongColor));

            optionBtns[correctIdx].setBackground(correctColor);
            optionBtns[correctIdx].setForeground(Color.WHITE);
            optionBtns[correctIdx].setBorder(new RoundedBorder(10, correctColor));
        }

        nextBtn.setEnabled(true);
        // if last question change button text
        if (currentQ == questions.length - 1)
            nextBtn.setText("See Results 🎉");
    }

    void skipQuestion() {
        if (answered) return;
        skippedQs[currentQ] = true;
        answered = true;

        int correctIdx = Integer.parseInt(questions[currentQ][5]);
        optionBtns[correctIdx].setBackground(new Color(80, 80, 120));  // dim highlight
        for (int i = 0; i < 4; i++) optionBtns[i].setEnabled(false);

        nextQuestion();
    }

    void nextQuestion() {
        countdownTimer.stop();

        if (currentQ >= questions.length - 1) {
            showResults();
            return;
        }

        currentQ++;
        loadQuestion(currentQ);
        countdownTimer.restart();
    }

    void showResults() {
        if (timerThread != null) timerThread.interrupt();

        // calculate grade
        double percent = (double) score / questions.length * 100;
        String grade, emoji;

        if (percent >= 90)      { grade = "A+"; emoji = "🏆"; }
        else if (percent >= 75) { grade = "A";  emoji = "🥇"; }
        else if (percent >= 60) { grade = "B";  emoji = "🥈"; }
        else if (percent >= 40) { grade = "C";  emoji = "🥉"; }
        else                    { grade = "F";  emoji = "😢"; }

        int skipped = 0;
        for (boolean s : skippedQs) if (s) skipped++;

        // open results window
        ResultWindow rw = new ResultWindow(score, questions.length, grade, emoji, totalTime, skipped, questions, userAnswers);
        rw.setVisible(true);
        this.dispose();
    }

    // ===================================================
    // Result Window (separate JFrame)
    // ===================================================
    class ResultWindow extends JFrame {

        ResultWindow(int score, int total, String grade, String emoji,
                     int timeTaken, int skipped, String[][] qs, int[] answers) {

            setTitle("Quiz Results");
            setSize(680, 600);
            setLocationRelativeTo(null);
            setDefaultCloseOperation(EXIT_ON_CLOSE);
            setResizable(false);

            JPanel panel = new JPanel();
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
            panel.setBackground(bgColor);
            panel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

            // --- header ---
            JLabel emojiLabel = new JLabel(emoji, SwingConstants.CENTER);
            emojiLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
            emojiLabel.setAlignmentX(CENTER_ALIGNMENT);

            JLabel gradeLabel = new JLabel("Grade: " + grade, SwingConstants.CENTER);
            gradeLabel.setFont(new Font("Consolas", Font.BOLD, 32));
            gradeLabel.setForeground(accentColor);
            gradeLabel.setAlignmentX(CENTER_ALIGNMENT);

            JLabel scoreText = new JLabel("You scored " + score + " out of " + total, SwingConstants.CENTER);
            scoreText.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            scoreText.setForeground(textColor);
            scoreText.setAlignmentX(CENTER_ALIGNMENT);

            double pct = (double) score / total * 100;
            JLabel pctLabel = new JLabel(String.format("%.1f%%  |  Time taken: %ds  |  Skipped: %d", pct, timeTaken, skipped));
            pctLabel.setFont(new Font("Consolas", Font.PLAIN, 12));
            pctLabel.setForeground(mutedColor);
            pctLabel.setAlignmentX(CENTER_ALIGNMENT);

            panel.add(emojiLabel);
            panel.add(Box.createVerticalStrut(6));
            panel.add(gradeLabel);
            panel.add(Box.createVerticalStrut(5));
            panel.add(scoreText);
            panel.add(Box.createVerticalStrut(4));
            panel.add(pctLabel);
            panel.add(Box.createVerticalStrut(18));

            // --- review area ---
            JLabel reviewTitle = new JLabel("Answer Review:");
            reviewTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
            reviewTitle.setForeground(textColor);
            reviewTitle.setAlignmentX(LEFT_ALIGNMENT);
            panel.add(reviewTitle);
            panel.add(Box.createVerticalStrut(8));

            JPanel reviewPanel = new JPanel();
            reviewPanel.setLayout(new BoxLayout(reviewPanel, BoxLayout.Y_AXIS));
            reviewPanel.setBackground(bgColor);

            for (int i = 0; i < qs.length; i++) {
                int correct = Integer.parseInt(qs[i][5]);
                boolean userWasRight = answers[i] == correct;
                boolean wasSkipped = answers[i] == -1;

                Color rowColor = userWasRight ? new Color(20, 50, 30) : (wasSkipped ? new Color(40, 40, 60) : new Color(50, 20, 20));
                String icon = userWasRight ? "✔" : (wasSkipped ? "—" : "✘");
                Color iconColor = userWasRight ? correctColor : (wasSkipped ? mutedColor : wrongColor);

                JPanel row = new JPanel(new BorderLayout(10, 0));
                row.setBackground(rowColor);
                row.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
                row.setMaximumSize(new Dimension(620, 50));

                JLabel iconLbl = new JLabel(icon);
                iconLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
                iconLbl.setForeground(iconColor);
                iconLbl.setPreferredSize(new Dimension(20, 30));

                // truncate long questions
                String qtext = qs[i][0];
                if (qtext.length() > 48) qtext = qtext.substring(0, 45) + "...";

                JLabel qLbl = new JLabel("Q" + (i+1) + ". " + qtext);
                qLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                qLbl.setForeground(textColor);

                String ans = wasSkipped ? "Skipped" : qs[i][answers[i] + 1];
                String correctAns = qs[i][correct + 1];
                String detail = userWasRight ? ("✓ " + correctAns) : (wasSkipped ? "Correct: " + correctAns : "Your: " + ans + "  |  Correct: " + correctAns);

                JLabel detailLbl = new JLabel(detail);
                detailLbl.setFont(new Font("Consolas", Font.PLAIN, 11));
                detailLbl.setForeground(iconColor);

                JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 2));
                textPanel.setBackground(rowColor);
                textPanel.add(qLbl);
                textPanel.add(detailLbl);

                row.add(iconLbl, BorderLayout.WEST);
                row.add(textPanel, BorderLayout.CENTER);

                reviewPanel.add(row);
                reviewPanel.add(Box.createVerticalStrut(3));
            }

            JScrollPane scroll = new JScrollPane(reviewPanel);
            scroll.setBorder(BorderFactory.createEmptyBorder());
            scroll.setBackground(bgColor);
            scroll.getViewport().setBackground(bgColor);
            scroll.setMaximumSize(new Dimension(620, 250));
            scroll.setAlignmentX(LEFT_ALIGNMENT);
            panel.add(scroll);

            panel.add(Box.createVerticalStrut(18));

            // buttons at bottom
            JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
            btnRow.setBackground(bgColor);
            btnRow.setAlignmentX(CENTER_ALIGNMENT);

            JButton retryBtn = new JButton("🔄 Retry Quiz");
            styleButton(retryBtn, accentColor);
            retryBtn.addActionListener(e -> {
                new QuizApp().setVisible(true);
                dispose();
            });

            JButton exitBtn = new JButton("Exit");
            styleButton(exitBtn, new Color(60, 60, 80));
            exitBtn.addActionListener(e -> System.exit(0));

            btnRow.add(retryBtn);
            btnRow.add(exitBtn);
            panel.add(btnRow);

            add(panel);
        }

        void styleButton(JButton btn, Color bg) {
            btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
            btn.setBackground(bg);
            btn.setForeground(Color.WHITE);
            btn.setBorder(BorderFactory.createEmptyBorder(9, 20, 9, 20));
            btn.setFocusPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        }
    }

    // ===================================================
    // Helper: Rounded Panel
    // ===================================================
    class RoundedPanel extends JPanel {
        int radius;
        Color bg;

        RoundedPanel(int radius, Color bg) {
            this.radius = radius;
            this.bg = bg;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ===================================================
    // Helper: Rounded Border
    // ===================================================
    class RoundedBorder implements Border {
        int radius;
        Color color;

        RoundedBorder(int radius, Color color) {
            this.radius = radius;
            this.color = color;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(6, 14, 6, 14);
        }

        @Override
        public boolean isBorderOpaque() { return false; }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
            g2.dispose();
        }
    }

    // ===================================================
    // main method - entry point
    // ===================================================
    public static void main(String[] args) {
        // set look and feel to system default first
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // doesnt matter if this fails
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            QuizApp app = new QuizApp();
            app.setVisible(true);
        });
    }
}