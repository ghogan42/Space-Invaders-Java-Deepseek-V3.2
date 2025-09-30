import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

/**
 * Represents a laser shot from either the player or an alien
 */
public class Projectile {
    
    // Projectile dimensions as specified in game_specs.md
    private static final int WIDTH = 3;
    private static final int HEIGHT = 15;
    private static final int PLAYER_SPEED = -8; // Negative for upward movement
    private static final int ALIEN_SPEED = 4;  // Positive for downward movement
    
    private int x, y;
    private int speed;
    private boolean isPlayerShot;
    private boolean isActive;
    
    /**
     * Constructor for creating a projectile
     * @param x starting x position
     * @param y starting y position
     * @param isPlayerShot true if fired by player, false if by alien
     */
    public Projectile(int x, int y, boolean isPlayerShot) {
        this.x = x;
        this.y = y;
        this.isPlayerShot = isPlayerShot;
        this.speed = isPlayerShot ? PLAYER_SPEED : ALIEN_SPEED;
        this.isActive = true;
    }
    
    /**
     * Updates the projectile's position
     */
    public void update() {
        y += speed;
        
        // Deactivate if off screen
        if (y < 0 || y > Game.WINDOW_HEIGHT) {
            isActive = false;
        }
    }
    
    /**
     * Draws the projectile
     * @param g Graphics context
     */
    public void draw(Graphics g) {
        if (isPlayerShot) {
            g.setColor(Color.BLUE);
        } else {
            g.setColor(Color.RED);
        }
        
        g.fillRect(x, y, WIDTH, HEIGHT);
    }
    
    /**
     * Checks if projectile is off-screen
     * @return true if projectile is off-screen
     */
    public boolean isOffScreen() {
        return y < 0 || y > Game.WINDOW_HEIGHT;
    }
    
    /**
     * Checks if projectile is active
     * @return true if projectile is active
     */
    public boolean isActive() {
        return isActive;
    }
    
    /**
     * Gets whether this is a player projectile
     * @return true if fired by player
     */
    public boolean isPlayerShot() {
        return isPlayerShot;
    }
    
    /**
     * Gets the projectile's bounding rectangle for collision detection
     * @return Rectangle object
     */
    public Rectangle getBounds() {
        return new Rectangle(x, y, WIDTH, HEIGHT);
    }
    
    // Getters for collision detection
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return WIDTH; }
    public int getHeight() { return HEIGHT; }
}