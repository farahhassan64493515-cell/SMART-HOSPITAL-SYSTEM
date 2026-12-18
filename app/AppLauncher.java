package app;

import gui.LoginScreen;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class AppLauncher {
    private AppLauncher() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Keep Swing's default look and feel when the platform one is unavailable.
            }
            new LoginScreen(new AppContext()).setVisible(true);
        });
    }
}
