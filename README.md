# Bricker - Modular Brick Breaker Game

An object-oriented 2D Brick Breaker game implemented in Java using the danogl game engine. The project utilizes software design patterns, specifically the Strategy Pattern and Factory Pattern, to decouple brick collision behaviors from the core game objects.

## Architecture and Design Patterns

### 1. Strategy Pattern
Brick collision outcomes are encapsulated in separate classes implementing the CollisionStrategy interface. This allows the Brick class to execute diverse behaviors upon impact without changing its own implementation.

### 2. Factory Pattern
The CollisionFactory handles the instantiation of collision strategies based on randomized selection, managing properties like maximum thresholds for advanced strategies.

---

## Collision Strategies Explained

* BasicCollisionStrategy: The default behavior. Handles the structural removal of the brick from the static layer and decrements the global brick counter.
* MoreBallsCollisionStrategy: Spawns 2 additional sub-balls (pucks) at the brick's impact location. These pucks are scaled down to 75% of the main ball's diameter and are launched in randomized angular directions at a constant velocity.
* ExtraPaddleCollisionStrategy: Spawns a secondary, temporary paddle at the center of the screen to assist the player. The strategy scans the default layer beforehand to ensure only one extra paddle exists at any given time. The extra paddle automatically de-spawns after sustaining 4 ball collisions.
* TurboCollisionStrategy: Accelerates the main ball's velocity by a factor of 1.4 and modifies its visual rendering to a red texture. The ball monitors its own collision tracking, reverting back to normal speed and standard texture after 6 subsequent impacts.
* ReturnDisqualificationCollisionStrategy: Spawns a physical heart object that drops vertically from the broken brick's center. This object ignores other structural entities and interacts exclusively with the main paddle. Upon collection, it safely increments the player's numeric and graphic life counters up to the permitted maximum.
* DoublePropertyCollisionStrategy: A complex strategy that instantiates and executes two independent random strategies simultaneously upon a single brick collision. It recursively calls the factory up to a fixed structural depth threshold.

---

## Project Structure

* bricker.main.BrickerGameManager - Central coordinator managing game loop initialization, asset parsing, boundary collision setups, and state evaluation (win/loss criteria).
* bricker.gameobjects - Contains physical entity models including Ball, Paddle, Brick, Heart, and NumericLives.
* bricker.brick_strategies - Houses the CollisionStrategy execution classes and the operational CollisionFactory.

## Execution and Compilation

### Prerequisites
* Java JDK 11 or higher.
* danogl game engine library added to project dependencies.

### Running the Application
The game main entry point accepts command-line arguments to customize the grid setup:

java bricker.main.BrickerGameManager [number_of_rows] [bricks_per_row]

Example: java bricker.main.BrickerGameManager 5 6

If no arguments are provided, the game automatically initializes using a default 7x8 brick grid.
