package bricker.brick_strategies;

import bricker.gameobjects.Ball;
import bricker.main.BrickerGameManager;
import danogl.GameObject;
import danogl.collisions.Layer;
import danogl.gui.ImageReader;
import danogl.gui.rendering.Renderable;
import danogl.util.Counter;

/**
 * A collision strategy that increases the speed of the main ball upon collision with a brick.
 * The ball's velocity is boosted, and the ball's appearance is changed to a red ball.
 *
 * @author Matan Melamed
 * @author Tamar Ronen
 */
public class TurboCollisionStrategy implements CollisionStrategy {

    // Constants for turbo ball properties
    private static final float VEL_FACTOR = 1.4f; // Factor by which the ball's velocity is increased
    private static final int MAX_COLLISION_TURBO = 6;
    private static final String RED_BALL_PATH = "assets/redball.png";
    private static final String MAIN_BALL_TAG = "mainBall";

    // Game objects and manager
    private final Ball mainBall;
    private final ImageReader imageReader;
    private final Counter brickCounter;
    private final BrickerGameManager gameManager;

    /**
     * Constructs a TurboCollisionStrategy.
     *
     * @param gameManager The game manager providing access to the main ball,
     *                   game objects, and other services.
     */
    public TurboCollisionStrategy(BrickerGameManager gameManager) {
        this.mainBall = gameManager.getBall();
        this.imageReader = gameManager.getImageReader();
        this.brickCounter = gameManager.getBrickCounter();
        this.gameManager = gameManager;
    }

    /**
     * Handles the collision event between the ball and a brick.
     * If the main ball collides with a brick, the ball's velocity is increased,
     * and its appearance is changed to a red ball.
     *
     * @param object1 The first game object involved in the collision (the brick).
     * @param object2 The second game object involved in the collision (the ball).
     */
    @Override
    public void onCollision(GameObject object1, GameObject object2) {
        // Remove the brick and decrement the brick counter
        if (gameManager.removeGameObject(object1, Layer.STATIC_OBJECTS)) {
            brickCounter.decrement();
        }

        // If the main ball is involved in the collision, apply the turbo effect
        if (object2.getTag().equals(MAIN_BALL_TAG)) {
            // Increase the collision counter for the main ball and set its new tag
            int redBallCounter = mainBall.getCollisionCounter() + MAX_COLLISION_TURBO;
            object2.setTag(Integer.toString(redBallCounter));

            // Increase the velocity of the main ball
            mainBall.setVelocity(mainBall.getVelocity().mult(VEL_FACTOR));

            // Change the ball's renderer to a red ball image
            Renderable newBallRenderer = imageReader.readImage(RED_BALL_PATH, true);
            mainBall.renderer().setRenderable(newBallRenderer);
        }
    }
}
