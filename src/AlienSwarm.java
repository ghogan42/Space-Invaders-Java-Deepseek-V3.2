
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Manages the entire grid of aliens with synchronized movement and behavior
 */
public class AlienSwarm {
    
    // Grid configuration as specified in game_specs.md
    private static final int ROWS = 5;
    private static final int COLUMNS = 11;
    private static final int HORIZONTAL_SPACING = 50;
    private static final int VERTICAL_SPACING = 40;
    private static final int START_Y = 80;
    
    private Alien[][] aliens;
    private int direction; // 1 for right, -1 for left
    private int baseSpeed;
    private int currentSpeed;
    private long lastMoveTime;
    private long moveDelay;
    private Random random;
    private int aliensRemaining;
    
    public AlienSwarm() {
        aliens = new Alien[ROWS][COLUMNS];
        direction = 1;
        baseSpeed = 2;
        currentSpeed = baseSpeed;
        random = new Random();
        moveDelay = 500; // Initial movement delay in milliseconds
        lastMoveTime = System.currentTimeMillis();
    }
    
    /**
     * Initializes the alien swarm for a new level
     * @param level current game level for difficulty scaling
     */
    public void initializeSwarm(int level) {
        // Increase speed with level
        baseSpeed = 2 + (level - 1);
        currentSpeed = baseSpeed;
        moveDelay = Math.max(100, 500 - (level - 1) * 50); // Faster movement with higher levels
        
        // Create alien grid with different point values per row
        for (int row = 0; row < ROWS; row++) {
            int pointValue;
            if (row == 0) pointValue = 30; // Top row
            else if (row < 3) pointValue = 20; // Middle rows
            else pointValue = 10; // Bottom rows
            
            for (int col = 0; col < COLUMNS; col++) {
                int x = 50 + col * HORIZONTAL_SPACING;
                int y = START_Y + row * VERTICAL_SPACING;
                aliens[row][col] = new Alien(x, y, pointValue);
            }
        }
        
        aliensRemaining = ROWS * COLUMNS;
        direction = 1;
    }
    
    /**
     * Updates the alien swarm movement and behavior
     */
    public void update() {
        long currentTime = System.currentTimeMillis();
        
        // Move aliens at regular intervals
        if (currentTime - lastMoveTime > moveDelay) {
            moveSwarm();
            lastMoveTime = currentTime;
        }
        
        // Update alien animations
        updateAnimations();
    }
    
    /**
     * Moves the entire swarm horizontally and handles edge detection
     */
    private void moveSwarm() {
        boolean shouldDrop = false;
        
        // Check if any alien is at the edge
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                Alien alien = aliens[row][col];
                if (alien != null && alien.isAlive()) {
                    int newX = alien.getX() + (currentSpeed * direction);
                    
                    // Check if alien would go off screen
                    if (newX < 20 || newX > Game.WINDOW_WIDTH - alien.getWidth() - 20) {
                        shouldDrop = true;
                        break;
                    }
                }
            }
            if (shouldDrop) break;
        }
        
        // Move or drop aliens
        if (shouldDrop) {
            dropAndReverse();
        } else {
            moveHorizontally();
        }
    }
    
    /**
     * Moves all aliens horizontally
     */
    private void moveHorizontally() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                Alien alien = aliens[row][col];
                if (alien != null && alien.isAlive()) {
                    alien.move(currentSpeed * direction, 0);
                }
            }
        }
    }
    
    /**
     * Drops aliens down one level and reverses direction
     */
    private void dropAndReverse() {
        direction *= -1; // Reverse direction
        
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                Alien alien = aliens[row][col];
                if (alien != null && alien.isAlive()) {
                    alien.move(0, 20); // Drop down
                }
            }
        }
        
        // Increase speed as aliens get closer to bottom
        currentSpeed = Math.min(baseSpeed + 1, currentSpeed + 1);
    }
    
    /**
     * Updates animations for all aliens
     */
    private void updateAnimations() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                Alien alien = aliens[row][col];
                if (alien != null && alien.isAlive()) {
                    alien.updateAnimation();
                }
            }
        }
    }
    
    /**
     * Gets a random shot from a living alien
     * @return Projectile or null if no shot fired
     */
    public Projectile getRandomShot() {
        // Only fire if there are aliens remaining
        if (aliensRemaining == 0) return null;
        
        // Random chance to fire (adjustable for difficulty)
        if (random.nextInt(100) < 2) { // 2% chance per update
            List<Alien> livingAliens = new ArrayList<>();
            
            // Collect all living aliens
            for (int row = 0; row < ROWS; row++) {
                for (int col = 0; col < COLUMNS; col++) {
                    Alien alien = aliens[row][col];
                    if (alien != null && alien.isAlive()) {
                        livingAliens.add(alien);
                    }
                }
            }
            
            if (!livingAliens.isEmpty()) {
                // Select random alien to fire
                Alien shooter = livingAliens.get(random.nextInt(livingAliens.size()));
                return shooter.fire();
            }
        }
        
        return null;
    }
    
    /**
     * Checks collision between a projectile and any alien
     * @param projectile the projectile to check
     * @return the hit alien or null if no collision
     */
    public Alien checkCollision(Projectile projectile) {
        if (!projectile.isPlayerShot()) return null; // Only player projectiles hit aliens
        
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                Alien alien = aliens[row][col];
                if (alien != null && alien.isAlive() && alien.checkCollision(projectile)) {
                    alien.setAlive(false);
                    aliensRemaining--;
                    
                    // Increase speed as aliens are destroyed
                    if (aliensRemaining > 0) {
                        moveDelay = Math.max(50, moveDelay - 10);
                    }
                    
                    return alien;
                }
            }
        }
        return null;
    }
    
    /**
     * Checks if all aliens have been destroyed
     * @return true if no aliens remain
     */
    public boolean allAliensDestroyed() {
        return aliensRemaining == 0;
    }
    
    /**
     * Checks if any alien has reached the bottom of the screen
     * @return true if any alien is at player level
     */
    public boolean hasReachedBottom() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                Alien alien = aliens[row][col];
                if (alien != null && alien.isAlive() && alien.getY() > Game.WINDOW_HEIGHT - 100) {
                    return true;
                }
            }
        }
        return false;
    }
    
    /**
     * Draws all aliens in the swarm
     * @param g Graphics context
     */
    public void draw(Graphics g) {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                Alien alien = aliens[row][col];
                if (alien != null && alien.isAlive()) {
                    alien.draw(g);
                }
            }
        }
    }
    
    /**
     * Gets the number of remaining aliens
     * @return count of living aliens
     */
    public int getAliensRemaining() {
        return aliensRemaining;
    }
}
