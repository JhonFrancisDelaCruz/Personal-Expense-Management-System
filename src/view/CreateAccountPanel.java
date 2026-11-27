package view;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class CreateAccountPanel extends JPanel {

    private Runnable onGoLogin;

    private final JTextField fullName = new JTextField();
    private final JTextField username = new JTextField();
    private final JTextField email = new JTextField();
    private final JPasswordField password = new JPasswordField();
    private final JPasswordField confirmPassword = new JPasswordField();
    private final JButton createBtn = new JButton("Create Account");
    private final JLabel signinLink = new JLabel("Sign in");

    public void setOnGoLogin(Runnable r) { this.onGoLogin = r; }

    public CreateAccountPanel() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        buildUI();
        wireEvents();
    }

    private void buildUI() {
        JPanel left = new JPanel(new GridBagLayout());
        left.setBackground(new Color(0, 102, 204));
        left.setPreferredSize(new Dimension(340, 0));
        JLabel banner = new JLabel("<html><div style='width:260px;color:white;padding:20px;'>"
                + "<h1 style='margin:0 0 12px 0;font-size:26px;'>OutFlow</h1>"
                + "<p style='font-size:14px;line-height:1.5;'>Create your free account and start managing money with clarity.</p>"
                + "</div></html>");
        left.add(banner);

        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(Color.WHITE);
        right.setBorder(new EmptyBorder(28, 48, 28, 48));

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setMaximumSize(new Dimension(320, 700));

        JLabel title = new JLabel("Create Account");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(new Color(0, 102, 204));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Fill in your details below");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(120, 120, 120));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(title);
        form.add(Box.createVerticalStrut(4));
        form.add(subtitle);
        form.add(Box.createVerticalStrut(18));

        addField(form, "Full name", fullName);
        addField(form, "Username", username);
        addField(form, "Email", email);
        addField(form, "Password", password);
        addField(form, "Confirm password", confirmPassword);

        form.add(Box.createVerticalStrut(8));
        stylePrimaryButton(createBtn);
        form.add(createBtn);
        form.add(Box.createVerticalStrut(16));

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        footer.setOpaque(false);
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel hint = new JLabel("Already have an account?");
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        hint.setForeground(new Color(100, 100, 100));
        signinLink.setFont(new Font("Segoe UI", Font.BOLD, 12));
        signinLink.setForeground(new Color(0, 102, 204));
        signinLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        footer.add(hint);
        footer.add(signinLink);
        form.add(footer);

        right.add(form);
        add(left, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);
    }

    private void addField(JPanel form, String label, JComponent field) {
        form.add(fieldLabel(label));
        form.add(Box.createVerticalStrut(4));
        styleField(field);
        form.add(field);
        form.add(Box.createVerticalStrut(12));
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
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        f.setPreferredSize(new Dimension(300, 38));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 214, 220)),
                new EmptyBorder(6, 12, 6, 12)));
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
        createBtn.addActionListener(e -> doRegister());
        signinLink.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (onGoLogin != null) onGoLogin.run();
            }
        });
    }

    private void doRegister() {
        String full = fullName.getText().trim();
        String user = username.getText().trim();
        String mail = email.getText().trim();
        String pass = new String(password.getPassword());
        String confirm = new String(confirmPassword.getPassword());

        if (full.isEmpty() || user.isEmpty() || mail.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.",
                    "Create Account", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!pass.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.",
                    "Create Account", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (pass.length() < 4) {
            JOptionPane.showMessageDialog(this, "Password must be at least 4 characters.",
                    "Create Account", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!mail.contains("@")) {
            JOptionPane.showMessageDialog(this, "Enter a valid email.",
                    "Create Account", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            dao.UserDAO dao = new dao.UserDAO();
            if (dao.usernameExists(user)) {
                JOptionPane.showMessageDialog(this, "Username already taken.",
                        "Create Account", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (dao.emailExists(mail)) {
                JOptionPane.showMessageDialog(this, "Email already registered.",
                        "Create Account", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = dao.register(full, user, mail, pass);
            if (id < 0) {
                JOptionPane.showMessageDialog(this, "Registration failed.",
                        "Create Account", JOptionPane.ERROR_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(this, "Account created! You can sign in now.",
                    "Create Account", JOptionPane.INFORMATION_MESSAGE);
            if (onGoLogin != null) onGoLogin.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Registration failed: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
