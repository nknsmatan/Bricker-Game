package bricker.brick_strategies;

import bricker.main.BrickerGameManager;
import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.collisions.Layer;
import danogl.util.Counter;
import danogl.util.Vector2;

/**
 * A collision strategy that adds an extra paddle to the game when a specific game object collides.
 * This strategy ensures that a new paddle appears if it doesn't already exist in the game.
 *
 * <p>The extra paddle will be created at a specific position when the collision occurs and
 * only if there is no existing extra paddle.</p>
 *
 * @author Matan Melamed
 * @author Tamar Ronen
 */
public class ExtraPaddleCollisionStrategy implements CollisionStrategy {

    private static final String EXTRA_PADDLE_NAME = "extraPaddle";
    private static final float SCREEN_RATIO = 0.5f;

    private final GameObjectCollection gameObjects;
    private final Vector2 windowDimensions;
    private final Counter brickCounter;
    private final BrickerGameManager gameManager;

    /**
     * Constructs an ExtraPaddleCollisionStrategy.
     *
     * @param gameManager The game manager providing access to game objects and the game state.
     */
    public ExtraPaddleCollisionStrategy(BrickerGameManager gameManager) {
        this.gameObjects = gameManager.getGameObjects();
        this.windowDimensions = gameManager.getWindowDimensions();
        this.brickCounter = gameManager.getBrickCounter();
        this.gameManager = gameManager;
    }

    /*
     * Creates an extra paddle at a specific location on the screen.
     * The paddle will be positioned based on the screen size and ratio.
     */
    private void createExtraPaddle() {
        Vector2 initialPaddleCenter = windowDimensions.mult(SCREEN_RATIO);
        float paddleIndentation = windowDimensions.y() * SCREEN_RATIO;
        gameManager.createPaddle(initialPaddleCenter, EXTRA_PADDLE_NAME, paddleIndentation);
    }

    /**
     * Handles the collision between a brick and another game object.
     * The brick is removed, and the brick counter is decremented.
     * If no extra paddle exists, a new extra paddle is created.
     *
     * @param object1 The first game object involved in the collision.
     * @param object2 The second game object involved in the collision.
     */
    @Override
    public void onCollision(GameObject object1, GameObject object2) {
        if (gameManager.removeGameObject(object1, Layer.STATIC_OBJECTS)) {
            brickCounter.decrement();
        }

        // Check if the extra paddle already exists
        for (GameObject gameObject : gameObjects.objectsInLayer(Layer.DEFAULT)) {
            if (gameObject.getTag().equals(EXTRA_PADDLE_NAME)) {
                return;
            }
        }

        // If no extra paddle exists, create one
        createExtraPaddle();
    }
}
