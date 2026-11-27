package view;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class Login extends JPanel {

    private Runnable onGoSignup;
    private java.util.function.Consumer<model.User> onLoginSuccess;

    private final JTextField username = new JTextField();
    private final JPasswordField password = new JPasswordField();
    private final JButton signin = new JButton("Sign in");
    private final JLabel signupLink = new JLabel("Sign up");

    public void setOnGoSignup(Runnable r) { this.onGoSignup = r; }
    public void setOnLoginSuccess(java.util.function.Consumer<model.User> c) { this.onLoginSuccess = c; }

    public Login() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        buildUI();
        wireEvents();
    }

    private void buildUI() {
        // LEFT banner
        JPanel left = new JPanel(new GridBagLayout());
        left.setBackground(new Color(0, 102, 204));
        left.setPreferredSize(new Dimension(340, 0));
        JLabel banner = new JLabel("<html><div style='width:260px;color:white;padding:20px;'>"
                + "<h1 style='margin:0 0 12px 0;font-size:26px;'>OutFlow</h1>"
                + "<p style='font-size:14px;line-height:1.5;'>Take control of your finances.<br>"
                + "Track income, manage expenses, and build better habits.</p>"
                + "</div></html>");
        left.add(banner);

        // RIGHT form
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(Color.WHITE);
        right.setBorder(new EmptyBorder(40, 48, 40, 48));

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setMaximumSize(new Dimension(320, 500));

        JLabel title = new JLabel("Welcome back");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(new Color(0, 102, 204));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Sign in to your account");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(120, 120, 120));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(title);
        form.add(Box.createVerticalStrut(6));
        form.add(subtitle);
        form.add(Box.createVerticalStrut(28));

        form.add(fieldLabel("Username"));
        form.add(Box.createVerticalStrut(6));
        styleField(username);
        form.add(username);
        form.add(Box.createVerticalStrut(16));

        form.add(fieldLabel("Password"));
        form.add(Box.createVerticalStrut(6));
        styleField(password);
        form.add(password);
        form.add(Box.createVerticalStrut(24));

        stylePrimaryButton(signin);
        form.add(signin);
        form.add(Box.createVerticalStrut(20));

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        footer.setOpaque(false);
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel hint = new JLabel("Don't have an account?");
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        hint.setForeground(new Color(100, 100, 100));
        signupLink.setFont(new Font("Segoe UI", Font.BOLD, 12));
        signupLink.setForeground(new Color(0, 102, 204));
        signupLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        footer.add(hint);
        footer.add(signupLink);
        form.add(footer);

        right.add(form);
        add(left, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setForeground(new Color(60, 60, 60));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void styleField(JComponent f) {
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        f.setPreferredSize(new Dimension(300, 40));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 214, 220)),
                new EmptyBorder(8, 12, 8, 12)));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void stylePrimaryButton(JButton b) {
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setBackground(new Color(0, 102, 204));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        b.setPreferredSize(new Dimension(300, 42));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void wireEvents() {
        signin.addActionListener(e -> doLogin());
        password.addActionListener(e -> doLogin());
        signupLink.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (onGoSignup != null) onGoSignup.run();
            }
        });
    }

    private void doLogin() {
        String user = username.getText().trim();
        String pass = new String(password.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter username and password.",
                    "Sign in", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            model.User u = new dao.UserDAO().login(user, pass);
            if (u == null) {
                JOptionPane.showMessageDialog(this, "Invalid username or password.",
                        "Sign in", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (onLoginSuccess != null) onLoginSuccess.accept(u);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Login failed: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
