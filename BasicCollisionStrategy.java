package bricker.brick_strategies;

import bricker.main.BrickerGameManager;
import danogl.GameObject;
import danogl.collisions.Layer;
import danogl.util.Counter;

/**
 * A basic implementation of the CollisionStrategy interface.
 * Handles the removal of a basic brick upon collision and decrements the brick counter.
 *
 * @author Matan Melamed
 * @author Tamar Ronen
 */
public class BasicCollisionStrategy implements CollisionStrategy {

    private final Counter brickCounter;
    private final BrickerGameManager gameManager;

    /**
     * Constructor for BasicCollisionStrategy.
     *
     * @param gameManager The game manager containing the game object collection and brick counter.
     */
    public BasicCollisionStrategy(BrickerGameManager gameManager) {
        this.brickCounter = gameManager.getBrickCounter();
        this.gameManager = gameManager;
    }

    /**
     * Handles collision between two game objects. If the first object belongs to the static objects
     * layer and is successfully removed, decrements the brick counter.
     *
     * @param object1 The first game object involved in the collision.
     * @param object2 The second game object involved in the collision.
     */
    @Override
    public void onCollision(GameObject object1, GameObject object2) {
        if (gameManager.removeGameObject(object1, Layer.STATIC_OBJECTS)) {
            this.brickCounter.decrement();
        }
    }
}
