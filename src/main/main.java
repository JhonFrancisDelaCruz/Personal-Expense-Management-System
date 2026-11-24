package main;

import view.MainFrame;

/**
 * Main application entry point for NetBeans.
 */
public class main {
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}
