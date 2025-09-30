import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Main class for the Space Invaders game
 * Creates the main application window and initializes the game panel
 */
public class Game {
    
    // Window dimensions as specified in game_specs.md
    public static final int WINDOW_WIDTH = 800;
    public static final int WINDOW_HEIGHT = 600;
    
    private JFrame mainFrame;
    private GamePanel gamePanel;
    
    public Game() {
        initializeGUI();
    }
    
    /**
     * Initializes the main game window and components
     */
    private void initializeGUI() {
        // Create the main frame
        mainFrame = new JFrame("Space Invaders");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setResizable(false);
        
        // Create the game panel
        gamePanel = new GamePanel();
        mainFrame.add(gamePanel);
        
        // Pack and center the window
        mainFrame.pack();
        mainFrame.setLocationRelativeTo(null);
        mainFrame.setVisible(true);
    }
    
    /**
     * Main entry point for the application
     */
    public static void main(String[] args) {
        // Use SwingUtilities to ensure thread safety
        SwingUtilities.invokeLater(() -> {
            new Game();
        });
    }
}