package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import model.Session;

public class LoginMainFrame extends javax.swing.JFrame {

    private final CardLayout cards = new CardLayout();
    private final javax.swing.JPanel root = new javax.swing.JPanel(cards);
    private final Login loginPanel = new Login();
    private final CreateAccountPanel signupPanel = new CreateAccountPanel();

    public LoginMainFrame() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setTitle("OutFlow - Sign in");
        setSize(820, 520);
        setMinimumSize(new java.awt.Dimension(720, 460));
        setLocationRelativeTo(null);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(root, BorderLayout.CENTER);

        root.add(loginPanel, "login");
        root.add(signupPanel, "signup");

        loginPanel.setOnGoSignup(() -> {
            setTitle("OutFlow - Create account");
            cards.show(root, "signup");
        });
        signupPanel.setOnGoLogin(() -> {
            setTitle("OutFlow - Sign in");
            cards.show(root, "login");
        });

        loginPanel.setOnLoginSuccess(user -> {
            Session.setUser(user);
            MainFrame app = new MainFrame();
            app.setLocationRelativeTo(null);
            app.setVisible(true);
            dispose();
        });

        cards.show(root, "login");
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new LoginMainFrame().setVisible(true));
    }
}
