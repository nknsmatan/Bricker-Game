package bricker.brick_strategies;

import bricker.main.BrickerGameManager;
import danogl.GameObject;
import danogl.collisions.Layer;
import danogl.util.Counter;

/**
 * A collision strategy that spawns a heart object upon brick collision.
 * The heart object represents an additional life for the player.
 *
 * @author Matan Melamed
 * @author Tamar Ronen
 */
public class ReturnDisqualificationCollisionStrategy implements CollisionStrategy {

    private final Counter brickCounter;
    private final BrickerGameManager gameManager;

    /**
     * Constructs a ReturnDisqualificationCollisionStrategy.
     *
     * @param gameManager The game manager providing access to game objects and other game-related services.
     */
    public ReturnDisqualificationCollisionStrategy(BrickerGameManager gameManager) {
        this.brickCounter = gameManager.getBrickCounter();
        this.gameManager = gameManager;
    }

    /**
     * Handles the collision between a brick and another game object.
     * When the brick is hit, it is removed, the brick counter is decremented,
     * and a heart object is created at the brick's location.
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

        // Create a heart object at the brick's position
        gameManager.createHeart(object1.getCenter());
    }
}
