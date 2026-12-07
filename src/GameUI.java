import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;

/** The application window. It hosts the GamePanel and saves progress when closed. */
public class GameUI extends JFrame {
    private final GamePanel panel;

    public GameUI() {
        super("Baccarat Practice and Score Tracker");
        panel = new GamePanel();
        setContentPane(panel);
        setJMenuBar(panel.createMenuBar());
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                panel.shutdown();
                dispose();
                System.exit(0);
            }
        });
        setSize(1120, 700);
        setMinimumSize(new Dimension(1000, 640));
        setLocationRelativeTo(null);
    }
}
