import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Point;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.Timer;

public class window_attr extends JFrame {

    private static class OperatorStats {
        int attempts = 0;
        int correct = 0;
        double totalCorrectSeconds = 0.0;

        void record(boolean isCorrect, double elapsedSeconds) {
            attempts++;
            if (isCorrect) {
                correct++;
                totalCorrectSeconds += elapsedSeconds;
            }
        }

        double getAccuracy() {
            return attempts == 0 ? 0.0 : (correct * 100.0) / attempts;
        }

        double getAverageTime() {
            return correct == 0 ? 0.0 : totalCorrectSeconds / correct;
        }
    }

    private static final String[] CORE_OPERATIONS = {
        "Addition", "Subtraction", "Multiplication", "Division"
    };
    private static final String MIXED_MODE = "Mixed Mode (Extreme)";
    private static final int QUESTIONS_PER_ROUND = 10;
    private static final int DIAGNOSTIC_QUESTIONS = 8; // 2 per core operation at Level 1
    private static final int PASS_SCORE = 7;
    private static final int MAX_REPEATS = 5;
    private static final int SPEED_WINDOW = 5;
    private static final int EXTREME_TIME_LIMIT_MS = 10000;

    private final Random mixedRng = new Random();
    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel(cardLayout);

    private ThemeManager.Theme currentTheme = ThemeManager.LIGHT_BLUE;
    private Userinfo currentUser;

    // Form fields
    private JComboBox<String> modePicker;
    private JLabel studentNumLabel;
    private JTextField nameField;
    private JTextField surnameField;
    private JTextField studentNumField;

    // Diagnostic & Repeat-Limit state
    private boolean diagnosticCompleted = false;
    private boolean isDiagnosticMode = false;
    private final HashMap<String, Integer> repeatCounts = new HashMap<>();

    // Diagnostic Intro UI references
    private JLabel diagWelcomeLabel;
    private JButton diagSkipButton;

    // Quiz state & data structures
    private Question currentQuestion;
    private String selectedOperation = "Addition";
    private int currentLevel = 1;
    private boolean isPracticeMode = false;
    private int roundQuestionCount = 0;
    private int score = 0;
    private int streak = 0;
    private int bestStreak = 0;
    private int secondsElapsed = 0;
    private long questionStartTime = 0L;
    private final Queue<Double> recentTimes = new LinkedList<>();
    private final HashMap<String, OperatorStats> statsByOp = new HashMap<>();
    private final HashSet<String> passedOperations = new HashSet<>();

    // Menu UI references
    private JLabel menuWelcomeLabel;
    private JLabel menuRoleLabel;
    private JLabel unlockStatusLabel;
    private JComboBox<String> menuOperationPicker;
    private JComboBox<Integer> menuLevelPicker;
    private JButton mixedModeButton;
    private JButton practiceModeButton;
    private JButton rulesButton;
    private JCheckBox soundCheckBox;

    // Countdown animation state & UI
    private JLabel countdownLabel;
    private Timer countdownTimer;
    private int countdownStep = 0;
    private int countdownTicks = 0;
    private static final String[] COUNTDOWN_WORDS = { "3", "2", "1", "GO!" };

    // Quiz UI & animation timers
    private Timer quizTimer;
    private Timer flashTimer;
    private Timer shakeTimer;
    private Timer pulseTimer;
    private Timer extremeBarTimer;
    private Timer reportAnimTimer;
    private int extremeTimeRemainingMs = EXTREME_TIME_LIMIT_MS;

    private JLabel timerLabel;
    private JLabel speedLabel;
    private JLabel streakLabel;
    private JLabel scoreLabel;
    private JLabel progressLabel;
    private JLabel quizOpLabel;
    private JLabel questionLabel;
    private JLabel feedbackLabel;
    private JTextField answerField;
    private JProgressBar roundProgressBar;
    private JProgressBar extremeSpeedBar;

    // Animated Report UI references
    private JLabel reportTitleLabel;
    private JLabel reportVerdictLabel;
    private JLabel reportScoreAnimLabel;
    private JLabel reportMetaLabel;
    private JProgressBar reportAccuracyBar;
    private JTextArea reportBreakdownArea;
    private JButton reportPrimaryButton;
    private JButton reportReplayLevelButton;
    private JButton reportMenuButton;
    private boolean lastRoundPassed = false;
    private boolean lastReportWasDiagnostic = false;

    public window_attr() {
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setTitle("Mental Maths Simulator");
        this.setIconImages(IconManager.createInfinityIcons(currentTheme.primary));
        this.setSize(1366, 768);

        this.add(mainPanel, BorderLayout.CENTER);
        loadPages("INTRO");

        this.setLocationRelativeTo(null);
        this.setVisible(true);
    }

    private void loadPages(String cardToShow) {
        stopAllTimers();
        mainPanel.removeAll();
        mainPanel.add(createIntroPage(), "INTRO");
        mainPanel.add(createFormPage(), "FORM");
        mainPanel.add(createDiagnosticIntroPage(), "DIAGNOSTIC_INTRO");
        mainPanel.add(createRulesPage(), "RULES");
        mainPanel.add(createMenuPage(), "MENU");
        mainPanel.add(createCountdownPage(), "COUNTDOWN");
        mainPanel.add(createQuizPage(), "QUIZ");
        mainPanel.add(createReportPage(), "REPORT");
        mainPanel.revalidate();
        mainPanel.repaint();
        cardLayout.show(mainPanel, cardToShow);

        if (!"INTRO".equals(cardToShow)) {
            this.getRootPane().setDefaultButton(null);
        }
    }

    private void stopAllTimers() {
        if (quizTimer != null) quizTimer.stop();
        if (countdownTimer != null) countdownTimer.stop();
        if (flashTimer != null) flashTimer.stop();
        if (shakeTimer != null) shakeTimer.stop();
        if (pulseTimer != null) pulseTimer.stop();
        if (extremeBarTimer != null) extremeBarTimer.stop();
        if (reportAnimTimer != null) reportAnimTimer.stop();
    }

    private JPanel createIntroPage() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(currentTheme.bg);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;

        // Hero infinity icon synced to the active theme
        JLabel iconLabel = new JLabel(IconManager.createInfinityImageIcon(96, currentTheme.primary));
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 10, 20, 10);
        panel.add(iconLabel, gbc);

        JLabel welcomeLabel = new JLabel("Welcome to the Mental Maths Simulator");
        welcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 38));
        welcomeLabel.setForeground(currentTheme.text);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 10, 10, 10);
        panel.add(welcomeLabel, gbc);

        JLabel subtitleLabel = new JLabel("Choose your preferred color theme, then press Enter to start.");
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
        subtitleLabel.setForeground(currentTheme.mutedText);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 10, 25, 10);
        panel.add(subtitleLabel, gbc);

        JComboBox<ThemeManager.Theme> themePicker = new JComboBox<>(ThemeManager.ALL_THEMES);
        themePicker.setSelectedItem(currentTheme);
        themePicker.setFont(new Font("SansSerif", Font.PLAIN, 16));
        themePicker.addActionListener(e -> {
            currentTheme = (ThemeManager.Theme) themePicker.getSelectedItem();
            this.setIconImages(IconManager.createInfinityIcons(currentTheme.primary));
            loadPages("INTRO");
        });
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 10, 25, 10);
        panel.add(themePicker, gbc);

        JButton enterButton = createStyledButton("Enter");
        enterButton.addActionListener(e -> {
            cardLayout.show(mainPanel, "FORM");
            this.getRootPane().setDefaultButton(null);
            nameField.requestFocusInWindow();
        });
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 10, 0, 10);
        panel.add(enterButton, gbc);

        this.getRootPane().setDefaultButton(enterButton);
        return panel;
    }

    private JPanel createFormPage() {
        JPanel outerPanel = new JPanel(new GridBagLayout());
        outerPanel.setBackground(currentTheme.bg);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(currentTheme.card);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(currentTheme.border, 1),
            BorderFactory.createEmptyBorder(35, 45, 35, 45)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        JLabel heading = new JLabel("Player Sign-In");
        heading.setFont(new Font("SansSerif", Font.BOLD, 24));
        heading.setForeground(currentTheme.text);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 16, 0);
        card.add(heading, gbc);

        gbc.gridy = 1; gbc.insets = new Insets(4, 0, 4, 0);
        card.add(createFormLabel("Mode"), gbc);

        gbc.gridy = 2; gbc.insets = new Insets(0, 0, 12, 0);
        String[] modes = { "Normal User", "Student Mode" };
        modePicker = new JComboBox<>(modes);
        modePicker.setFont(new Font("SansSerif", Font.PLAIN, 15));
        card.add(modePicker, gbc);

        gbc.gridy = 3; gbc.insets = new Insets(6, 0, 4, 0);
        card.add(createFormLabel("Name"), gbc);
        gbc.gridy = 4; gbc.insets = new Insets(0, 0, 12, 0);
        nameField = createStyledTextField();
        card.add(nameField, gbc);

        gbc.gridy = 5; gbc.insets = new Insets(6, 0, 4, 0);
        card.add(createFormLabel("Surname"), gbc);
        gbc.gridy = 6; gbc.insets = new Insets(0, 0, 12, 0);
        surnameField = createStyledTextField();
        card.add(surnameField, gbc);

        gbc.gridy = 7; gbc.insets = new Insets(6, 0, 4, 0);
        studentNumLabel = createFormLabel("Student Number");
        card.add(studentNumLabel, gbc);
        gbc.gridy = 8; gbc.insets = new Insets(0, 0, 22, 0);
        studentNumField = createStyledTextField();
        card.add(studentNumField, gbc);

        Runnable syncModeVisibility = () -> {
            boolean isStudent = "Student Mode".equals(modePicker.getSelectedItem());
            studentNumLabel.setVisible(isStudent);
            studentNumField.setVisible(isStudent);
            card.revalidate();
            card.repaint();
        };
        modePicker.addActionListener(e -> syncModeVisibility.run());
        syncModeVisibility.run();

        gbc.gridy = 9; gbc.insets = new Insets(0, 0, 8, 0);
        JButton submitButton = createStyledButton("Continue");
        card.add(submitButton, gbc);

        Runnable submitForm = () -> {
            boolean isStudent = "Student Mode".equals(modePicker.getSelectedItem());
            String name = nameField.getText().trim();
            String surname = surnameField.getText().trim();
            String studentNumText = isStudent ? studentNumField.getText().trim() : "";

            if (name.isEmpty() || surname.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter your name and surname.");
                return;
            }
            if (isStudent) {
                if (studentNumText.isEmpty() || !studentNumText.matches("\\d+")) {
                    JOptionPane.showMessageDialog(this, "Student Number must contain digits only.");
                    return;
                }
            }

            Userinfo.UserMode mode = isStudent ? Userinfo.UserMode.STUDENT : Userinfo.UserMode.NORMAL;
            currentUser = new Userinfo(name, surname, studentNumText, mode);
            diagnosticCompleted = false;
            repeatCounts.clear();
            passedOperations.clear();
            showDiagnosticIntro();
        };

        submitButton.addActionListener(e -> submitForm.run());
        nameField.addActionListener(e -> surnameField.requestFocusInWindow());
        surnameField.addActionListener(e -> {
            if (studentNumField.isVisible()) {
                studentNumField.requestFocusInWindow();
            } else {
                submitForm.run();
            }
        });
        studentNumField.addActionListener(e -> submitForm.run());

        outerPanel.add(card);
        return outerPanel;
    }

    private JPanel createDiagnosticIntroPage() {
        JPanel outerPanel = new JPanel(new GridBagLayout());
        outerPanel.setBackground(currentTheme.bg);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(currentTheme.card);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(currentTheme.border, 1),
            BorderFactory.createEmptyBorder(40, 52, 40, 52)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        diagWelcomeLabel = new JLabel("Welcome!", JLabel.CENTER);
        diagWelcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        diagWelcomeLabel.setForeground(currentTheme.text);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(diagWelcomeLabel, gbc);

        JLabel subTitle = new JLabel("Academic Integrity & Baseline Diagnostic", JLabel.CENTER);
        subTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        subTitle.setForeground(currentTheme.primary);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 18, 0);
        card.add(subTitle, gbc);

        JTextArea pledgeArea = new JTextArea(
            "Before you begin, please commit to answering honestly without a calculator.\n\n"
            + "This quick " + DIAGNOSTIC_QUESTIONS + "-question Level 1 check covers Addition, Subtraction, "
            + "Multiplication, and Division so we can pinpoint your strengths and focus areas right from the start.\n\n"
            + "Note: Negative answers are allowed (e.g. 1 \u2212 2 = -1)."
        );
        pledgeArea.setEditable(false);
        pledgeArea.setLineWrap(true);
        pledgeArea.setWrapStyleWord(true);
        pledgeArea.setFont(new Font("SansSerif", Font.PLAIN, 15));
        pledgeArea.setForeground(currentTheme.text);
        pledgeArea.setBackground(currentTheme.bg);
        pledgeArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(currentTheme.border, 1),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 24, 0);
        card.add(pledgeArea, gbc);

        JButton startDiagButton = createStyledButton("I Agree — Start Diagnostic");
        startDiagButton.addActionListener(e -> {
            isDiagnosticMode = true;
            isPracticeMode = false;
            currentLevel = 1;
            selectedOperation = "Diagnostic Test";
            startCountdown();
        });
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(startDiagButton, gbc);

        diagSkipButton = createLinkButton("Skip for now (Normal Users only)");
        diagSkipButton.addActionListener(e -> {
            diagnosticCompleted = true;
            isDiagnosticMode = false;
            selectedOperation = "Addition";
            showMenuScreen();
        });
        gbc.gridy = 4;
        gbc.insets = new Insets(4, 0, 0, 0);
        card.add(diagSkipButton, gbc);

        outerPanel.add(card);
        return outerPanel;
    }

    private JPanel createRulesPage() {
        JPanel outerPanel = new JPanel(new GridBagLayout());
        outerPanel.setBackground(currentTheme.bg);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(currentTheme.card);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(currentTheme.border, 1),
            BorderFactory.createEmptyBorder(38, 50, 38, 50)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Quick Math Rules", JLabel.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setForeground(currentTheme.text);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 18, 0);
        card.add(title, gbc);

        String[] rules = {
            "\u2022  Negative answers are allowed: e.g. 1 \u2212 2 = -1 (type the minus sign first).",
            "\u2022  Division always has whole-number answers — no remainders or decimals.",
            "\u2022  Each standard round has 10 questions. Score 7/10 or higher to pass.",
            "\u2022  You can replay a level up to " + MAX_REPEATS + " times before moving on.",
            "\u2022  Clear all 4 operations to unlock Mixed Mode (Extreme: 10s per question).",
            "\u2022  Use Practice Mode anytime for untimed drilling with step-by-step tips."
        };

        for (int i = 0; i < rules.length; i++) {
            JLabel line = new JLabel(rules[i]);
            line.setFont(new Font("SansSerif", Font.PLAIN, 15));
            line.setForeground(currentTheme.text);
            gbc.gridy = i + 1;
            gbc.insets = new Insets(6, 0, 6, 0);
            card.add(line, gbc);
        }

        JButton backToMenu = createStyledButton("Back to Menu");
        backToMenu.addActionListener(e -> showMenuScreen());
        gbc.gridy = rules.length + 1;
        gbc.insets = new Insets(24, 0, 0, 0);
        card.add(backToMenu, gbc);

        outerPanel.add(card);
        return outerPanel;
    }

    private JPanel createMenuPage() {
        JPanel outerPanel = new JPanel(new GridBagLayout());
        outerPanel.setBackground(currentTheme.bg);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(currentTheme.card);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(currentTheme.border, 1),
            BorderFactory.createEmptyBorder(34, 52, 34, 52)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        menuWelcomeLabel = new JLabel("Welcome!", JLabel.CENTER);
        menuWelcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        menuWelcomeLabel.setForeground(currentTheme.text);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(menuWelcomeLabel, gbc);

        menuRoleLabel = new JLabel("Normal User", JLabel.CENTER);
        menuRoleLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        menuRoleLabel.setForeground(currentTheme.primary);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 14, 0);
        card.add(menuRoleLabel, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(createFormLabel("Operation"), gbc);

        menuOperationPicker = new JComboBox<>(CORE_OPERATIONS);
        menuOperationPicker.setFont(new Font("SansSerif", Font.PLAIN, 16));
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 12, 0);
        card.add(menuOperationPicker, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(createFormLabel("Starting Level"), gbc);

        Integer[] levels = { 1, 2, 3 };
        menuLevelPicker = new JComboBox<>(levels);
        menuLevelPicker.setFont(new Font("SansSerif", Font.PLAIN, 16));
        menuLevelPicker.setSelectedItem(currentLevel);
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 18, 0);
        card.add(menuLevelPicker, gbc);

        JButton startButton = createStyledButton("Start Round");
        startButton.addActionListener(e -> {
            isDiagnosticMode = false;
            isPracticeMode = false;
            selectedOperation = (String) menuOperationPicker.getSelectedItem();
            currentLevel = (Integer) menuLevelPicker.getSelectedItem();

            int used = getRepeatCount(selectedOperation, currentLevel);
            if (used >= MAX_REPEATS) {
                JOptionPane.showMessageDialog(this,
                    "You have reached the " + MAX_REPEATS + "-repeat limit for "
                    + selectedOperation + " Level " + currentLevel + ".\nTry the next level or another operation!");
                return;
            }
            incrementRepeatCount(selectedOperation, currentLevel);
            startCountdown();
        });
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(startButton, gbc);

        practiceModeButton = createStyledButton("Practice Mode (Untimed + Tips)");
        practiceModeButton.setBackground(new Color(15, 118, 110));
        practiceModeButton.addActionListener(e -> {
            isDiagnosticMode = false;
            isPracticeMode = true;
            selectedOperation = (String) menuOperationPicker.getSelectedItem();
            currentLevel = (Integer) menuLevelPicker.getSelectedItem();
            startQuizSession();
        });
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(practiceModeButton, gbc);

        mixedModeButton = createStyledButton("Mixed Mode (Locked 0/4)");
        mixedModeButton.setEnabled(false);
        mixedModeButton.setBackground(new Color(148, 163, 184));
        mixedModeButton.addActionListener(e -> {
            isDiagnosticMode = false;
            isPracticeMode = false;
            selectedOperation = MIXED_MODE;
            currentLevel = Math.max(2, (Integer) menuLevelPicker.getSelectedItem());
            startCountdown();
        });
        gbc.gridy = 8;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(mixedModeButton, gbc);

        unlockStatusLabel = new JLabel("Cleared: 0/4 operations", JLabel.CENTER);
        unlockStatusLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        unlockStatusLabel.setForeground(currentTheme.mutedText);
        gbc.gridy = 9;
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(unlockStatusLabel, gbc);

        soundCheckBox = new JCheckBox("Sound Effects On", SoundManager.isEnabled());
        soundCheckBox.setFont(new Font("SansSerif", Font.PLAIN, 14));
        soundCheckBox.setForeground(currentTheme.text);
        soundCheckBox.setBackground(currentTheme.card);
        soundCheckBox.setHorizontalAlignment(JCheckBox.CENTER);
        soundCheckBox.setFocusPainted(false);
        soundCheckBox.addActionListener(e -> SoundManager.setEnabled(soundCheckBox.isSelected()));
        gbc.gridy = 10;
        gbc.insets = new Insets(0, 0, 8, 0);
        card.add(soundCheckBox, gbc);

        rulesButton = createLinkButton("Math Rules & Tips");
        rulesButton.addActionListener(e -> cardLayout.show(mainPanel, "RULES"));
        gbc.gridy = 11;
        gbc.insets = new Insets(2, 0, 2, 0);
        card.add(rulesButton, gbc);

        JButton switchPlayerButton = createLinkButton("Switch Player");
        switchPlayerButton.addActionListener(e -> switchPlayer());
        gbc.gridy = 12;
        gbc.insets = new Insets(2, 0, 2, 0);
        card.add(switchPlayerButton, gbc);

        JButton themeButton = createLinkButton("Change Theme");
        themeButton.addActionListener(e -> cardLayout.show(mainPanel, "INTRO"));
        gbc.gridy = 13;
        gbc.insets = new Insets(2, 0, 0, 0);
        card.add(themeButton, gbc);

        outerPanel.add(card);
        return outerPanel;
    }

    private JPanel createCountdownPage() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(currentTheme.bg);

        countdownLabel = new JLabel("3", JLabel.CENTER);
        countdownLabel.setFont(new Font("SansSerif", Font.BOLD, 120));
        countdownLabel.setForeground(currentTheme.primary);
        panel.add(countdownLabel);

        return panel;
    }

    private JPanel createQuizPage() {
        JPanel outerPanel = new JPanel(new GridBagLayout());
        outerPanel.setBackground(currentTheme.bg);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(currentTheme.card);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(currentTheme.border, 1),
            BorderFactory.createEmptyBorder(32, 50, 32, 50)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        quizOpLabel = new JLabel("Addition  •  Level 1", JLabel.CENTER);
        quizOpLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        quizOpLabel.setForeground(currentTheme.primary);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(quizOpLabel, gbc);

        progressLabel = new JLabel("Question: 1 / " + QUESTIONS_PER_ROUND, JLabel.CENTER);
        progressLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        progressLabel.setForeground(currentTheme.mutedText);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(progressLabel, gbc);

        roundProgressBar = new JProgressBar(0, QUESTIONS_PER_ROUND);
        roundProgressBar.setValue(0);
        roundProgressBar.setPreferredSize(new Dimension(280, 10));
        roundProgressBar.setForeground(currentTheme.primary);
        roundProgressBar.setBackground(currentTheme.border);
        roundProgressBar.setBorderPainted(false);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 12, 0);
        card.add(roundProgressBar, gbc);

        scoreLabel = new JLabel("Score: 0");
        scoreLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        scoreLabel.setForeground(currentTheme.mutedText);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(scoreLabel, gbc);

        streakLabel = new JLabel("Streak: 0");
        streakLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        streakLabel.setForeground(currentTheme.text);
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(streakLabel, gbc);

        timerLabel = new JLabel("Time: 0s");
        timerLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        timerLabel.setForeground(currentTheme.primary);
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(timerLabel, gbc);

        speedLabel = new JLabel("Last: —  |  Avg (last 5): —");
        speedLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        speedLabel.setForeground(currentTheme.mutedText);
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 12, 0);
        card.add(speedLabel, gbc);

        extremeSpeedBar = new JProgressBar(0, EXTREME_TIME_LIMIT_MS);
        extremeSpeedBar.setValue(EXTREME_TIME_LIMIT_MS);
        extremeSpeedBar.setPreferredSize(new Dimension(280, 8));
        extremeSpeedBar.setForeground(new Color(5, 150, 105));
        extremeSpeedBar.setBackground(currentTheme.border);
        extremeSpeedBar.setBorderPainted(false);
        extremeSpeedBar.setVisible(false);
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(extremeSpeedBar, gbc);

        questionLabel = new JLabel("Ready?", JLabel.CENTER);
        questionLabel.setFont(new Font("SansSerif", Font.BOLD, 38));
        questionLabel.setForeground(currentTheme.text);
        gbc.gridy = 8;
        gbc.insets = new Insets(6, 0, 18, 0);
        card.add(questionLabel, gbc);

        answerField = createStyledTextField();
        answerField.setHorizontalAlignment(JTextField.CENTER);
        gbc.gridy = 9;
        gbc.insets = new Insets(0, 0, 15, 0);
        card.add(answerField, gbc);

        JButton checkButton = createStyledButton("Submit Answer");
        gbc.gridy = 10;
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(checkButton, gbc);

        feedbackLabel = new JLabel(" ", JLabel.CENTER);
        feedbackLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        feedbackLabel.setForeground(currentTheme.mutedText);
        gbc.gridy = 11;
        gbc.insets = new Insets(5, 0, 14, 0);
        card.add(feedbackLabel, gbc);

        JButton stopButton = createStyledButton("Finish & View Report");
        stopButton.addActionListener(e -> showAnimatedReport(false));
        gbc.gridy = 12;
        card.add(stopButton, gbc);

        Runnable submitAnswer = () -> processAnswer(false);
        checkButton.addActionListener(e -> submitAnswer.run());
        answerField.addActionListener(e -> submitAnswer.run());

        quizTimer = new Timer(1000, e -> {
            secondsElapsed++;
            timerLabel.setText("Time: " + secondsElapsed + "s");
        });

        extremeBarTimer = new Timer(100, e -> {
            extremeTimeRemainingMs -= 100;
            extremeSpeedBar.setValue(Math.max(0, extremeTimeRemainingMs));
            if (extremeTimeRemainingMs <= 3000) {
                extremeSpeedBar.setForeground(new Color(220, 38, 38));
            } else if (extremeTimeRemainingMs <= 6000) {
                extremeSpeedBar.setForeground(new Color(217, 119, 6));
            } else {
                extremeSpeedBar.setForeground(new Color(5, 150, 105));
            }
            if (extremeTimeRemainingMs <= 0) {
                extremeBarTimer.stop();
                processAnswer(true);
            }
        });

        outerPanel.add(card);
        return outerPanel;
    }

    private JPanel createReportPage() {
        JPanel outerPanel = new JPanel(new GridBagLayout());
        outerPanel.setBackground(currentTheme.bg);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(currentTheme.card);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(currentTheme.border, 1),
            BorderFactory.createEmptyBorder(36, 52, 36, 52)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        reportTitleLabel = new JLabel("Round Complete", JLabel.CENTER);
        reportTitleLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        reportTitleLabel.setForeground(currentTheme.text);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(reportTitleLabel, gbc);

        reportVerdictLabel = new JLabel(" ", JLabel.CENTER);
        reportVerdictLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        reportVerdictLabel.setForeground(currentTheme.primary);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 16, 0);
        card.add(reportVerdictLabel, gbc);

        reportScoreAnimLabel = new JLabel("0 / 10", JLabel.CENTER);
        reportScoreAnimLabel.setFont(new Font("SansSerif", Font.BOLD, 48));
        reportScoreAnimLabel.setForeground(currentTheme.text);
        gbc.gridy = 2;
        gbc.insets = new Insets(4, 0, 10, 0);
        card.add(reportScoreAnimLabel, gbc);

        reportAccuracyBar = new JProgressBar(0, 100);
        reportAccuracyBar.setValue(0);
        reportAccuracyBar.setStringPainted(true);
        reportAccuracyBar.setPreferredSize(new Dimension(340, 20));
        reportAccuracyBar.setForeground(currentTheme.primary);
        reportAccuracyBar.setBackground(currentTheme.border);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(reportAccuracyBar, gbc);

        reportMetaLabel = new JLabel("Best Streak: 0  |  Time: 0s", JLabel.CENTER);
        reportMetaLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        reportMetaLabel.setForeground(currentTheme.mutedText);
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 16, 0);
        card.add(reportMetaLabel, gbc);

        reportBreakdownArea = new JTextArea(7, 36);
        reportBreakdownArea.setEditable(false);
        reportBreakdownArea.setLineWrap(true);
        reportBreakdownArea.setWrapStyleWord(true);
        reportBreakdownArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        reportBreakdownArea.setForeground(currentTheme.text);
        reportBreakdownArea.setBackground(currentTheme.bg);
        reportBreakdownArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(currentTheme.border, 1),
            BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 20, 0);
        card.add(reportBreakdownArea, gbc);

        reportPrimaryButton = createStyledButton("Next Level");
        reportPrimaryButton.addActionListener(e -> {
            if (lastReportWasDiagnostic) {
                selectedOperation = "Addition";
                currentLevel = 1;
                showMenuScreen();
                return;
            }
            if (isPracticeMode) {
                startQuizSession();
                return;
            }
            if (lastRoundPassed) {
                currentLevel++;
            } else {
                int used = getRepeatCount(selectedOperation, currentLevel);
                if (used >= MAX_REPEATS) {
                    showMenuScreen();
                    return;
                }
                incrementRepeatCount(selectedOperation, currentLevel);
            }
            startCountdown();
        });
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(reportPrimaryButton, gbc);

        reportReplayLevelButton = createStyledButton("Replay Level");
        reportReplayLevelButton.setBackground(new Color(71, 85, 105));
        reportReplayLevelButton.addActionListener(e -> {
            int used = getRepeatCount(selectedOperation, currentLevel);
            if (used >= MAX_REPEATS) return;
            incrementRepeatCount(selectedOperation, currentLevel);
            startCountdown();
        });
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 8, 0);
        card.add(reportReplayLevelButton, gbc);

        reportMenuButton = createLinkButton("Back to Menu");
        reportMenuButton.addActionListener(e -> showMenuScreen());
        gbc.gridy = 8;
        gbc.insets = new Insets(2, 0, 0, 0);
        card.add(reportMenuButton, gbc);

        outerPanel.add(card);
        return outerPanel;
    }

    private void showDiagnosticIntro() {
        stopAllTimers();
        if (currentUser != null) {
            diagWelcomeLabel.setText("Welcome, " + currentUser.name + "!");
            diagSkipButton.setVisible(!currentUser.isStudent());
        }
        cardLayout.show(mainPanel, "DIAGNOSTIC_INTRO");
    }

    private void processAnswer(boolean timedOut) {
        if (currentQuestion == null) return;
        if (extremeBarTimer != null) extremeBarTimer.stop();

        long elapsedMs = System.currentTimeMillis() - questionStartTime;
        double elapsedSeconds = elapsedMs / 1000.0;

        boolean isCorrect = !timedOut && currentQuestion.checkAnswer(answerField.getText());
        String topic = currentQuestion.getTopic();

        OperatorStats stats = statsByOp.computeIfAbsent(topic, k -> new OperatorStats());
        stats.record(isCorrect, elapsedSeconds);

        if (isCorrect) {
            score++;
            streak++;
            if (streak > bestStreak) bestStreak = streak;

            scoreLabel.setText("Score: " + score);
            streakLabel.setText("Streak: " + streak);
            feedbackLabel.setText(getEncouragingMessage(streak, elapsedSeconds));
            feedbackLabel.setForeground(new Color(5, 150, 105));
            flashAnswerBorder(new Color(5, 150, 105));
            SoundManager.playCorrect();

            if (streak == 3 || streak == 5 || (streak >= 10 && streak % 5 == 0)) {
                pulseStreakLabel();
            }

            recentTimes.offer(elapsedSeconds);
            if (recentTimes.size() > SPEED_WINDOW) {
                recentTimes.poll();
            }
        } else {
            streak = 0;
            streakLabel.setText("Streak: 0");
            streakLabel.setForeground(currentTheme.text);
            String msg;
            if (isPracticeMode) {
                msg = "Tip: " + getTipForOperation(topic);
            } else if (timedOut) {
                msg = "Time's up! Keep going!";
            } else {
                msg = String.format("Not quite (%.2fs) — keep going!", elapsedSeconds);
            }
            feedbackLabel.setText(msg);
            feedbackLabel.setForeground(new Color(220, 38, 38));
            flashAnswerBorder(new Color(220, 38, 38));
            shakeAnswerField();
            SoundManager.playWrong();
        }

        double avg = calculateAverageSpeed();
        String avgText = recentTimes.isEmpty() ? "—" : String.format("%.2fs", avg);
        speedLabel.setText(String.format("Last: %.2fs  |  Avg (last %d): %s",
                elapsedSeconds, recentTimes.size(), avgText));

        roundQuestionCount++;
        if (!isPracticeMode) {
            roundProgressBar.setValue(roundQuestionCount);
            int targetTotal = isDiagnosticMode ? DIAGNOSTIC_QUESTIONS : QUESTIONS_PER_ROUND;
            if (roundQuestionCount >= targetTotal) {
                showAnimatedReport(true);
                return;
            }
        }
        loadNextQuestion();
    }

    private void showAnimatedReport(boolean roundComplete) {
        stopQuizTimers();
        if (reportAnimTimer != null) reportAnimTimer.stop();

        lastReportWasDiagnostic = isDiagnosticMode;
        int total = Math.max(roundQuestionCount, 1);
        int targetAccuracy = (int) Math.round((score * 100.0) / total);
        lastRoundPassed = !isDiagnosticMode && !isPracticeMode && roundComplete && score >= PASS_SCORE;

        boolean justUnlockedMixed = false;
        if (lastRoundPassed && !MIXED_MODE.equals(selectedOperation)) {
            int before = passedOperations.size();
            passedOperations.add(selectedOperation);
            justUnlockedMixed = (before < CORE_OPERATIONS.length && passedOperations.size() == CORE_OPERATIONS.length);
        }

        if (lastRoundPassed || lastReportWasDiagnostic) {
            SoundManager.playFanfare();
        }

        String playerName = currentUser != null ? currentUser.name : "Player";
        if (lastReportWasDiagnostic) {
            diagnosticCompleted = true;
            isDiagnosticMode = false;
            reportTitleLabel.setText("Diagnostic Complete!");
            reportVerdictLabel.setText("Here is your Level 1 baseline, " + playerName);
            reportVerdictLabel.setForeground(currentTheme.primary);
            reportPrimaryButton.setText("Continue to Menu");
            reportReplayLevelButton.setVisible(false);
            reportMenuButton.setVisible(false);
        } else if (isPracticeMode) {
            reportTitleLabel.setText("Practice Summary — " + playerName);
            reportVerdictLabel.setText("Untimed session complete");
            reportVerdictLabel.setForeground(new Color(15, 118, 110));
            reportPrimaryButton.setText("Practice Again");
            reportReplayLevelButton.setVisible(false);
            reportMenuButton.setVisible(true);
        } else {
            int repeatsLeft = Math.max(0, MAX_REPEATS - getRepeatCount(selectedOperation, currentLevel));
            reportMenuButton.setVisible(true);

            if (lastRoundPassed) {
                reportTitleLabel.setText("Level " + currentLevel + " Cleared!");
                reportVerdictLabel.setText(justUnlockedMixed
                    ? "MIXED MODE (EXTREME) UNLOCKED!"
                    : "Great job, " + playerName + "!");
                reportVerdictLabel.setForeground(new Color(5, 150, 105));
                reportPrimaryButton.setText("Start Level " + (currentLevel + 1));

                reportReplayLevelButton.setVisible(true);
                reportReplayLevelButton.setEnabled(repeatsLeft > 0);
                reportReplayLevelButton.setText(repeatsLeft > 0
                    ? "Replay Level " + currentLevel + " (" + repeatsLeft + "/" + MAX_REPEATS + " left)"
                    : "Replay Limit Reached (0/" + MAX_REPEATS + ")");
                reportReplayLevelButton.setBackground(repeatsLeft > 0
                    ? new Color(71, 85, 105)
                    : new Color(148, 163, 184));
            } else {
                reportTitleLabel.setText("Round Complete — " + playerName);
                reportVerdictLabel.setText("Score " + PASS_SCORE + "/" + QUESTIONS_PER_ROUND + " to advance");
                reportVerdictLabel.setForeground(new Color(217, 119, 6));
                reportPrimaryButton.setText(repeatsLeft > 0
                    ? "Retry Level " + currentLevel + " (" + repeatsLeft + "/" + MAX_REPEATS + " left)"
                    : "Back to Menu (Limit Reached)");
                reportReplayLevelButton.setVisible(false);
            }
        }

        reportMetaLabel.setText(String.format("Best Streak: %d  |  Time: %ds", bestStreak, secondsElapsed));
        reportBreakdownArea.setText(buildBreakdownAndTips());

        reportScoreAnimLabel.setText("0 / " + roundQuestionCount);
        reportAccuracyBar.setValue(0);
        reportAccuracyBar.setString("0% accuracy");
        cardLayout.show(mainPanel, "REPORT");

        final int[] step = { 0 };
        final int totalSteps = 20;
        reportAnimTimer = new Timer(40, e -> {
            step[0]++;
            double progress = Math.min(1.0, (double) step[0] / totalSteps);
            int animScore = (int) Math.round(score * progress);
            int animAcc = (int) Math.round(targetAccuracy * progress);

            reportScoreAnimLabel.setText(animScore + " / " + roundQuestionCount);
            reportAccuracyBar.setValue(animAcc);
            reportAccuracyBar.setString(animAcc + "% accuracy");
            reportAccuracyBar.setForeground(animAcc >= 70
                ? new Color(5, 150, 105)
                : new Color(217, 119, 6));

            if (step[0] >= totalSteps) {
                reportAnimTimer.stop();
            }
        });
        reportAnimTimer.start();
    }

    private String repeatKey(String op, int level) {
        return op + "_L" + level;
    }

    private int getRepeatCount(String op, int level) {
        return repeatCounts.getOrDefault(repeatKey(op, level), 0);
    }

    private void incrementRepeatCount(String op, int level) {
        String key = repeatKey(op, level);
        repeatCounts.put(key, repeatCounts.getOrDefault(key, 0) + 1);
    }

    private String buildBreakdownAndTips() {
        if (statsByOp.isEmpty()) {
            return "No questions answered in this session.";
        }

        StringBuilder sb = new StringBuilder();
        String weakestOp = null;
        double lowestAccuracy = 101.0;

        for (Map.Entry<String, OperatorStats> entry : statsByOp.entrySet()) {
            String op = entry.getKey();
            OperatorStats s = entry.getValue();
            double accuracy = s.getAccuracy();
            String avgTime = s.correct == 0 ? "—" : String.format("%.2fs", s.getAverageTime());
            sb.append(String.format("\u2022 %s: %d/%d (%.0f%%)  |  Avg speed: %s%n",
                    op, s.correct, s.attempts, accuracy, avgTime));
            if (accuracy < lowestAccuracy) {
                lowestAccuracy = accuracy;
                weakestOp = op;
            }
        }

        sb.append("\n");
        if (lowestAccuracy < 100.0 && weakestOp != null) {
            sb.append("Focus area: ").append(weakestOp)
              .append("\nTip: ").append(getTipForOperation(weakestOp));
        } else {
            sb.append("Flawless accuracy! Try a higher level or Mixed Mode next.");
        }
        return sb.toString();
    }

    private String getTipForOperation(String op) {
        switch (op) {
            case "Addition":
                return "Break numbers into tens and ones (e.g. 17 + 8 = 17 + 3 + 5).";
            case "Subtraction":
                return "Count up from the smaller number; if the result is below 0, type '-' first (1 - 2 = -1).";
            case "Multiplication":
                return "Use nearby known facts (e.g. 9 \u00D7 6 = 10 \u00D7 6 - 6).";
            case "Division":
                return "Think in reverse: for A \u00F7 B, ask what number times B equals A.";
            default:
                return "Take a breath and double-check the sign before pressing Enter.";
        }
    }

    private void showMenuScreen() {
        stopAllTimers();
        if (currentUser != null && !diagnosticCompleted) {
            showDiagnosticIntro();
            return;
        }
        if (currentUser != null) {
            menuWelcomeLabel.setText("Welcome, " + currentUser.name + "!");
            menuRoleLabel.setText(currentUser.isStudent()
                ? "Student Mode  (#" + currentUser.studentNum + ")"
                : "Normal User Mode");
        }
        String pickerOp = (MIXED_MODE.equals(selectedOperation) || "Diagnostic Test".equals(selectedOperation))
            ? "Addition" : selectedOperation;
        menuOperationPicker.setSelectedItem(pickerOp);
        menuLevelPicker.setSelectedItem(Math.min(currentLevel, 3));
        soundCheckBox.setSelected(SoundManager.isEnabled());
        refreshMixedModeButton();
        cardLayout.show(mainPanel, "MENU");
    }

    private void refreshMixedModeButton() {
        int cleared = passedOperations.size();
        boolean unlocked = cleared >= CORE_OPERATIONS.length;

        if (unlocked) {
            mixedModeButton.setEnabled(true);
            mixedModeButton.setText("Play " + MIXED_MODE);
            mixedModeButton.setBackground(new Color(217, 119, 6));
            unlockStatusLabel.setText("All 4 operations cleared! Extreme Mode unlocked.");
            unlockStatusLabel.setForeground(new Color(5, 150, 105));
        } else {
            mixedModeButton.setEnabled(false);
            mixedModeButton.setText("Mixed Mode (Locked " + cleared + "/4)");
            mixedModeButton.setBackground(new Color(148, 163, 184));
            unlockStatusLabel.setText("Still needed: " + getRemainingOperationsText());
            unlockStatusLabel.setForeground(currentTheme.mutedText);
        }
    }

    private String getRemainingOperationsText() {
        StringBuilder sb = new StringBuilder();
        for (String op : CORE_OPERATIONS) {
            if (!passedOperations.contains(op)) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(op);
            }
        }
        return sb.toString();
    }

    private void switchPlayer() {
        stopAllTimers();
        currentUser = null;
        diagnosticCompleted = false;
        isDiagnosticMode = false;
        isPracticeMode = false;
        selectedOperation = "Addition";
        currentLevel = 1;
        passedOperations.clear();
        repeatCounts.clear();
        nameField.setText("");
        surnameField.setText("");
        studentNumField.setText("");
        cardLayout.show(mainPanel, "FORM");
        nameField.requestFocusInWindow();
    }

    private void startCountdown() {
        if (countdownTimer != null) countdownTimer.stop();

        countdownStep = 0;
        countdownTicks = 0;
        countdownLabel.setText(COUNTDOWN_WORDS[0]);
        countdownLabel.setForeground(currentTheme.primary);
        countdownLabel.setFont(new Font("SansSerif", Font.BOLD, 160));
        cardLayout.show(mainPanel, "COUNTDOWN");
        SoundManager.playCountdownTick();

        countdownTimer = new Timer(40, e -> {
            countdownTicks++;

            if (countdownTicks <= 12) {
                int fontSize = 160 - (countdownTicks * 6);
                countdownLabel.setFont(new Font("SansSerif", Font.BOLD, fontSize));
            }

            if (countdownTicks >= 20) {
                countdownStep++;
                countdownTicks = 0;

                if (countdownStep >= COUNTDOWN_WORDS.length) {
                    countdownTimer.stop();
                    startQuizSession();
                    return;
                }

                String nextWord = COUNTDOWN_WORDS[countdownStep];
                countdownLabel.setText(nextWord);
                countdownLabel.setFont(new Font("SansSerif", Font.BOLD, 160));
                if ("GO!".equals(nextWord)) {
                    countdownLabel.setForeground(new Color(5, 150, 105));
                    SoundManager.playGo();
                } else {
                    SoundManager.playCountdownTick();
                }
            }
        });
        countdownTimer.start();
    }

    private void stopQuizTimers() {
        if (quizTimer != null) quizTimer.stop();
        if (extremeBarTimer != null) extremeBarTimer.stop();
    }

    private void flashAnswerBorder(Color flashColor) {
        if (flashTimer != null) flashTimer.stop();

        answerField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(flashColor, 2),
            BorderFactory.createEmptyBorder(7, 11, 7, 11)
        ));

        flashTimer = new Timer(300, e -> {
            answerField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(currentTheme.border, 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
            ));
        });
        flashTimer.setRepeats(false);
        flashTimer.start();
    }

    private void shakeAnswerField() {
        if (shakeTimer != null) shakeTimer.stop();
        final Point origin = answerField.getLocation();
        final int[] offsets = { -6, 6, -4, 4, -2, 2, 0 };
        final int[] step = { 0 };

        shakeTimer = new Timer(35, e -> {
            if (step[0] >= offsets.length) {
                answerField.setLocation(origin);
                shakeTimer.stop();
                return;
            }
            answerField.setLocation(origin.x + offsets[step[0]], origin.y);
            step[0]++;
        });
        shakeTimer.start();
    }

    private void pulseStreakLabel() {
        if (pulseTimer != null) pulseTimer.stop();
        streakLabel.setForeground(new Color(217, 119, 6));
        streakLabel.setFont(new Font("SansSerif", Font.BOLD, 20));

        pulseTimer = new Timer(450, e -> streakLabel.setFont(new Font("SansSerif", Font.BOLD, 15)));
        pulseTimer.setRepeats(false);
        pulseTimer.start();
    }

    private String getEncouragingMessage(int currentStreak, double elapsedSeconds) {
        String timeTag = String.format(" (%.2fs)", elapsedSeconds);
        if (currentStreak == 3) return "Excellent! 3 in a row!" + timeTag;
        if (currentStreak == 5) return "On fire! 5 streak!" + timeTag;
        if (currentStreak == 10) return "Unstoppable! 10 in a row!" + timeTag;
        if (currentStreak > 10 && currentStreak % 5 == 0) {
            return "Incredible! " + currentStreak + " streak!" + timeTag;
        }
        return "Correct!" + timeTag;
    }

    private void startQuizSession() {
        score = 0;
        streak = 0;
        bestStreak = 0;
        secondsElapsed = 0;
        roundQuestionCount = 0;
        recentTimes.clear();
        statsByOp.clear();

        int maxQ = isDiagnosticMode ? DIAGNOSTIC_QUESTIONS : QUESTIONS_PER_ROUND;
        roundProgressBar.setMaximum(maxQ);
        roundProgressBar.setValue(0);
        roundProgressBar.setVisible(!isPracticeMode);

        if (isDiagnosticMode) {
            quizOpLabel.setText("Diagnostic Test  \u2022  Level 1 Baseline");
        } else if (isPracticeMode) {
            quizOpLabel.setText(selectedOperation + "  \u2022  Practice");
        } else {
            quizOpLabel.setText(selectedOperation + "  \u2022  Level " + currentLevel);
        }

        scoreLabel.setText("Score: 0");
        streakLabel.setText("Streak: 0");
        streakLabel.setForeground(currentTheme.text);
        timerLabel.setText(isPracticeMode ? "Untimed" : "Time: 0s");
        speedLabel.setText("Last: —  |  Avg (last 5): —");
        feedbackLabel.setText(" ");
        extremeSpeedBar.setVisible(!isDiagnosticMode && !isPracticeMode && MIXED_MODE.equals(selectedOperation));
        loadNextQuestion();
        cardLayout.show(mainPanel, "QUIZ");
        answerField.requestFocusInWindow();
        if (!isPracticeMode) {
            quizTimer.start();
        }
    }

    private void loadNextQuestion() {
        currentQuestion = createQuestion(selectedOperation, currentLevel);
        if (isDiagnosticMode) {
            progressLabel.setText("Question: " + (roundQuestionCount + 1) + " / " + DIAGNOSTIC_QUESTIONS);
        } else if (isPracticeMode) {
            progressLabel.setText("Practice Question #" + (roundQuestionCount + 1));
        } else {
            progressLabel.setText("Question: " + (roundQuestionCount + 1) + " / " + QUESTIONS_PER_ROUND);
        }
        questionLabel.setText(currentQuestion.getPrompt());
        answerField.setText("");
        answerField.requestFocusInWindow();
        questionStartTime = System.currentTimeMillis();

        if (!isDiagnosticMode && !isPracticeMode && MIXED_MODE.equals(selectedOperation)) {
            extremeTimeRemainingMs = EXTREME_TIME_LIMIT_MS;
            extremeSpeedBar.setValue(EXTREME_TIME_LIMIT_MS);
            extremeSpeedBar.setForeground(new Color(5, 150, 105));
            extremeBarTimer.restart();
        }
    }

    private Question createQuestion(String operation, int level) {
        if (isDiagnosticMode) {
            String diagOp = CORE_OPERATIONS[roundQuestionCount % CORE_OPERATIONS.length];
            return createSingleOpQuestion(diagOp, 1);
        }
        if (MIXED_MODE.equals(operation)) {
            String randomOp = CORE_OPERATIONS[mixedRng.nextInt(CORE_OPERATIONS.length)];
            return createSingleOpQuestion(randomOp, level);
        }
        return createSingleOpQuestion(operation, level);
    }

    private Question createSingleOpQuestion(String operation, int level) {
        String op = operation.trim().toLowerCase();
        switch (op) {
            case "addition":
            case "subtraction":
            case "multiplication":
                return new EasyQuestion(op, level);
            case "division":
                return new DivisionQuestion(level);
            default:
                return new EasyQuestion("addition", level);
        }
    }

    private double calculateAverageSpeed() {
        if (recentTimes.isEmpty()) return 0.0;
        double sum = 0.0;
        for (double t : recentTimes) {
            sum += t;
        }
        return sum / recentTimes.size();
    }

    private JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 14));
        label.setForeground(currentTheme.text);
        return label;
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField(22);
        field.setFont(new Font("SansSerif", Font.PLAIN, 16));
        field.setForeground(currentTheme.text);
        field.setBackground(currentTheme.card);
        field.setCaretColor(currentTheme.text);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(currentTheme.border, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        return field;
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 16));
        button.setBackground(currentTheme.primary);
        button.setForeground(Color.WHITE);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(12, 32, 12, 32));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JButton createLinkButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.PLAIN, 14));
        button.setForeground(currentTheme.mutedText);
        button.setBackground(currentTheme.card);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
}