import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

/**
 * Represents a defensive shield composed of destructible blocks
 */
public class Shield {
    
    // Shield dimensions as specified in game_specs.md
    private static final int WIDTH = 80;
    private static final int HEIGHT = 60;
    private static final int BLOCK_ROWS = 8;
    private static final int BLOCK_COLS = 8;
    private static final int BLOCK_WIDTH = WIDTH / BLOCK_COLS;
    private static final int BLOCK_HEIGHT = HEIGHT / BLOCK_ROWS;
    
    private int x, y;
    private boolean[][] blocks;
    
    /**
     * Constructor for creating a shield
     * @param x top-left x position
     * @param y top-left y position
     */
    public Shield(int x, int y) {
        this.x = x;
        this.y = y;
        this.blocks = new boolean[BLOCK_ROWS][BLOCK_COLS];
        reset();
    }
    
    /**
     * Resets the shield to full condition
     */
    public void reset() {
        // Initialize all blocks as intact
        for (int row = 0; row < BLOCK_ROWS; row++) {
            for (int col = 0; col < BLOCK_COLS; col++) {
                // Create a bunker-like shape by only enabling certain blocks
                boolean isEnabled = true;
                
                // Create curved top and sides
                if (row < 2) {
                    // Top rows - curved shape
                    if (col < 2 || col >= BLOCK_COLS - 2) {
                        isEnabled = false;
                    }
                } else if (row == 2) {
                    // Third row - wider curve
                    if (col < 1 || col >= BLOCK_COLS - 1) {
                        isEnabled = false;
                    }
                }
                // Bottom rows are fully enabled for solid base
                
                blocks[row][col] = isEnabled;
            }
        }
    }
    
    /**
     * Handles a projectile hitting the shield
     * @param projectile the projectile that hit the shield
     * @return true if the shield was hit and damaged
     */
    public boolean hit(Projectile projectile) {
        Rectangle projectileRect = projectile.getBounds();
        
        // Check each block for collision
        for (int row = 0; row < BLOCK_ROWS; row++) {
            for (int col = 0; col < BLOCK_COLS; col++) {
                if (blocks[row][col]) {
                    Rectangle blockRect = new Rectangle(
                        x + col * BLOCK_WIDTH,
                        y + row * BLOCK_HEIGHT,
                        BLOCK_WIDTH,
                        BLOCK_HEIGHT
                    );
                    
                    if (projectileRect.intersects(blockRect)) {
                        // Destroy this block and surrounding blocks for more realistic damage
                        destroyBlockAndNeighbors(row, col);
                        return true;
                    }
                }
            }
        }
        
        return false;
    }
    
    /**
     * Destroys a block and its immediate neighbors for realistic damage
     * @param centerRow the row of the center block
     * @param centerCol the column of the center block
     */
    private void destroyBlockAndNeighbors(int centerRow, int centerCol) {
        // Destroy center block
        blocks[centerRow][centerCol] = false;
        
        // Destroy adjacent blocks with decreasing probability
        destroyIfExists(centerRow - 1, centerCol, 0.8); // Above
        destroyIfExists(centerRow + 1, centerCol, 0.8); // Below
        destroyIfExists(centerRow, centerCol - 1, 0.8); // Left
        destroyIfExists(centerRow, centerCol + 1, 0.8); // Right
        
        // Destroy diagonal neighbors with lower probability
        destroyIfExists(centerRow - 1, centerCol - 1, 0.5); // Top-left
        destroyIfExists(centerRow - 1, centerCol + 1, 0.5); // Top-right
        destroyIfExists(centerRow + 1, centerCol - 1, 0.5); // Bottom-left
        destroyIfExists(centerRow + 1, centerCol + 1, 0.5); // Bottom-right
    }
    
    /**
     * Destroys a block if it exists and passes probability check
     * @param row the row of the block
     * @param col the column of the block
     * @param probability probability of destruction (0.0 to 1.0)
     */
    private void destroyIfExists(int row, int col, double probability) {
        if (row >= 0 && row < BLOCK_ROWS && col >= 0 && col < BLOCK_COLS) {
            if (blocks[row][col] && Math.random() < probability) {
                blocks[row][col] = false;
            }
        }
    }
    
    /**
     * Draws the shield with its current damage state
     * @param g Graphics context
     */
    public void draw(Graphics g) {
        g.setColor(Color.LIGHT_GRAY);
        
        for (int row = 0; row < BLOCK_ROWS; row++) {
            for (int col = 0; col < BLOCK_COLS; col++) {
                if (blocks[row][col]) {
                    int blockX = x + col * BLOCK_WIDTH;
                    int blockY = y + row * BLOCK_HEIGHT;
                    g.fillRect(blockX, blockY, BLOCK_WIDTH, BLOCK_HEIGHT);
                    
                    // Add some texture to blocks
                    g.setColor(Color.DARK_GRAY);
                    g.drawRect(blockX, blockY, BLOCK_WIDTH, BLOCK_HEIGHT);
                    g.setColor(Color.LIGHT_GRAY);
                }
            }
        }
    }
    
    /**
     * Checks if the shield is completely destroyed
     * @return true if no blocks remain
     */
    public boolean isDestroyed() {
        for (int row = 0; row < BLOCK_ROWS; row++) {
            for (int col = 0; col < BLOCK_COLS; col++) {
                if (blocks[row][col]) {
                    return false;
                }
            }
        }
        return true;
    }
    
    // Getters for collision detection
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return WIDTH; }
    public int getHeight() { return HEIGHT; }
}