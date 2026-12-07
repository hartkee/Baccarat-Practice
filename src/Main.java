import java.awt.GraphicsEnvironment;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point. Opens the graphical window by default.
 * Run with the argument "console" for the text-based version.
 */
public class Main {
    public static void main(String[] args) {
        boolean console = args.length > 0 && args[0].equalsIgnoreCase("console");
        if (console || GraphicsEnvironment.isHeadless()) {
            new GameManager().start();
        } else {
            SwingUtilities.invokeLater(() -> {
                try {
                    UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
                } catch (Exception ignored) {
                    // fall back to the default look and feel
                }
                new GameUI().setVisible(true);
            });
        }
    }
}
