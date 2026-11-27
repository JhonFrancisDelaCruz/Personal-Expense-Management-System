package main;

import view.LoginMainFrame;

/**
 * Main application entry point for NetBeans.
 * Starts at the Sign-in screen.
 */
public class main {
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> {
            new LoginMainFrame().setVisible(true);
        });
    }
}
