package app;

import javax.swing.SwingUtilities;
import ui.LoginFrame;

public class Main {
    public static void main(String[] args) {
        // Ensure the UI launches on the correct thread to prevent flickering or crashes
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}