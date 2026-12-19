import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class window_attr extends JFrame {

    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel(cardLayout);

    // Start with Light Blue as the default theme
    private ThemeManager.Theme currentTheme = ThemeManager.LIGHT_BLUE;

    // Stores the logged-in student for future quiz screens
    private Userinfo currentUser;

    public window_attr() {
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setTitle("Mental Maths Simulator");
        this.setSize(1366, 768);

        this.add(mainPanel, BorderLayout.CENTER);
        loadPages("INTRO");

        this.setLocationRelativeTo(null);
        this.setVisible(true);
    }

    // Rebuilds both pages using the currentTheme and shows the requested card
    private void loadPages(String cardToShow) {
        mainPanel.removeAll();
        mainPanel.add(createIntroPage(), "INTRO");
        mainPanel.add(createFormPage(), "FORM");
        mainPanel.revalidate();
        mainPanel.repaint();
        cardLayout.show(mainPanel, cardToShow);

        if ("FORM".equals(cardToShow)) {
            this.getRootPane().setDefaultButton(null);
        }
    }

    private JPanel createIntroPage() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(currentTheme.bg);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;

        JLabel welcomeLabel = new JLabel("Welcome to the Mental Maths Simulator");
        welcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 38));
        welcomeLabel.setForeground(currentTheme.text);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 10, 10, 10);
        panel.add(welcomeLabel, gbc);

        JLabel subtitleLabel = new JLabel("Choose your preferred color theme, then press Enter to start.");
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
        subtitleLabel.setForeground(currentTheme.mutedText);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 10, 25, 10);
        panel.add(subtitleLabel, gbc);

        // Theme dropdown picker
        JComboBox<ThemeManager.Theme> themePicker = new JComboBox<>(ThemeManager.ALL_THEMES);
        themePicker.setSelectedItem(currentTheme);
        themePicker.setFont(new Font("SansSerif", Font.PLAIN, 16));
        themePicker.addActionListener(e -> {
            currentTheme = (ThemeManager.Theme) themePicker.getSelectedItem();
            loadPages("INTRO"); // Live-preview the selected color theme immediately
        });
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 10, 25, 10);
        panel.add(themePicker, gbc);

        JButton enterButton = createStyledButton("Enter");
        enterButton.addActionListener(e -> {
            cardLayout.show(mainPanel, "FORM");
            this.getRootPane().setDefaultButton(null);
        });
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 10, 0, 10);
        panel.add(enterButton, gbc);

        // Makes pressing the keyboard Enter key trigger the Enter button on this screen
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

        JLabel heading = new JLabel("Student Details");
        heading.setFont(new Font("SansSerif", Font.BOLD, 24));
        heading.setForeground(currentTheme.text);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 20, 0);
        card.add(heading, gbc);

        // Name
        gbc.gridy = 1;
        gbc.insets = new Insets(6, 0, 4, 0);
        card.add(createFormLabel("Name"), gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 12, 0);
        JTextField nameField = createStyledTextField();
        card.add(nameField, gbc);

        // Surname
        gbc.gridy = 3;
        gbc.insets = new Insets(6, 0, 4, 0);
        card.add(createFormLabel("Surname"), gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 12, 0);
        JTextField surnameField = createStyledTextField();
        card.add(surnameField, gbc);

        // Student Number
        gbc.gridy = 5;
        gbc.insets = new Insets(6, 0, 4, 0);
        card.add(createFormLabel("Student Number"), gbc);

        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 24, 0);
        JTextField studentNumField = createStyledTextField();
        card.add(studentNumField, gbc);

        // Continue button
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 10, 0);
        JButton submitButton = createStyledButton("Continue");
        card.add(submitButton, gbc);

        // Shared submit logic so BOTH clicking and pressing Enter run the same code
        Runnable submitForm = () -> {
            String name = nameField.getText().trim();
            String surname = surnameField.getText().trim();
            String studentNumText = studentNumField.getText().trim();

            if (name.isEmpty() || surname.isEmpty() || studentNumText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields.");
                return;
            }

            if (!studentNumText.matches("\\d+")) {
                JOptionPane.showMessageDialog(this, "Student Number must contain digits only.");
                return;
            }

            currentUser = new Userinfo(name, surname, studentNumText);
            JOptionPane.showMessageDialog(this,
                "Welcome, " + currentUser.name + " " + currentUser.surname + " (#" + currentUser.studentNum + ")!");
        };

        submitButton.addActionListener(e -> submitForm.run());

        // --- KEYBOARD NAVIGATION ---
        nameField.addActionListener(e -> surnameField.requestFocusInWindow());
        surnameField.addActionListener(e -> studentNumField.requestFocusInWindow());
        studentNumField.addActionListener(e -> submitForm.run());

        outerPanel.add(card);
        return outerPanel;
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
        field.setCaretColor(currentTheme.text); // Keeps the blinking text cursor visible in Dark Mode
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
}