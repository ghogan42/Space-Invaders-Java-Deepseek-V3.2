import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

/**
 * Represents a single alien invader
 */
public class Alien {
    
    // Alien dimensions as specified in game_specs.md
    private static final int WIDTH = 30;
    private static final int HEIGHT = 30;
    
    private int x, y;
    private int pointValue;
    private boolean isAlive;
    private int animationFrame;
    private long lastAnimationTime;
    private static final long ANIMATION_DELAY = 500; // milliseconds
    
    /**
     * Constructor for creating an alien
     * @param x starting x position
     * @param y starting y position
     * @param pointValue points awarded for destroying this alien
     */
    public Alien(int x, int y, int pointValue) {
        this.x = x;
        this.y = y;
        this.pointValue = pointValue;
        this.isAlive = true;
        this.animationFrame = 0;
        this.lastAnimationTime = System.currentTimeMillis();
    }
    
    /**
     * Updates alien animation
     */
    public void updateAnimation() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastAnimationTime > ANIMATION_DELAY) {
            animationFrame = (animationFrame + 1) % 2; // Alternate between 0 and 1
            lastAnimationTime = currentTime;
        }
    }
    
    /**
     * Moves the alien
     * @param dx horizontal movement
     * @param dy vertical movement
     */
    public void move(int dx, int dy) {
        x += dx;
        y += dy;
    }
    
    /**
     * Fires a projectile from the alien
     * @return Projectile object
     */
    public Projectile fire() {
        return new Projectile(x + WIDTH / 2 - 1, y + HEIGHT, false);
    }
    
    /**
     * Draws the alien
     * @param g Graphics context
     */
    public void draw(Graphics g) {
        if (!isAlive) return;
        
        // Different colors for different point values (visual variety)
        if (pointValue == 30) {
            g.setColor(Color.GREEN); // Top row aliens
        } else if (pointValue == 20) {
            g.setColor(Color.CYAN); // Middle rows
        } else {
            g.setColor(Color.MAGENTA); // Bottom row
        }
        
        // Draw alien body with simple animation
        if (animationFrame == 0) {
            // Frame 1: Normal alien
            g.fillRect(x, y, WIDTH, HEIGHT);
            g.fillRect(x - 5, y + HEIGHT, 10, 5); // Left leg
            g.fillRect(x + WIDTH - 5, y + HEIGHT, 10, 5); // Right leg
        } else {
            // Frame 2: Alien with different leg position
            g.fillRect(x, y, WIDTH, HEIGHT);
            g.fillRect(x - 3, y + HEIGHT, 6, 5); // Left leg
            g.fillRect(x + WIDTH - 3, y + HEIGHT, 6, 5); // Right leg
        }
        
        // Draw alien eyes
        g.setColor(Color.BLACK);
        g.fillRect(x + 8, y + 8, 4, 4);
        g.fillRect(x + WIDTH - 12, y + 8, 4, 4);
    }
    
    /**
     * Checks collision with a projectile
     * @param projectile the projectile to check
     * @return true if collision occurred
     */
    public boolean checkCollision(Projectile projectile) {
        if (!isAlive || !projectile.isPlayerShot()) {
            return false; // Only player projectiles can hit aliens
        }
        
        Rectangle alienRect = new Rectangle(x, y, WIDTH, HEIGHT);
        Rectangle projectileRect = projectile.getBounds();
        
        return alienRect.intersects(projectileRect);
    }
    
    /**
     * Gets the alien's bounding rectangle for collision detection
     * @return Rectangle object
     */
    public Rectangle getBounds() {
        return new Rectangle(x, y, WIDTH, HEIGHT);
    }
    
    // Getters and setters
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return WIDTH; }
    public int getHeight() { return HEIGHT; }
    public int getPointValue() { return pointValue; }
    public boolean isAlive() { return isAlive; }
    public void setAlive(boolean alive) { this.isAlive = alive; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
}