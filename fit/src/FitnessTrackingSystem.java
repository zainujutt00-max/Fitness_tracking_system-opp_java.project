import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;

public class FitnessTrackingSystem {
    public static void main(String[] args) {
        Database.initializeDatabase();
        SwingUtilities.invokeLater(FitnessTrackingSystem::showHomePage);
    }
    static class ImagePanel extends JPanel {
        private BufferedImage backgroundImage;
        public ImagePanel(String imagePath) {
            try {
                backgroundImage = ImageIO.read(new File(imagePath));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null) {
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }
    private static final Dimension FRAME_SIZE = new Dimension(1000, 900);
    private static final Dimension BUTTON_SIZE = new Dimension(150, 40);

    private static void showHomePage() {
        JFrame frame = new JFrame("Fitness Tracking System - Home");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(FRAME_SIZE);
        ImagePanel panel = new ImagePanel("homepage.png");
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.CENTER;
        JLabel welcomeLabel = new JLabel("Welcome to the Fitness Tracking System!", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(welcomeLabel, gbc);
        JLabel descriptionLabel = new JLabel("<html>This application helps you track your fitness activities, set goals, and monitor your progress.<br>Register or log in to get started!</html>", SwingConstants.CENTER);
        descriptionLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        gbc.gridy = 1;
        panel.add(descriptionLabel, gbc);
        JButton registerButton = new JButton("Register");
        registerButton.setBackground(new Color(230, 226, 167, 218));
        registerButton.setForeground(Color.BLACK);
        registerButton.setPreferredSize(BUTTON_SIZE);
        registerButton.addActionListener(e -> register(frame));
        gbc.gridy = 2;
        panel.add(registerButton, gbc);
        JButton loginButton = new JButton("Login");
        loginButton.setBackground(new Color(230, 226, 167, 218));
        loginButton.setForeground(Color.BLACK);
        loginButton.setPreferredSize(BUTTON_SIZE);
        loginButton.addActionListener(e -> login(frame));
        gbc.gridy = 3;
        panel.add(loginButton, gbc);
        JButton exitButton = new JButton("Exit");
        exitButton.setBackground(Color.RED);
        exitButton.setForeground(Color.WHITE);
        exitButton.setPreferredSize(BUTTON_SIZE);
        exitButton.addActionListener(e -> System.exit(0));
        gbc.gridy = 4;
        panel.add(exitButton, gbc);
        frame.add(panel);
        frame.setVisible(true);
    }
    private static void register(JFrame frame) {
        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.CENTER;
        JLabel usernameLabel = new JLabel("Username:");
        JTextField usernameField = new JTextField(15);
        JLabel passwordLabel = new JLabel("Password:");
        JPasswordField passwordField = new JPasswordField(15);
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(usernameLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        panel.add(usernameField, gbc);
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(passwordLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        panel.add(passwordField, gbc);
        JButton okButton = new JButton("OK");
        okButton.setBackground(Color.GREEN);
        okButton.setForeground(Color.WHITE);
        okButton.setPreferredSize(BUTTON_SIZE);
        okButton.setFocusPainted(false);
        okButton.setBorder(BorderFactory.createLineBorder(Color.WHITE));
        JButton cancelButton = new JButton("Cancel");
        cancelButton.setBackground(Color.RED);
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setPreferredSize(BUTTON_SIZE);
        cancelButton.setFocusPainted(false);
        cancelButton.setBorder(BorderFactory.createLineBorder(Color.WHITE));
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout());
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        JDialog dialog = new JDialog(frame, "Register", true);
        dialog.setLayout(new BorderLayout());
        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(frame);
        okButton.addActionListener(e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Both fields are required!", "Error", JOptionPane.ERROR_MESSAGE);
            } else if (!username.matches("[a-zA-Z]+")) {
                JOptionPane.showMessageDialog(dialog, "Username should contain only alphabets!", "Error", JOptionPane.ERROR_MESSAGE);
            } else if (password.length() < 7) {
                JOptionPane.showMessageDialog(dialog, "Password must be at least 7 characters long!", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                try (Connection conn = Database.connect();
                     PreparedStatement pstmt = conn.prepareStatement("INSERT INTO Users (username, password) VALUES (?, ?)")) {
                    pstmt.setString(1, username);
                    pstmt.setString(2, password);
                    pstmt.executeUpdate();
                    JOptionPane.showMessageDialog(dialog, "Registration successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(dialog, "Error during registration: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        cancelButton.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }
    private static void login(JFrame frame) {
        JTextField usernameField = new JTextField(15);
        JPasswordField passwordField = new JPasswordField(15);
        JDialog dialog = new JDialog(frame, "Login", true);
        dialog.setLayout(new BorderLayout());
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.gridx = 0; gbc.gridy = 0;
        inputPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        inputPanel.add(usernameField, gbc);
        gbc.gridx = 0; gbc.gridy = 1;
        inputPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        inputPanel.add(passwordField, gbc);
        dialog.add(inputPanel, BorderLayout.CENTER);
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout());
        JButton okButton = new JButton("OK");
        okButton.setBackground(Color.GREEN);
        okButton.setForeground(Color.WHITE);
        okButton.setPreferredSize(BUTTON_SIZE);
        okButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = usernameField.getText();
                String password = new String(passwordField.getPassword());
                try (Connection conn = Database.connect();
                     PreparedStatement pstmt = conn.prepareStatement("SELECT username, password FROM Users WHERE username = ?")) {
                    pstmt.setString(1, username);
                    ResultSet rs = pstmt.executeQuery();
                    if (rs.next()) {
                        String dbUsername = rs.getString("username");
                        String dbPassword = rs.getString("password");
                        if (dbUsername.equals(username) && dbPassword.equals(password)) {
                            User user = new User(username, password);
                            userMenu(frame, user);
                            dialog.dispose();
                        } else {
                            JOptionPane.showMessageDialog(dialog, "Invalid credentials.");
                        }
                    } else {
                        JOptionPane.showMessageDialog(dialog, "Invalid credentials.");
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(dialog, "Error during login: " + ex.getMessage());
                }
            }
        });
        JButton cancelButton = new JButton("Cancel");
        cancelButton.setBackground(Color.RED);
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setPreferredSize(BUTTON_SIZE);
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(frame);
        dialog.setVisible(true);
    }
    public static void userMenu(JFrame frame, User user) {
        frame.getContentPane().removeAll();
        frame.setSize(FRAME_SIZE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 25, 10, 10);
        gbc.anchor = GridBagConstraints.CENTER;
        ImagePanel panel = new ImagePanel("fitness1.png");
        panel.setLayout(null);
        Color navyBlue = new Color(0, 0, 128);
        int buttonWidth = 200;
        int buttonHeight = 30;
        int buttonSpacing = 10;
        frame.getContentPane().revalidate();
        frame.getContentPane().repaint();
        int frameWidth = frame.getContentPane().getWidth();
        int frameHeight = frame.getContentPane().getHeight();
        int totalHeight = (buttonHeight + buttonSpacing) * 12 - buttonSpacing;
        int startY = (frameHeight - totalHeight) / 2;
        int centerX = (frameWidth - buttonWidth) / 2;
        JButton setProfileButton = new JButton("Set Profile");
        setProfileButton.setBounds(centerX, startY, buttonWidth, buttonHeight);
        setProfileButton.setBackground(navyBlue);
        setProfileButton.setForeground(Color.WHITE);
        setProfileButton.addActionListener(e -> setProfile(frame, user));
        panel.add(setProfileButton);
        JButton viewProfileButton = new JButton("View Profile");
        viewProfileButton.setBounds(centerX, startY + (buttonHeight + buttonSpacing), buttonWidth, buttonHeight);
        viewProfileButton.setBackground(navyBlue);
        viewProfileButton.setForeground(Color.WHITE);
        viewProfileButton.addActionListener(e -> user.viewProfile(frame));
        panel.add(viewProfileButton);
        JButton setGoalsButton = new JButton("Set Goals");
        setGoalsButton.setBounds(centerX, startY + 2 * (buttonHeight + buttonSpacing), buttonWidth, buttonHeight);
        setGoalsButton.setBackground(navyBlue);
        setGoalsButton.setForeground(Color.WHITE);
        setGoalsButton.addActionListener(e -> setGoals(frame, user));
        panel.add(setGoalsButton);

        JButton logActivityButton = new JButton("Log Activity");
        logActivityButton.setBounds(centerX, startY + 3 * (buttonHeight + buttonSpacing), buttonWidth, buttonHeight);
        logActivityButton.setBackground(navyBlue);
        logActivityButton.setForeground(Color.WHITE);
        logActivityButton.addActionListener(e -> logActivity(frame, user));
        panel.add(logActivityButton);

        JButton viewGoalsButton = new JButton("View Goals");
        viewGoalsButton.setBounds(centerX, startY + 4 * (buttonHeight + buttonSpacing), buttonWidth, buttonHeight);
        viewGoalsButton.setBackground(navyBlue);
        viewGoalsButton.setForeground(Color.WHITE);
        viewGoalsButton.addActionListener(e -> user.viewGoals(frame));
        panel.add(viewGoalsButton);

        JButton viewActivitiesButton = new JButton("View Activities");
        viewActivitiesButton.setBounds(centerX, startY + 5 * (buttonHeight + buttonSpacing), buttonWidth, buttonHeight);
        viewActivitiesButton.setBackground(navyBlue);
        viewActivitiesButton.setForeground(Color.WHITE);
        viewActivitiesButton.addActionListener(e -> user.viewActivities(frame));
        panel.add(viewActivitiesButton);

        JButton progressButton = new JButton("View Progress");
        progressButton.setBounds(centerX, startY + 6 * (buttonHeight + buttonSpacing), buttonWidth, buttonHeight);
        progressButton.setBackground(navyBlue);
        progressButton.setForeground(Color.WHITE);
        progressButton.addActionListener(e -> user.displayProgress(frame));
        panel.add(progressButton);

        JButton chartButton = new JButton("View Progress Chart");
        chartButton.setBounds(centerX, startY + 7 * (buttonHeight + buttonSpacing), buttonWidth, buttonHeight);
        chartButton.setBackground(navyBlue);
        chartButton.setForeground(Color.WHITE);
        chartButton.addActionListener(e -> user.displayProgressInChart(frame));
        panel.add(chartButton);

        JButton resetGoalsButton = new JButton("Reset Goals");
        resetGoalsButton.setBounds(centerX, startY + 8 * (buttonHeight + buttonSpacing), buttonWidth, buttonHeight);
        resetGoalsButton.setBackground(navyBlue);
        resetGoalsButton.setForeground(Color.WHITE);
        resetGoalsButton.addActionListener(e -> user.resetGoals());
        panel.add(resetGoalsButton);

        JButton deleteProgressButton = new JButton("Delete Progress");
        deleteProgressButton.setBounds(centerX, startY + 9 * (buttonHeight + buttonSpacing), buttonWidth, buttonHeight);
        deleteProgressButton.setBackground(navyBlue);
        deleteProgressButton.setForeground(Color.WHITE);
        deleteProgressButton.addActionListener(e -> user.deleteProgress());
        panel.add(deleteProgressButton);

        JButton logoutButton = new JButton("Logout");
        logoutButton.setBounds(centerX, startY + 10 * (buttonHeight + buttonSpacing), buttonWidth, buttonHeight);
        logoutButton.setBackground(Color.RED);
        logoutButton.setForeground(Color.WHITE);
        logoutButton.addActionListener(e -> showHomePage());
        panel.add(logoutButton);
        JButton exitButton = new JButton("Exit");
        exitButton.setBounds(centerX, startY + 11 * (buttonHeight + buttonSpacing), buttonWidth, buttonHeight);
        exitButton.setBackground(Color.RED);
        exitButton.setForeground(Color.WHITE);
        exitButton.addActionListener(e -> System.exit(0));
        panel.add(exitButton);
        frame.add(panel);
        frame.revalidate();
        frame.repaint();
    }
    private static void setProfile(JFrame frame, User user) {
        JTextField nameField = new JTextField();
        JTextField ageField = new JTextField();
        JTextField weightField = new JTextField();
        JTextField heightField = new JTextField();
        JComboBox<String> genderComboBox = new JComboBox<>(new String[]{"Select Gender", "Male", "Female"});
        JDialog dialog = new JDialog(frame, "Set Profile", true);
        dialog.setLayout(new BorderLayout());
        JPanel inputPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        inputPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1;
        inputPanel.add(nameField, gbc);
        gbc.gridx = 0;
        gbc.gridy++;
        inputPanel.add(new JLabel("Age:"), gbc);
        gbc.gridx = 1;
        inputPanel.add(ageField, gbc);
        gbc.gridx = 0;
        gbc.gridy++;
        inputPanel.add(new JLabel("Weight (kg):"), gbc);
        gbc.gridx = 1;
        inputPanel.add(weightField, gbc);
        gbc.gridx = 0;
        gbc.gridy++;
        inputPanel.add(new JLabel("Height (feet):"), gbc);
        gbc.gridx = 1;
        inputPanel.add(heightField, gbc);
        gbc.gridx = 0;
        gbc.gridy++;
        inputPanel.add(new JLabel("Gender:"), gbc);
        gbc.gridx = 1;
        inputPanel.add(genderComboBox, gbc);
        dialog.add(inputPanel, BorderLayout.CENTER);
        JButton okButton = new JButton("OK");
        okButton.setBackground(Color.GREEN);
        okButton.setForeground(Color.WHITE);
        okButton.addActionListener(e -> {
            String name = nameField.getText();
            String ageText = ageField.getText();
            String weightText = weightField.getText();
            String heightText = heightField.getText();
            String gender = (String) genderComboBox.getSelectedItem();
            if (name.isEmpty() || ageText.isEmpty() || weightText.isEmpty() || heightText.isEmpty() || gender.equals("Select Gender")) {
                JOptionPane.showMessageDialog(dialog, "All fields must be filled out.");
                return;
            }
            if (name.matches(".*\\d.*") || !name.matches("[a-zA-Z ]+")) {
                JOptionPane.showMessageDialog(dialog, "Name should not contain digits or special characters.");
                return;
            }

            try {
                int age = Integer.parseInt(ageText);
                double weight = Double.parseDouble(weightText);
                if (!heightText.matches("\\d+'\\d+")) {
                    JOptionPane.showMessageDialog(dialog, "Height must be in the format x'y (e.g., 5'4).");
                    return;
                }
                String[] heightParts = heightText.split("'");
                int feet = Integer.parseInt(heightParts[0]);
                int inches = Integer.parseInt(heightParts[1]);

                if (feet > 10 || inches >= 12) {
                    JOptionPane.showMessageDialog(dialog, "Height must be realistic (e.g., less than 10 feet and 12 inches per foot).");
                    return;
                }
                double height = feet + (inches / 12.0);

                if (age > 105) {
                    JOptionPane.showMessageDialog(dialog, "Age must not exceed 105.");
                    return;
                }
                if (weight > 300) {
                    JOptionPane.showMessageDialog(dialog, "Weight must not exceed 300 kg.");
                    return;
                }
                user.setProfile(name, age, weight, height, gender);
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Age, weight, and height must be valid numbers.");
            }
        });

        JButton cancelButton = new JButton("Cancel");
        cancelButton.setBackground(Color.RED);
        cancelButton.setForeground(Color.WHITE);
        cancelButton.addActionListener(e -> dialog.dispose());
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setPreferredSize(new Dimension(400, 350));
        dialog.pack();
        dialog.setLocationRelativeTo(frame);
        dialog.setVisible(true);
    }

    private static void setGoals(JFrame frame, User user) {
        JTextField dailyStepsField = new JTextField();
        JTextField dailyWaterField = new JTextField();
        JTextField caloriesBurnedField = new JTextField();
        JDialog dialog = new JDialog(frame, "Set Goals", true);
        dialog.setLayout(new BorderLayout());
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new GridLayout(3, 2, 10, 10));
        inputPanel.add(new JLabel("Daily Steps Goal:"));
        inputPanel.add(dailyStepsField);
        inputPanel.add(new JLabel("Daily Water_Intake Goal (ML):"));
        inputPanel.add(dailyWaterField);
        inputPanel.add(new JLabel("Calories Burned Goal:"));
        inputPanel.add(caloriesBurnedField);
        dialog.add(inputPanel, BorderLayout.CENTER);
        JButton okButton = new JButton("OK");
        okButton.setBackground(Color.GREEN);
        okButton.setForeground(Color.WHITE);
        okButton.addActionListener(e -> {
            try {
                int dailySteps = Integer.parseInt(dailyStepsField.getText());
                double dailyWater = Double.parseDouble(dailyWaterField.getText());
                int caloriesBurned = Integer.parseInt(caloriesBurnedField.getText());
                if (dailySteps < 0) {
                    JOptionPane.showMessageDialog(dialog, "Daily steps goal cannot be negative.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (dailyWater < 0) {
                    JOptionPane.showMessageDialog(dialog, "Daily water intake goal cannot be negative.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                user.setGoal(dailySteps, dailyWater, caloriesBurned);
                dialog.dispose();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter valid numbers for all goals.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            }
        });
        JButton cancelButton = new JButton("Cancel");
        cancelButton.setBackground(Color.RED);
        cancelButton.setForeground(Color.WHITE);
        cancelButton.addActionListener(e -> dialog.dispose());
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setPreferredSize(new Dimension(400, 250));
        dialog.pack();
        dialog.setLocationRelativeTo(frame);
        dialog.setVisible(true);
    }
    private static void
    logActivity(JFrame frame, User user) {
        JTextField stepsField = new JTextField();
        JTextField waterIntakeField = new JTextField();
        JCheckBox saladCheckBox = new JCheckBox("Salad (50 cal)");
        JCheckBox grilledChickenCheckBox = new JCheckBox("Grilled Chicken (200 cal)");
        JCheckBox fruitCheckBox = new JCheckBox("Fruit (80 cal)");
        JCheckBox burgerCheckBox = new JCheckBox("Burger (500 cal)");
        JCheckBox pizzaCheckBox = new JCheckBox("Pizza (300 cal)");
        JCheckBox friesCheckBox = new JCheckBox("Fries (400 cal)");

        JDialog dialog = new JDialog(frame, "Log Activity", true);
        dialog.setLayout(new BorderLayout());
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new GridLayout(8, 1, 5, 5));
        inputPanel.add(new JLabel("Steps:"));
        inputPanel.add(stepsField);
        inputPanel.add(saladCheckBox);
        inputPanel.add(grilledChickenCheckBox);
        inputPanel.add(fruitCheckBox);
        inputPanel.add(burgerCheckBox);
        inputPanel.add(pizzaCheckBox);
        inputPanel.add(friesCheckBox);
        inputPanel.add(new JLabel("Water Intake (ML):"));
        inputPanel.add(waterIntakeField);
        dialog.add(inputPanel, BorderLayout.CENTER);
        JButton okButton = new JButton("OK");
        okButton.setBackground(Color.GREEN);
        okButton.setForeground(Color.WHITE);
        okButton.addActionListener(e -> {
            try {
                int steps = Integer.parseInt(stepsField.getText().trim());
                double waterIntake = Double.parseDouble(waterIntakeField.getText().trim());
                if (steps < 0) {
                    JOptionPane.showMessageDialog(dialog, "Steps cannot be negative.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (waterIntake < 0) {
                    JOptionPane.showMessageDialog(dialog, "Water intake cannot be negative.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                int totalCalories = 0;
                if (saladCheckBox.isSelected()) totalCalories += 50;
                if (grilledChickenCheckBox.isSelected()) totalCalories += 200;
                if (fruitCheckBox.isSelected()) totalCalories += 80;
                if (burgerCheckBox.isSelected()) totalCalories += 500;
                if (pizzaCheckBox.isSelected()) totalCalories += 300;
                if (friesCheckBox.isSelected()) totalCalories += 400;
                user.logActivity(steps, totalCalories, waterIntake);
                JOptionPane.showMessageDialog(dialog, "Activity logged successfully!");
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid input. Please enter numeric values for steps and water intake.", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "An error occurred while logging the activity. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        JButton cancelButton = new JButton("Cancel");
        cancelButton.setBackground(Color.RED);
        cancelButton.setForeground(Color.WHITE);
        cancelButton.addActionListener(e -> dialog.dispose());
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setPreferredSize(new Dimension(400, 300));
        dialog.pack();
        dialog.setLocationRelativeTo(frame);
        dialog.setVisible(true);
    }
    public static void resetGoals(User user) {
        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement("DELETE FROM Goals WHERE username = ?")) {
            pstmt.setString(1, user.username);
            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(null, "Goals reset successfully!");
        } catch (SQLException e) {
            System.out.println("Error resetting goals: " + e.getMessage());
        }
    }

    public static void deleteProgress(User user) {
        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement("DELETE FROM Activities WHERE username = ?")) {
            pstmt.setString(1, user.username);
            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(null, "Progress deleted successfully!");
        } catch (SQLException e) {
            System.out.println("Error deleting progress: " + e.getMessage());
        }
    }
}

class Database {
    private static final String url = "jdbc:mysql://localhost:3306/fitness ";
    private static final String username = "root";
    private static final String password = "";

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }
    public static void initializeDatabase() {
        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS Users (id INT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(255) NOT NULL UNIQUE, password TEXT NOT NULL , name TEXT, age INT, weight REAL, height REAL, gender TEXT)");
            stmt.execute("CREATE TABLE IF NOT EXISTS Activities (id INT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(255), steps INT, dailyFood TEXT, dailyWater DOUBLE, caloriesGained INT, caloriesBurned INT, FOREIGN KEY (username) REFERENCES Users(username))");
            stmt.execute("CREATE TABLE IF NOT EXISTS Goals (username VARCHAR(255) PRIMARY KEY, dailySteps INT, dailyWater DOUBLE, caloriesBurned INT, FOREIGN KEY (username) REFERENCES Users(username))");
        } catch (SQLException e) {
            System.out.println("Error initializing database: " + e.getMessage());
        }
    }
}

class User {

    public String username;
    public String password;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public void setProfile(String name, int age, double weight, double height, String gender) {
        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement("UPDATE Users SET name = ?, age = ?, weight = ?, height = ?, gender = ? WHERE username = ?")) {
            pstmt.setString(1, name);
            pstmt.setInt(2, age);
            pstmt.setDouble(3, weight);
            pstmt.setDouble(4, height);
            pstmt.setString(5, gender);
            pstmt.setString(6, username);
            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(null, "Profile updated successfully!");
        } catch (SQLException e) {
            System.out.println("Error updating profile: " + e.getMessage());
        }
    }

    public void
    viewProfile(JFrame frame) {
        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM Users WHERE username = ?")) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                JDialog dialog = new JDialog(frame, "Profile Details", true);
                dialog.setLayout(new BorderLayout());

                JTextArea profileArea = new JTextArea();
                profileArea.setEditable(false);
                profileArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

                StringBuilder profile = new StringBuilder();
                profile.append("Your Profile:\n\n");
                profile.append("Name: ").append(rs.getString("name")).append("\n");
                profile.append("Age: ").append(rs.getInt("age")).append("\n");
                profile.append("Weight (kg): ").append(rs.getDouble("weight")).append("\n");
                profile.append("Height (feet): ").append(rs.getDouble("height")).append("\n");
                profile.append("Gender: ").append(rs.getString("gender")).append("\n");

                profileArea.setText(profile.toString());
                JScrollPane scrollPane = new JScrollPane(profileArea);
                dialog.add(scrollPane, BorderLayout.CENTER);
                JButton okButton = new JButton("OK");
                okButton.setBackground(Color.GREEN);
                okButton.setForeground(Color.WHITE);
                okButton.addActionListener(e -> dialog.dispose());

                JPanel buttonPanel = new JPanel();
                buttonPanel.add(okButton);
                dialog.add(buttonPanel, BorderLayout.SOUTH);
                dialog.setPreferredSize(new Dimension(300, 200));
                dialog.pack();
                dialog.setLocationRelativeTo(frame);
                dialog.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(frame, "No profile found.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving profile: " + e.getMessage());
        }
    }

    public void setGoal(int dailySteps, double dailyWater, int caloriesBurned) {
        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(
                     "INSERT INTO Goals (username, dailySteps, dailyWater, caloriesBurned) VALUES (?, ?, ?, ?) " +
                             "ON DUPLICATE KEY UPDATE dailySteps = ?, dailyWater = ?, caloriesBurned = ?")) {
            pstmt.setString(1, username);
            pstmt.setInt(2, dailySteps);
            pstmt.setDouble(3, dailyWater);
            pstmt.setInt(4, caloriesBurned);
            pstmt.setInt(5, dailySteps);
            pstmt.setDouble(6, dailyWater);
            pstmt.setInt(7, caloriesBurned);
            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(null, "Goals set successfully!");
        } catch (SQLException e) {
            JDialog errorDialog = new JDialog((Frame) null, "Error", true);
            errorDialog.setLayout(new BorderLayout());
            JLabel errorMessage = new JLabel("Error setting goals: " + e.getMessage(), SwingConstants.CENTER);
            errorDialog.add(errorMessage, BorderLayout.CENTER);
            JButton okButton = new JButton("OK");
            okButton.setBackground(Color.GREEN);
            okButton.setForeground(Color.WHITE);
            okButton.addActionListener(e1 -> errorDialog.dispose());
            JPanel buttonPanel = new JPanel();
            buttonPanel.add(okButton);
            errorDialog.add(buttonPanel, BorderLayout.SOUTH);
            errorDialog.setPreferredSize(new Dimension(300, 150));
            errorDialog.pack();
            errorDialog.setLocationRelativeTo(null);
            errorDialog.setVisible(true);
        }
    }

    public void logActivity(int steps, int totalCalories, double waterIntake) {
        int caloriesBurned = calculateCaloriesBurned(steps);
        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(
                     "INSERT INTO Activities (username, steps, dailyFood, dailyWater, caloriesGained, caloriesBurned) VALUES (?, ?, ?, ?, ?, ?)")) {
            pstmt.setString(1, username);
            pstmt.setInt(2, steps);
            pstmt.setString(3, String.valueOf(totalCalories));
            pstmt.setDouble(4, waterIntake);
            pstmt.setInt(5, totalCalories);
            pstmt.setInt(6, caloriesBurned);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error logging activity: " + e.getMessage());
        }
    }

    private int calculateCaloriesBurned(int steps) {
        return (int) (steps * 0.04);
    }
    public void
    viewActivities(JFrame frame) {
        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM Activities WHERE username = ?")) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            StringBuilder activities = new StringBuilder("Your Activities:\n\n");
            while (rs.next()) {
                activities.append("Steps: ").append(rs.getInt("steps")).append(", ");
                activities.append("Calories Gained: ").append(rs.getInt("caloriesGained")).append(" calories, ");
                activities.append("Calories Burned: ").append(rs.getInt("caloriesBurned")).append(" calories, ");
                activities.append("Water Intake: ").append(rs.getDouble("dailyWater")).append(" ML\n");
            }

            if (activities.toString().equals("Your Activities:\n\n")) {
                activities.append("No activities logged.");
            }
            JDialog dialog = new JDialog(frame, "Activities Details", true);
            dialog.setLayout(new BorderLayout());
            JTextArea activitiesArea = new JTextArea();
            activitiesArea.setEditable(false);
            activitiesArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            activitiesArea.setText(activities.toString());
            JScrollPane scrollPane = new JScrollPane(activitiesArea);
            dialog.add(scrollPane, BorderLayout.CENTER);
            JButton okButton = new JButton("OK");
            okButton.setBackground(Color.GREEN);
            okButton.setForeground(Color.WHITE);
            okButton.addActionListener(e -> dialog.dispose());
            JPanel buttonPanel = new JPanel();
            buttonPanel.add(okButton);
            dialog.add(buttonPanel, BorderLayout.SOUTH);
            dialog.setPreferredSize(new Dimension(300, 300));
            dialog.pack();
            dialog.setLocationRelativeTo(frame);
            dialog.setVisible(true);
        } catch (SQLException e) {
            System.out.println("Error retrieving activities: " + e.getMessage());
        }
    }

    public void displayProgress(JFrame frame) {
        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(
                     "SELECT SUM(steps) AS totalSteps, SUM(caloriesGained) AS totalCaloriesGained, SUM(caloriesBurned) AS totalCaloriesBurned, SUM(dailyWater) AS totalWater FROM Activities WHERE username = ?")) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                int totalSteps = rs.getInt("totalSteps");
                int totalCaloriesGained = rs.getInt("totalCaloriesGained");
                int totalCaloriesBurned = rs.getInt("totalCaloriesBurned");
                double totalWater = rs.getDouble("totalWater");
                int dailySteps = 0;
                double dailyWater = 0;
                int caloriesBurnedGoal = 0;

                try (PreparedStatement goalPstmt = conn.prepareStatement("SELECT dailySteps, dailyWater, caloriesBurned FROM Goals WHERE username = ?")) {
                    goalPstmt.setString(1, username);
                    ResultSet goalRs = goalPstmt.executeQuery();
                    if (goalRs.next()) {
                        dailySteps = goalRs.getInt("dailySteps");
                        dailyWater = goalRs.getDouble("dailyWater");
                        caloriesBurnedGoal = goalRs.getInt("caloriesBurned");
                    }
                }
                int remainingSteps = dailySteps - totalSteps;
                int remainingCalories = caloriesBurnedGoal - totalCaloriesBurned;
                double remainingWater = dailyWater - totalWater;

                StringBuilder progress = new StringBuilder("Your Progress:\n\n");
                progress.append("Total Steps: ").append(totalSteps).append("\n");
                progress.append("Total Calories Gained: ").append(totalCaloriesGained).append(" calories\n");
                progress.append("Total Calories Burned: ").append(totalCaloriesBurned).append(" calories\n");
                progress.append("Total Water Intake: ").append(totalWater).append(" liters\n");
                progress.append("Remaining Steps: ").append(remainingSteps).append("\n");
                progress.append("Remaining Calories: ").append(remainingCalories).append(" calories\n");
                progress.append("Remaining Water Intake: ").append(remainingWater).append(" liters\n");
                JDialog dialog = new JDialog(frame, "Progress Details", true);
                dialog.setLayout(new BorderLayout());
                JTextArea progressArea = new JTextArea();
                progressArea.setEditable(false);
                progressArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
                progressArea.setText(progress.toString());
                JScrollPane scrollPane = new JScrollPane(progressArea);
                dialog.add(scrollPane, BorderLayout.CENTER);
                JButton okButton = new JButton("OK");
                okButton.setBackground(Color.GREEN);
                okButton.setForeground(Color.WHITE);
                okButton.addActionListener(e -> dialog.dispose());
                JPanel buttonPanel = new JPanel();
                buttonPanel.add(okButton);
                dialog.add(buttonPanel, BorderLayout.SOUTH);
                dialog.setPreferredSize(new Dimension(300, 300));
                dialog.pack();
                dialog.setLocationRelativeTo(frame);
                dialog.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(frame, "No progress data available.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            System.out.println("Error displaying progress: " + e.getMessage());
        }
    }
    public void displayProgressInChart(JFrame frame) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(
                     "SELECT SUM(caloriesGained) AS totalCaloriesGained, SUM(caloriesBurned) AS totalCaloriesBurned FROM Activities WHERE username = ?")) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                dataset.addValue(rs.getInt("totalCaloriesGained"), "Calories Gained", "Total");
                dataset.addValue(rs.getInt("totalCaloriesBurned"), "Calories Burned", "Total");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "Error retrieving progress data: " + e.getMessage());
            return;
        }
        int dailySteps = 0;
        double dailyWater = 0;
        int caloriesBurnedGoal = 0;

        try (Connection conn = Database.connect();
             PreparedStatement goalPstmt = conn.prepareStatement("SELECT dailySteps, dailyWater, caloriesBurned FROM Goals WHERE username = ?")) {
            goalPstmt.setString(1, username);
            ResultSet goalRs = goalPstmt.executeQuery();
            if (goalRs.next()) {
                dailySteps = goalRs.getInt("dailySteps");
                dailyWater = goalRs.getDouble("dailyWater");
                caloriesBurnedGoal = goalRs.getInt("caloriesBurned");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "Error retrieving goals: " + e.getMessage());
            return;
        }
        int remainingSteps = dailySteps;
        int remainingCalories = caloriesBurnedGoal;
        double remainingWater = dailyWater;
        dataset.addValue(remainingCalories, "Remaining Calories", "Total");
        dataset.addValue(remainingSteps, "Remaining Steps", "Total");
        dataset.addValue(remainingWater, "Remaining Water", "Total");

        JFreeChart chart = ChartFactory.createBarChart(
                "User  Progress",
                "Category",
                "Values",
                dataset
        );

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(800, 600));
        JFrame chartFrame = new JFrame("Progress Chart");
        chartFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        chartFrame.add(chartPanel);
        chartFrame.pack();
        chartFrame.setVisible(true);
    }

    public void resetGoals() {
        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement("DELETE FROM Goals WHERE username = ?")) {
            pstmt.setString(1, username);
            pstmt.executeUpdate();
            showCustomDialog("Goals reset successfully!");
        } catch (SQLException e) {
            showCustomDialog("Error resetting goals: " + e.getMessage());
        }
    }

    public void deleteProgress() {
        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement("DELETE FROM Activities WHERE username = ?")) {
            pstmt.setString(1, username);
            pstmt.executeUpdate();
            showCustomDialog("Progress deleted successfully!");
        } catch (SQLException e) {
            showCustomDialog("Error deleting progress: " + e.getMessage());
        }
    }
    private void showCustomDialog(String message) {
        JDialog dialog = new JDialog((Frame) null, "Message", true);
        dialog.setLayout(new BorderLayout());

        JLabel messageLabel = new JLabel(message, SwingConstants.CENTER);
        dialog.add(messageLabel, BorderLayout.CENTER);

        JButton okButton = new JButton("OK");
        okButton.setBackground(Color.GREEN);
        okButton.setForeground(Color.WHITE);
        okButton.addActionListener(e -> dialog.dispose());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(okButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setPreferredSize(new Dimension(300, 150));
        dialog.pack();
        dialog.setLocationRelativeTo(null);
        dialog.setVisible(true);
    }
    public void viewGoals(JFrame frame) {
        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM Goals WHERE username = ?")) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                JDialog dialog = new JDialog(frame, "Goals Details", true);
                dialog.setLayout(new BorderLayout());
                JTextArea goalsArea = new JTextArea();
                goalsArea.setEditable(false);
                goalsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
                StringBuilder goals = new StringBuilder("Your Goals:\n\n");
                goals.append("Daily Steps: ").append(rs.getInt("dailySteps")).append("\n");
                goals.append("Daily Water Intake: ").append(rs.getDouble("dailyWater")).append(" ML\n");
                goals.append("Calories Burned Goal: ").append(rs.getInt("caloriesBurned")).append(" calories\n");
                goalsArea.setText(goals.toString());
                JScrollPane scrollPane = new JScrollPane(goalsArea);
                dialog.add(scrollPane, BorderLayout.CENTER);

                JButton okButton = new JButton("OK");
                okButton.setBackground(Color.GREEN);
                okButton.setForeground(Color.WHITE);
                okButton.addActionListener(e -> dialog.dispose());

                JPanel buttonPanel = new JPanel();
                buttonPanel.add(okButton);
                dialog.add(buttonPanel, BorderLayout.SOUTH);

                dialog.setPreferredSize(new Dimension(300, 200));
                dialog.pack();
                dialog.setLocationRelativeTo(frame);
                dialog.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(frame, "No goals found.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving goals: " + e.getMessage());
        }
    }
}