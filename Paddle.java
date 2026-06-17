package bricker.gameobjects;

import bricker.main.BrickerGameManager;
import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.gui.UserInputListener;
import danogl.gui.rendering.Renderable;
import danogl.util.Counter;
import danogl.util.Vector2;

import java.awt.event.KeyEvent;

/**
 * Represents the paddle in the Bricker game.
 * The paddle can move left and right using user input and interacts with the ball.
 * The paddle may also have an extra paddle if certain conditions are met.
 *
 * @author Matan Melamed
 * @author Tamar Ronen
 */
public class Paddle extends GameObject {

    private static final float MOVEMENT_SPEED = 30f;
    private static final float PADDLE_LENGTH = 150;
    private static final float PADDLE_HEIGHT = 15;
    private static final int MAX_EXTRA_PADDLE_COLLISIONS = 4;
    private static final String EXTRA_PADDLE_NAME = "extraPaddle";

    private final UserInputListener inputListener;
    private final Vector2 windowDimensions;
    private final float paddleIndentation;
    private final Counter collisionCounter;
    private final BrickerGameManager gameManager;

    /**
     * Constructs a new Paddle object.
     *
     * @param position The position of the paddle in window coordinates.
     * @param paddleImage The image that represents the paddle.
     * @param inputListener The listener that captures user input for paddle movement.
     * @param paddleIndentation The distance between the paddle and the window's bottom edge.
     * @param gameManager The game manager of the current game.
     */
    public Paddle(Vector2 position, Renderable paddleImage, UserInputListener inputListener,
                  float paddleIndentation, BrickerGameManager gameManager) {
        super(position, new Vector2(PADDLE_LENGTH, PADDLE_HEIGHT), paddleImage);
        this.inputListener = inputListener;
        this.windowDimensions = gameManager.getWindowDimensions();
        this.paddleIndentation = paddleIndentation;
        this.gameManager = gameManager;
        this.collisionCounter = new Counter();
    }

    /**
     * Updates the paddle's position based on user input.
     * The paddle can move left and right and is constrained within the window boundaries.
     *
     * @param deltaTime The time elapsed since the last update.
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        Vector2 movementsDir = Vector2.ZERO;

        // Move paddle left if the left arrow key is pressed
        if (inputListener.isKeyPressed(KeyEvent.VK_LEFT)) {
            movementsDir = movementsDir.add(Vector2.LEFT.mult(MOVEMENT_SPEED));
        }

        // Move paddle right if the right arrow key is pressed
        if (inputListener.isKeyPressed(KeyEvent.VK_RIGHT)) {
            movementsDir = movementsDir.add(Vector2.RIGHT.mult(MOVEMENT_SPEED));
        }

        // Update the paddle's velocity
        setVelocity(movementsDir.mult(MOVEMENT_SPEED));

        // Constrain the paddle within the window boundaries
        float leftLocation = this.getTopLeftCorner().x();
        float rightLocation = this.getTopLeftCorner().x() + PADDLE_LENGTH;

        if (leftLocation <= 0) {
            // Keep paddle within the left boundary
            this.setTopLeftCorner(new Vector2(0, windowDimensions.y()
                    - (paddleIndentation + PADDLE_HEIGHT / 2)));
        }

        if (rightLocation >= windowDimensions.x()) {
            // Keep paddle within the right boundary
            this.setTopLeftCorner(new Vector2(windowDimensions.x() - PADDLE_LENGTH,
                    windowDimensions.y() - (paddleIndentation + PADDLE_HEIGHT / 2)));
        }
    }

    /**
     * Handles the collision between the paddle and other objects.
     * Increases the collision counter when colliding with the ball.
     * Removes the extra paddle if the maximum number of collisions has been reached.
     *
     * @param other The other game object involved in the collision (usually the ball).
     * @param collision The details of the collision.
     */
    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);

        // Increment the collision counter if the paddle collides with a ball
        if (other instanceof Ball) {
            collisionCounter.increment();
        }

        // Remove the extra paddle if the max number of collisions is reached
        if (collisionCounter.value() == MAX_EXTRA_PADDLE_COLLISIONS &&
                this.getTag().equals(EXTRA_PADDLE_NAME)) {
            gameManager.removeGameObject(this);
        }
    }
}
