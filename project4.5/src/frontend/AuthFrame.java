package frontend;

import backend.User;
import backend.UserDAO;
import frontend.components.RoundedButton;
import frontend.components.RectButton;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class AuthFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private UserDAO userDAO;

    // Login components
    private JTextField loginUsername;
    private JPasswordField loginPassword;

    // Signup components
    private JTextField signupFullName;
    private JTextField signupUsername;
    private JPasswordField signupPassword;
    private JPasswordField signupConfirmPassword;

    public AuthFrame() {
        userDAO = new UserDAO();
        setTitle("EasyKhata - Authentication");
        setSize(400, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(createLoginScreen(), "LOGIN");
        mainPanel.add(createSignupScreen(), "SIGNUP");

        add(mainPanel);
        setVisible(true);
    }

    private JPanel createLoginScreen() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(248, 249, 252));
        panel.setBorder(BorderFactory.createEmptyBorder(50, 30, 50, 30));

        JLabel title = new JLabel("Welcome Back");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setForeground(new Color(67, 97, 238));

        JLabel subtitle = new JLabel("Login to manage your khata");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitle.setForeground(new Color(107, 114, 128));

        loginUsername = createTextField("Username");
        loginPassword = createPasswordField("Password");

        RoundedButton loginBtn = new RoundedButton("LOGIN", 15);
        loginBtn.setBackground(new Color(67, 97, 238));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.addActionListener(e -> handleLogin());

        JButton goToSignup = new JButton("Don't have an account? Sign Up");
        goToSignup.setBorderPainted(false);
        goToSignup.setContentAreaFilled(false);
        goToSignup.setForeground(new Color(67, 97, 238));
        goToSignup.setAlignmentX(Component.CENTER_ALIGNMENT);
        goToSignup.addActionListener(e -> cardLayout.show(mainPanel, "SIGNUP"));

        panel.add(title);
        panel.add(Box.createVerticalStrut(10));
        panel.add(subtitle);
        panel.add(Box.createVerticalStrut(40));
        panel.add(new JLabel("Username"));
        panel.add(Box.createVerticalStrut(5));
        panel.add(loginUsername);
        panel.add(Box.createVerticalStrut(20));
        panel.add(new JLabel("Password"));
        panel.add(Box.createVerticalStrut(5));
        panel.add(loginPassword);
        panel.add(Box.createVerticalStrut(40));
        panel.add(loginBtn);
        panel.add(Box.createVerticalStrut(20));
        panel.add(goToSignup);

        return panel;
    }

    private JPanel createSignupScreen() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(248, 249, 252));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel title = new JLabel("Create Account");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setForeground(new Color(67, 97, 238));

        signupFullName = createTextField("Full Name");
        signupUsername = createTextField("Username");
        signupPassword = createPasswordField("Password");
        signupConfirmPassword = createPasswordField("Confirm Password");

        RoundedButton signupBtn = new RoundedButton("SIGN UP", 15);
        signupBtn.setBackground(new Color(76, 175, 80));
        signupBtn.setForeground(Color.WHITE);
        signupBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        signupBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        signupBtn.addActionListener(e -> handleSignup());

        JButton goToLogin = new JButton("Already have an account? Login");
        goToLogin.setBorderPainted(false);
        goToLogin.setContentAreaFilled(false);
        goToLogin.setForeground(new Color(67, 97, 238));
        goToLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        goToLogin.addActionListener(e -> cardLayout.show(mainPanel, "LOGIN"));

        panel.add(title);
        panel.add(Box.createVerticalStrut(30));
        panel.add(new JLabel("Full Name"));
        panel.add(Box.createVerticalStrut(5));
        panel.add(signupFullName);
        panel.add(Box.createVerticalStrut(15));
        panel.add(new JLabel("Username"));
        panel.add(Box.createVerticalStrut(5));
        panel.add(signupUsername);
        panel.add(Box.createVerticalStrut(15));
        panel.add(new JLabel("Password"));
        panel.add(Box.createVerticalStrut(5));
        panel.add(signupPassword);
        panel.add(Box.createVerticalStrut(15));
        panel.add(new JLabel("Confirm Password"));
        panel.add(Box.createVerticalStrut(5));
        panel.add(signupConfirmPassword);
        panel.add(Box.createVerticalStrut(30));
        panel.add(signupBtn);
        panel.add(Box.createVerticalStrut(20));
        panel.add(goToLogin);

        return panel;
    }

    private JTextField createTextField(String hint) {
        JTextField field = new JTextField();
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(209, 213, 219), 1, true),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return field;
    }

    private JPasswordField createPasswordField(String hint) {
        JPasswordField field = new JPasswordField();
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(209, 213, 219), 1, true),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return field;
    }

    private void handleLogin() {
        String username = loginUsername.getText().trim();
        String password = new String(loginPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            User user = userDAO.loginUser(username, password);
            if (user != null) {
                JOptionPane.showMessageDialog(this, "Welcome " + user.getFullName());
                new EasyKhataUI();
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleSignup() {
        String fullName = signupFullName.getText().trim();
        String username = signupUsername.getText().trim();
        String password = new String(signupPassword.getPassword());
        String confirmPassword = new String(signupConfirmPassword.getPassword());

        // Validations
        if (fullName.isEmpty() || username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!fullName.matches("[a-zA-Z ]+")) {
            JOptionPane.showMessageDialog(this, "Invalid name! Only alphabets allowed.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (username.length() < 4) {
            JOptionPane.showMessageDialog(this, "Username must be at least 4 characters", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this, "Password must be at least 6 characters", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            User user = new User(fullName, username, password);
            if (userDAO.registerUser(user)) {
                JOptionPane.showMessageDialog(this, "Account created successfully! Please login.");
                cardLayout.show(mainPanel, "LOGIN");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new AuthFrame();
        });
    }
}
