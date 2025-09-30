# Space Invaders - Java Game

A complete implementation of the classic Space Invaders arcade game built with Java Swing and AWT.

## Features

- **Classic Gameplay**: Authentic Space Invaders experience with all core mechanics
- **Multiple Levels**: Progressive difficulty with increasing speed and challenge
- **Destructible Shields**: Four defensive shields that degrade realistically when hit
- **Scoring System**: Different point values for different alien types
- **Lives System**: Three lives per game with visual indicators
- **Smooth Controls**: Responsive keyboard input with proper collision detection
- **Visual Polish**: Animated aliens, particle effects, and clean UI

## Game Controls

- **Left Arrow**: Move player left
- **Right Arrow**: Move player right  
- **Space Bar**: Fire laser
- **P Key**: Pause/Resume game
- **Enter Key**: Start game/Restart after game over

## How to Run

### Prerequisites
- Java Development Kit (JDK) 8 or later

### Running the Game

1. **Compile the game**:
   ```bash
   cd src
   javac *.java
   ```

2. **Run the game**:
   ```bash
   java Game
   ```

### Alternative: Using an IDE
- Open the project in your preferred Java IDE
- Set the `src` folder as the source directory
- Run the `Game.java` file as the main class

## Game Components

### Core Classes

- **`Game`**: Main application entry point and window management
- **`GamePanel`**: Main game panel handling rendering, game loop, and input
- **`Player`**: Player ship with movement and shooting capabilities
- **`Alien`**: Individual alien invaders with animation
- **`AlienSwarm`**: Manages the grid of aliens with synchronized movement
- **`Projectile`**: Laser shots from both player and aliens
- **`Shield`**: Defensive structures with destructible block system

### Game Mechanics

- **Alien Movement**: Grid-based movement with edge detection and dropping
- **Collision Detection**: Precise rectangle-based collision for all game objects
- **Scoring System**: 30 points for top row, 20 for middle rows, 10 for bottom row
- **Difficulty Scaling**: Aliens move faster as more are destroyed and with each level
- **Shield Damage**: Realistic block-by-block destruction with neighbor damage

## Project Structure

```
Java Project/
├── src/
│   ├── Game.java          # Main application class
│   ├── GamePanel.java     # Game rendering and logic
│   ├── Player.java        # Player ship implementation
│   ├── Alien.java         # Individual alien class
│   ├── AlienSwarm.java    # Alien grid management
│   ├── Projectile.java    # Laser projectile system
│   └── Shield.java        # Destructible shield implementation
├── game_specs.md          # Detailed game specifications
└── README.md              # This file
```

## Game Specifications

For detailed technical specifications, design decisions, and implementation details, see [`game_specs.md`](game_specs.md).

## Features Implemented

✅ Complete game loop with 60 FPS target  
✅ Player movement and shooting with cooldown  
✅ Alien swarm with synchronized movement and animation  
✅ Destructible shield system with realistic damage  
✅ Collision detection for all game objects  
✅ Scoring system with high score tracking  
✅ Lives system with visual indicators  
✅ Multiple game states (menu, playing, paused, game over)  
✅ Level progression with increasing difficulty  
✅ Smooth keyboard controls  
✅ Visual effects and animations  

## Future Enhancements

The game is designed to be extensible. Potential future enhancements include:
- Sound effects system
- Power-ups and special weapons
- Boss aliens with unique behavior
- Online high score leaderboard
- Customizable controls
- Enhanced visual effects

## Development

This game was developed following object-oriented principles with clean separation of concerns. The codebase is well-documented and follows Java naming conventions.

---

**Enjoy playing Space Invaders!** 🚀👾
