import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

/**
 * Represents the player's ship with movement and shooting capabilities
 */
public class Player {
    
    // Player dimensions as specified in game_specs.md
    private static final int WIDTH = 40;
    private static final int HEIGHT = 20;
    private static final int SPEED = 5;
    private static final int START_LIVES = 3;
    
    private int x, y;
    private int lives;
    private boolean canShoot;
    private long lastShotTime;
    private static final long SHOT_COOLDOWN = 500; // milliseconds
    
    public Player() {
        reset();
    }
    
    /**
     * Resets player to initial state
     */
    public void reset() {
        x = Game.WINDOW_WIDTH / 2 - WIDTH / 2;
        y = Game.WINDOW_HEIGHT - HEIGHT - 20;
        lives = START_LIVES;
        canShoot = true;
        lastShotTime = 0;
    }
    
    /**
     * Resets only the player's position (used between levels)
     */
    public void resetPosition() {
        x = Game.WINDOW_WIDTH / 2 - WIDTH / 2;
        canShoot = true;
    }
    
    /**
     * Updates player state (cooldowns, etc.)
     */
    public void update() {
        // Update shooting cooldown
        if (!canShoot) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastShotTime > SHOT_COOLDOWN) {
                canShoot = true;
            }
        }
    }
    
    /**
     * Moves player left, respecting screen boundaries
     */
    public void moveLeft() {
        x = Math.max(0, x - SPEED);
    }
    
    /**
     * Moves player right, respecting screen boundaries
     */
    public void moveRight() {
        x = Math.min(Game.WINDOW_WIDTH - WIDTH, x + SPEED);
    }
    
    /**
     * Fires a projectile from the player's position
     * @return Projectile object or null if cannot shoot
     */
    public Projectile fire() {
        if (canShoot) {
            canShoot = false;
            lastShotTime = System.currentTimeMillis();
            return new Projectile(x + WIDTH / 2 - 1, y, true);
        }
        return null;
    }
    
    /**
     * Checks if player can currently shoot
     * @return true if player can shoot
     */
    public boolean canShoot() {
        return canShoot;
    }
    
    /**
     * Handles player being hit by alien projectile
     * @return true if game over (no lives left)
     */
    public boolean loseLife() {
        lives--;
        resetPosition();
        return lives <= 0;
    }
    
    /**
     * Gets current number of lives
     * @return number of lives remaining
     */
    public int getLives() {
        return lives;
    }
    
    /**
     * Checks collision with a projectile
     * @param projectile the projectile to check
     * @return true if collision occurred
     */
    public boolean checkCollision(Projectile projectile) {
        if (projectile.isPlayerShot()) {
            return false; // Player projectiles don't hit player
        }
        
        Rectangle playerRect = new Rectangle(x, y, WIDTH, HEIGHT);
        Rectangle projectileRect = new Rectangle(
            projectile.getX(), projectile.getY(), 
            projectile.getWidth(), projectile.getHeight()
        );
        
        return playerRect.intersects(projectileRect);
    }
    
    /**
     * Draws the player ship
     * @param g Graphics context
     */
    public void draw(Graphics g) {
        g.setColor(Color.WHITE);
        
        // Draw main body
        g.fillRect(x, y, WIDTH, HEIGHT);
        
        // Draw cannon
        g.fillRect(x + WIDTH / 2 - 2, y - 10, 4, 10);
        
        // Draw lives indicator
        drawLivesIndicator(g);
    }
    
    /**
     * Draws lives indicator in top-left corner
     * @param g Graphics context
     */
    private void drawLivesIndicator(Graphics g) {
        g.setColor(Color.WHITE);
        g.drawString("Lives: " + lives, 20, Game.WINDOW_HEIGHT - 10);
        
        // Draw small ship icons for remaining lives
        for (int i = 0; i < lives; i++) {
            int iconX = 70 + i * 25;
            int iconY = Game.WINDOW_HEIGHT - 15;
            g.fillRect(iconX, iconY, 15, 8);
            g.fillRect(iconX + 6, iconY - 5, 3, 5);
        }
    }
    
    // Getters for collision detection
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return WIDTH; }
    public int getHeight() { return HEIGHT; }
}