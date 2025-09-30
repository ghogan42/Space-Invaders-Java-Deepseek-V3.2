import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.util.List;

/**
 * Main game panel that handles rendering, game loop, and input
 */
public class GamePanel extends JPanel implements ActionListener, KeyListener {
    
    // Game states
    public static final int STATE_MENU = 0;
    public static final int STATE_PLAYING = 1;
    public static final int STATE_PAUSED = 2;
    public static final int STATE_GAME_OVER = 3;
    public static final int STATE_LEVEL_COMPLETE = 4;
    
    private int gameState = STATE_MENU;
    private Timer gameTimer;
    private final int FPS = 60;
    private final int DELAY = 1000 / FPS;
    
    // Game objects
    private Player player;
    private AlienSwarm alienSwarm;
    private List<Projectile> projectiles;
    private List<Shield> shields;
    
    // Game variables
    private int score = 0;
    private int highScore = 0;
    private int level = 1;
    private boolean[] keys;
    
    public GamePanel() {
        setPreferredSize(new Dimension(Game.WINDOW_WIDTH, Game.WINDOW_HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);
        
        initializeGame();
        startGameLoop();
    }
    
    /**
     * Initializes game objects and variables
     */
    private void initializeGame() {
        player = new Player();
        alienSwarm = new AlienSwarm();
        projectiles = new ArrayList<>();
        shields = new ArrayList<>();
        keys = new boolean[256];
        
        // Create shields
        int shieldSpacing = Game.WINDOW_WIDTH / 5;
        for (int i = 1; i <= 4; i++) {
            shields.add(new Shield(i * shieldSpacing - 40, 450));
        }
        
        resetGame();
    }
    
    /**
     * Starts the game timer for the main loop
     */
    private void startGameLoop() {
        gameTimer = new Timer(DELAY, this);
        gameTimer.start();
    }
    
    /**
     * Resets the game to initial state
     */
    public void resetGame() {
        score = 0;
        level = 1;
        player.reset();
        alienSwarm.initializeSwarm(level);
        projectiles.clear();
        
        // Reset shields
        for (Shield shield : shields) {
            shield.reset();
        }
        
        gameState = STATE_PLAYING;
    }
    
    /**
     * Main game loop called by timer
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (gameState == STATE_PLAYING) {
            updateGame();
        }
        repaint();
    }
    
    /**
     * Updates all game logic
     */
    private void updateGame() {
        // Handle player input
        handleInput();
        
        // Update game objects
        player.update();
        alienSwarm.update();
        updateProjectiles();
        
        // Check collisions
        checkCollisions();
        
        // Check game over conditions
        checkGameOver();
        
        // Check level complete
        if (alienSwarm.allAliensDestroyed()) {
            nextLevel();
        }
    }
    
    /**
     * Handles player input based on key states
     */
    private void handleInput() {
        if (keys[KeyEvent.VK_LEFT]) {
            player.moveLeft();
        }
        if (keys[KeyEvent.VK_RIGHT]) {
            player.moveRight();
        }
        if (keys[KeyEvent.VK_SPACE] && player.canShoot()) {
            Projectile shot = player.fire();
            if (shot != null) {
                projectiles.add(shot);
            }
        }
    }
    
    /**
     * Updates all projectiles and removes off-screen ones
     */
    private void updateProjectiles() {
        List<Projectile> projectilesToRemove = new ArrayList<>();
        
        for (Projectile projectile : projectiles) {
            projectile.update();
            
            // Remove projectiles that are off-screen
            if (projectile.isOffScreen()) {
                projectilesToRemove.add(projectile);
            }
        }
        
        projectiles.removeAll(projectilesToRemove);
        
        // Add alien projectiles
        Projectile alienShot = alienSwarm.getRandomShot();
        if (alienShot != null) {
            projectiles.add(alienShot);
        }
    }
    
    /**
     * Checks all collisions between game objects
     */
    private void checkCollisions() {
        checkPlayerProjectileCollisions();
        checkAlienProjectileCollisions();
        checkShieldCollisions();
    }
    
    /**
     * Checks collisions between player projectiles and aliens
     */
    private void checkPlayerProjectileCollisions() {
        List<Projectile> projectilesToRemove = new ArrayList<>();
        
        for (Projectile projectile : projectiles) {
            if (projectile.isPlayerShot()) {
                Alien hitAlien = alienSwarm.checkCollision(projectile);
                if (hitAlien != null) {
                    score += hitAlien.getPointValue();
                    projectilesToRemove.add(projectile);
                }
            }
        }
        
        projectiles.removeAll(projectilesToRemove);
    }
    
    /**
     * Checks collisions between alien projectiles and player
     */
    private void checkAlienProjectileCollisions() {
        List<Projectile> projectilesToRemove = new ArrayList<>();
        
        for (Projectile projectile : projectiles) {
            if (!projectile.isPlayerShot() && player.checkCollision(projectile)) {
                if (player.loseLife()) {
                    gameState = STATE_GAME_OVER;
                    if (score > highScore) {
                        highScore = score;
                    }
                }
                projectilesToRemove.add(projectile);
            }
        }
        
        projectiles.removeAll(projectilesToRemove);
    }
    
    /**
     * Checks collisions between projectiles and shields
     */
    private void checkShieldCollisions() {
        List<Projectile> projectilesToRemove = new ArrayList<>();
        
        for (Projectile projectile : projectiles) {
            for (Shield shield : shields) {
                if (shield.hit(projectile)) {
                    projectilesToRemove.add(projectile);
                    break;
                }
            }
        }
        
        projectiles.removeAll(projectilesToRemove);
    }
    
    /**
     * Checks if game over conditions are met
     */
    private void checkGameOver() {
        if (alienSwarm.hasReachedBottom() || player.getLives() <= 0) {
            gameState = STATE_GAME_OVER;
            if (score > highScore) {
                highScore = score;
            }
        }
    }
    
    /**
     * Advances to the next level
     */
    private void nextLevel() {
        level++;
        alienSwarm.initializeSwarm(level);
        projectiles.clear();
        player.resetPosition();
        
        // Reset shields for new level
        for (Shield shield : shields) {
            shield.reset();
        }
        
        gameState = STATE_LEVEL_COMPLETE;
        // Brief pause before next level starts
        new Timer(2000, e -> {
            gameState = STATE_PLAYING;
            ((Timer)e.getSource()).stop();
        }).start();
    }
    
    /**
     * Main rendering method
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        
        switch (gameState) {
            case STATE_MENU:
                drawMenu(g2d);
                break;
            case STATE_PLAYING:
            case STATE_PAUSED:
                drawGame(g2d);
                if (gameState == STATE_PAUSED) {
                    drawPauseScreen(g2d);
                }
                break;
            case STATE_GAME_OVER:
                drawGame(g2d);
                drawGameOverScreen(g2d);
                break;
            case STATE_LEVEL_COMPLETE:
                drawGame(g2d);
                drawLevelCompleteScreen(g2d);
                break;
        }
    }
    
    /**
     * Draws the main gameplay elements
     */
    private void drawGame(Graphics2D g2d) {
        // Draw game objects
        player.draw(g2d);
        alienSwarm.draw(g2d);
        
        for (Projectile projectile : projectiles) {
            projectile.draw(g2d);
        }
        
        for (Shield shield : shields) {
            shield.draw(g2d);
        }
        
        // Draw HUD
        drawHUD(g2d);
    }
    
    /**
     * Draws the heads-up display (score, lives, etc.)
     */
    private void drawHUD(Graphics2D g2d) {
        g2d.setColor(Color.WHITE);
        g2d.drawString("Score: " + score, 20, 20);
        g2d.drawString("High Score: " + highScore, Game.WINDOW_WIDTH - 120, 20);
        g2d.drawString("Lives: " + player.getLives(), 20, 40);
        g2d.drawString("Level: " + level, Game.WINDOW_WIDTH - 120, 40);
    }
    
    /**
     * Draws the main menu screen
     */
    private void drawMenu(Graphics2D g2d) {
        g2d.setColor(Color.WHITE);
        g2d.drawString("SPACE INVADERS", Game.WINDOW_WIDTH / 2 - 60, Game.WINDOW_HEIGHT / 2 - 40);
        g2d.drawString("Press ENTER to Start", Game.WINDOW_WIDTH / 2 - 70, Game.WINDOW_HEIGHT / 2);
        g2d.drawString("High Score: " + highScore, Game.WINDOW_WIDTH / 2 - 50, Game.WINDOW_HEIGHT / 2 + 40);
    }
    
    /**
     * Draws the pause screen overlay
     */
    private void drawPauseScreen(Graphics2D g2d) {
        g2d.setColor(new Color(0, 0, 0, 128)); // Semi-transparent black
        g2d.fillRect(0, 0, Game.WINDOW_WIDTH, Game.WINDOW_HEIGHT);
        g2d.setColor(Color.WHITE);
        g2d.drawString("PAUSED", Game.WINDOW_WIDTH / 2 - 30, Game.WINDOW_HEIGHT / 2);
        g2d.drawString("Press P to Resume", Game.WINDOW_WIDTH / 2 - 60, Game.WINDOW_HEIGHT / 2 + 30);
    }
    
    /**
     * Draws the game over screen
     */
    private void drawGameOverScreen(Graphics2D g2d) {
        g2d.setColor(new Color(0, 0, 0, 128));
        g2d.fillRect(0, 0, Game.WINDOW_WIDTH, Game.WINDOW_HEIGHT);
        g2d.setColor(Color.WHITE);
        g2d.drawString("GAME OVER", Game.WINDOW_WIDTH / 2 - 40, Game.WINDOW_HEIGHT / 2 - 20);
        g2d.drawString("Final Score: " + score, Game.WINDOW_WIDTH / 2 - 50, Game.WINDOW_HEIGHT / 2 + 10);
        g2d.drawString("Press ENTER to Play Again", Game.WINDOW_WIDTH / 2 - 80, Game.WINDOW_HEIGHT / 2 + 40);
    }
    
    /**
     * Draws the level complete screen
     */
    private void drawLevelCompleteScreen(Graphics2D g2d) {
        g2d.setColor(new Color(0, 0, 0, 128));
        g2d.fillRect(0, 0, Game.WINDOW_WIDTH, Game.WINDOW_HEIGHT);
        g2d.setColor(Color.WHITE);
        g2d.drawString("LEVEL " + level + " COMPLETE!", Game.WINDOW_WIDTH / 2 - 80, Game.WINDOW_HEIGHT / 2);
    }
    
    // KeyListener implementations
    @Override
    public void keyPressed(KeyEvent e) {
        keys[e.getKeyCode()] = true;
        
        // Handle special keys
        switch (e.getKeyCode()) {
            case KeyEvent.VK_ENTER:
                if (gameState == STATE_MENU || gameState == STATE_GAME_OVER) {
                    resetGame();
                }
                break;
            case KeyEvent.VK_P:
                if (gameState == STATE_PLAYING) {
                    gameState = STATE_PAUSED;
                } else if (gameState == STATE_PAUSED) {
                    gameState = STATE_PLAYING;
                }
                break;
        }
    }
    
    @Override
    public void keyReleased(KeyEvent e) {
        keys[e.getKeyCode()] = false;
    }
    
    @Override
    public void keyTyped(KeyEvent e) {
        // Not used
    }
}