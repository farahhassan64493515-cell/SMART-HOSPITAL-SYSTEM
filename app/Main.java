package app;

import gui.LoginScreen;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AppContext context = new AppContext();
            LoginScreen shell = new LoginScreen(context);
            shell.setVisible(true);
        });
    }
}