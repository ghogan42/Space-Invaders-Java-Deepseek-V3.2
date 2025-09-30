# Space Invaders - Java Game Specification

## 1. Overview

This document outlines the specifications for creating a classic Space Invaders arcade game using Java's Swing and AWT libraries. The game will replicate the core mechanics and feel of the original, including player movement, alien invasion, defensive shields, scoring, and progressive difficulty.

**Project Structure**:
- `src/`: Source code directory
- `bin/`: Compiled output files
- `lib/`: Dependencies
- `assets/`: Game resources (images, sounds)

## 2. Core Gameplay & Mechanics

### 2.1. Game Objective

The player controls a laser cannon at the bottom of the screen. The objective is to destroy waves of descending aliens before they reach the bottom. The game features multiple levels with increasing difficulty.

### 2.2. Player

- The player controls a single ship located at the bottom of the screen
- The ship can only move horizontally (left and right)
- The ship can fire a single laser projectile at a time
- The player can only fire another shot after the previous one has hit an alien or gone off-screen
- **Lives System**: Player starts with 3 lives, loses one when hit by alien projectile
- **Movement Boundaries**: Player cannot move beyond screen edges

### 2.3. Aliens

- Aliens are arranged in a grid formation (5 rows of 11 aliens)
- The entire grid of aliens moves horizontally together
- When the grid reaches the edge of the screen, it drops down one level and reverses its horizontal direction
- Aliens periodically fire laser projectiles down at the player
- As more aliens are destroyed, the speed of the remaining aliens and their projectiles increases
- **Alien Types**: Different rows have different alien types with varying point values
- **Animation**: Aliens should have simple animation (alternating between two sprite frames)

### 2.4. Shields

- Four defensive shields are positioned between the player and the aliens
- Shields are destructible - they degrade piece by piece when hit by a projectile from either the player or an alien
- Shields provide temporary cover for the player
- **Shield Structure**: Each shield composed of 8x8 destructible blocks
- **Collision Logic**: Projectiles destroy individual shield blocks on contact

### 2.5. Scoring

- The player earns points for destroying aliens
- Different rows of aliens have different point values (top row: 30, middle rows: 20, bottom row: 10)
- **Bonus Points**: Destroying multiple aliens in quick succession provides bonus multipliers
- **High Score**: Persistent high score tracking across game sessions
- **Score Display**: Real-time score display during gameplay

### 2.6. Game States

- **Menu/Start Screen**: A simple screen with the game title, high score, and "Start Game" button
- **Game Active**: The main gameplay state with score and lives display
- **Level Complete**: Transition screen between levels
- **Game Over**: Occurs when the player loses all lives or aliens reach the bottom
- **Pause Screen**: Ability to pause and resume gameplay

## 3. Game Components (Class Structure)

### 3.1. Game (Main Class)

**Purpose**: Entry point of the application

**Responsibilities**:
- Creates the main JFrame window
- Instantiates and adds the GamePanel to the frame
- Sets window properties (title, size, closing operation, resizable: false)
- Manages application lifecycle

**Attributes**:
- `JFrame mainFrame`
- `GamePanel gamePanel`
- `static final int WINDOW_WIDTH = 800`
- `static final int WINDOW_HEIGHT = 600`

### 3.2. GamePanel (JPanel)

**Purpose**: The main component where the game is rendered and logic is managed

**Responsibilities**:
- Implements the main game loop using javax.swing.Timer
- Handles keyboard input for player movement and firing
- Manages all game objects (player, aliens, shields, projectiles)
- Checks for collisions between game objects
- Manages the game state (start, active, game over, pause)
- Renders all graphics to the screen using `paintComponent(Graphics g)`
- Manages score and lives tracking

**Key Methods**:
- `startGame()`: Initializes new game
- `resetGame()`: Resets game state
- `updateGame()`: Main game logic update
- `checkCollisions()`: Handles all collision detection
- `nextLevel()`: Advances to next level with increased difficulty

### 3.3. Player

**Purpose**: Represents the player's ship

**Attributes**:
- `int x, y`: Position coordinates
- `int width, height`: Dimensions of the player sprite
- `int speed`: Horizontal movement speed
- `int lives`: Number of remaining lives
- `Image sprite`: The player's ship image
- `boolean canShoot`: Cooldown flag for shooting

**Methods**:
- `moveLeft()`
- `moveRight()`
- `fire()`: Creates and returns a new Projectile object
- `draw(Graphics g)`
- `resetPosition()`: Resets to starting position
- `loseLife()`: Decrements lives and handles respawn

### 3.4. Alien

**Purpose**: Represents a single alien invader

**Attributes**:
- `int x, y`: Position coordinates
- `int width, height`: Dimensions of the alien sprite
- `Image[] sprites`: Array of animation frames
- `int pointValue`: Points awarded for destroying it
- `boolean isAlive`: Active state
- `int animationFrame`: Current animation frame

**Methods**:
- `draw(Graphics g)`
- `updateAnimation()`: Cycles through animation frames
- `fire()`: Creates and returns a new Projectile object

### 3.5. AlienSwarm

**Purpose**: Manages the entire grid of aliens

**Responsibilities**:
- Creates and initializes the grid of Alien objects
- Controls the synchronized movement of all aliens
- Implements the logic for dropping down and reversing direction
- Randomly selects aliens to fire projectiles
- Tracks the number of remaining aliens to adjust speed
- Manages alien animation synchronization

**Key Methods**:
- `initializeSwarm()`: Creates alien grid
- `updateMovement()`: Handles swarm movement logic
- `getRandomAlien()`: Selects alien for firing
- `increaseSpeed()`: Adjusts speed based on remaining aliens
- `allAliensDestroyed()`: Checks if level is complete

### 3.6. Projectile

**Purpose**: Represents a laser shot from either the player or an alien

**Attributes**:
- `int x, y`: Position coordinates
- `int width, height`: Dimensions of the projectile
- `int speed`: Vertical movement speed (positive for player, negative for aliens)
- `boolean isPlayerShot`: Differentiates between player and alien projectiles
- `boolean isActive`: Active state for cleanup

**Methods**:
- `update()`: Moves the projectile vertically
- `draw(Graphics g)`
- `isOffScreen()`: Checks if projectile is outside game bounds

### 3.7. Shield

**Purpose**: Represents a single defensive shield

**Structure**:
- A shield is composed of a 2D array of smaller, destructible blocks
- Each shield has 8x8 blocks for detailed destruction

**Attributes**:
- `int x, y`: Position coordinates
- `boolean[][] blocks`: 2D array representing intact blocks
- `int blockSize`: Size of individual shield blocks

**Methods**:
- `hit(Projectile p)`: Determines which part of the shield is hit and damages it accordingly
- `draw(Graphics g)`: Renders the current state of the shield
- `reset()`: Restores shield to full condition

### 3.8. GameStateManager

**Purpose**: Manages game states and transitions

**Responsibilities**:
- Tracks current game state (MENU, PLAYING, PAUSED, GAME_OVER, LEVEL_COMPLETE)
- Handles state transitions
- Manages score persistence
- Controls game flow and timing

## 4. Technical Specifications

### 4.1. Window & Display

- **Framework**: Java Swing (JFrame)
- **Dimensions**: 800x600 pixels (Width x Height)
- **Layout**: BorderLayout with GamePanel in CENTER
- **Fullscreen**: Not supported (fixed window size)
- **Double Buffering**: Enabled for smooth rendering

### 4.2. Graphics & Rendering

**Rendering**: Use `java.awt.Graphics2D` within the GamePanel's `paintComponent` method with anti-aliasing

**Asset Specifications**:
- **Player Ship**: 40x20 pixel sprite with simple design
- **Aliens**: 30x30 pixel sprites, at least two different designs
- **Shields**: 80x60 pixel structures composed of destructible blocks
- **Projectiles**: 3x15 pixel rectangles
- **Background**: Solid black (#000000)

**Color Scheme**:
- Player: White (#FFFFFF)
- Aliens: Green (#00FF00) and variations
- Projectiles: Player (Blue #0000FF), Aliens (Red #FF0000)
- Shields: Light Gray (#C0C0C0)

**Note**: Use Graphics methods (`fillRect`, `fillOval`) for initial implementation, with option to load sprite images later.

### 4.3. Input Handling

- **Device**: Keyboard
- **Controls**:
  - **Left Arrow Key**: Move player left
  - **Right Arrow Key**: Move player right
  - **Space Bar**: Fire projectile
  - **P Key**: Pause/Resume game
  - **Enter Key**: Start game/Confirm selections

**Input Implementation**:
- Use `KeyListener` interface in GamePanel
- Handle both key pressed and released events
- Implement smooth movement with key state tracking

### 4.4. Game Loop & Timing

- Use `javax.swing.Timer` with 60 FPS target (16ms interval)
- Implement frame-rate independent movement using delta time
- Separate update and render cycles

**Game Loop Sequence**:
1. Process user input
2. Update game object positions and states
3. Perform collision detection
4. Handle game logic (scoring, level progression)
5. Repaint the screen

### 4.5. Performance Considerations

- **Object Pooling**: Reuse projectile objects instead of creating/destroying
- **Collision Optimization**: Use spatial partitioning for efficient collision detection
- **Memory Management**: Proper cleanup of inactive objects
- **Rendering Optimization**: Only redraw changed areas when possible

## 5. Collision Detection Logic

### 5.1. Collision Types

- **Player Projectile vs. Alien**: Rectangle intersection, remove both objects, update score
- **Alien Projectile vs. Player**: Rectangle intersection, player loses life, game over if no lives remain
- **Projectile vs. Shield**: Point collision with shield blocks, destroy individual blocks
- **Alien vs. Shield**: Rectangle intersection, destroy contacted shield blocks
- **Alien vs. Bottom**: Y-position check, game over if any alien reaches player level

### 5.2. Implementation Details

- Use `Rectangle.intersects()` for bounding box collisions
- For shield collisions, calculate which specific block was hit
- Optimize by only checking relevant object pairs

## 6. Sound & Effects

### 6.1. Sound Effects

- **Player Shoot**: Short laser sound
- **Alien Shoot**: Different laser sound
- **Alien Hit**: Explosion sound
- **Player Hit**: Damage sound
- **Shield Hit**: Block destruction sound
- **Level Complete**: Success sound
- **Game Over**: Failure sound

### 6.2. Visual Effects

- **Explosions**: Simple particle effects when aliens are destroyed
- **Screen Shake**: Brief screen shake on player hit
- **Text Animations**: Score updates with pop effect

## 7. Level Progression & Difficulty

### 7.1. Level System

- **Level 1**: Base speed, standard alien formation
- **Level 2-5**: Progressive speed increases
- **Level 6+**: Maximum speed, additional challenges

### 7.2. Difficulty Scaling

- **Alien Speed**: Increases with each level and as aliens are destroyed
- **Alien Fire Rate**: Increases with level progression
- **Movement Patterns**: More complex patterns in higher levels

## 8. Development Guidelines

### 8.1. Code Organization

- Follow Java naming conventions
- Use meaningful variable and method names
- Implement proper encapsulation
- Separate concerns between classes

### 8.2. Testing Strategy

- Unit test individual components
- Integration test game mechanics
- Manual testing for gameplay feel
- Performance testing for frame rate stability

### 8.3. Asset Management

- Organize assets in dedicated directory
- Use relative paths for portability
- Implement asset loading error handling

## 9. Future Enhancements

- **Power-ups**: Temporary weapon upgrades or shields
- **Boss Aliens**: Special aliens with unique behavior
- **Multiple Weapon Types**: Different projectile behaviors
- **Online High Scores**: Network connectivity for leaderboards
- **Customizable Controls**: Key rebinding options

## 10. Success Criteria

- Smooth 60 FPS gameplay
- Responsive controls with no input lag
- Accurate collision detection
- Progressive difficulty curve
- Polished visual presentation
- Stable performance across multiple levels