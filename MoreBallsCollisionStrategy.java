package bricker.brick_strategies;

import bricker.gameobjects.Ball;
import bricker.main.BrickerGameManager;
import danogl.GameObject;
import danogl.collisions.Layer;
import danogl.util.Counter;
import danogl.util.Vector2;

import java.util.Random;

/**
 * A collision strategy that spawns additional balls (pucks) upon collision with a brick.
 * The strategy creates new pucks that move in random directions, adding complexity to the game.
 *
 * @author Matan Melamed
 * @author Tamar Ronen
 */
public class MoreBallsCollisionStrategy implements CollisionStrategy {

    // Constants for ball and puck properties
    private static final float BALL_DIAMETER_RATION = 0.75f;  // Ratio of puck size to the main ball size
    private static final float PUCK_SPEED = 300;
    private static final int NUM_PUCKS = 2;
    private static final String PUCK_ASSETS_PATH = "assets/mockBall.png";
    private static final String PUCK_TAG_NAME = "puckBall";

    // References to game state objects
    private final Counter brickCounter;
    private final BrickerGameManager gameManager;

    /**
     * Constructs a MoreBallsCollisionStrategy.
     *
     * @param gameManager The game manager used to create new pucks and manage game objects.
     */
    public MoreBallsCollisionStrategy(BrickerGameManager gameManager) {
        this.brickCounter = gameManager.getBrickCounter();
        this.gameManager = gameManager;
    }

    /*
     * Creates a puck at a given position with a random velocity.
     * The puck is smaller than the main ball and moves at a constant speed in a random direction.
     */
    private void createPuck(Vector2 brickCenter) {
        int mainBallDiameter = gameManager.getMainBallDiameter();
        Vector2 dimensions = new Vector2(mainBallDiameter, mainBallDiameter).mult(BALL_DIAMETER_RATION);
        Ball puck = gameManager.createBall(PUCK_ASSETS_PATH, PUCK_TAG_NAME, dimensions, brickCenter);

        // Generate a random angle between 0 and PI to set the puck's velocity
        Random random = new Random();
        double angle = random.nextDouble() * Math.PI;
        float puckVelX = (float) Math.cos(angle) * PUCK_SPEED;
        float puckVelY = (float) Math.sin(angle) * PUCK_SPEED;

        puck.setVelocity(new Vector2(puckVelX, puckVelY));
    }

    /**
     * Handles the collision between a brick and another game object.
     * When a brick is hit, it is removed, and the brick counter is decremented.
     * Additionally, new pucks are spawned at the location of the brick.
     *
     * @param object1 The first game object involved in the collision (the brick).
     * @param object2 The second game object involved in the collision.
     */
    @Override
    public void onCollision(GameObject object1, GameObject object2) {
        // Remove the brick and decrement the brick counter
        if (gameManager.removeGameObject(object1, Layer.STATIC_OBJECTS)) {
            brickCounter.decrement();
        }

        // Create new pucks at the brick's location
        for (int i = 0; i < NUM_PUCKS; i++) {
            createPuck(object1.getCenter());
        }
    }
}
