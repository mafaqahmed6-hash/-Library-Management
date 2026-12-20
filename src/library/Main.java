package library;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Application entry point. Run this class from NetBeans (Shift+F6). */
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // use default look and feel
        }
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
