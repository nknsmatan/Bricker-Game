package bricker.gameobjects;

import bricker.main.BrickerGameManager;
import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

/**
 * Represents a heart object in the Bricker game.
 * The heart is used to increase the player's lives when collected by the main paddle.
 * If the heart reaches the bottom of the window without being collected, it is removed from the game.
 *
 * @author Matan Melamed
 * @author Tamar Ronen
 */
public class Heart extends GameObject {

    private static final String MAIN_PADDLE_TAG = "MainPaddle";
    private final Vector2 windowDimensions;
    private final NumericLives numericLives;
    private final BrickerGameManager gameManager;

    /**
     * Constructs a new Heart object.
     *
     * @param topLeftCorner The position of the top-left corner of the heart in window coordinates.
     * @param dimensions    The width and height of the heart in window coordinates.
     * @param renderable    The renderable representing the heart's appearance.
     * @param gameManager   The game manager used to interact with game state.
     */
    public Heart(Vector2 topLeftCorner, Vector2 dimensions, Renderable renderable,
                 BrickerGameManager gameManager) {
        super(topLeftCorner, dimensions, renderable);
        this.windowDimensions = gameManager.getWindowDimensions();
        this.numericLives = gameManager.getNumericLives();
        this.gameManager = gameManager;
    }

    /**
     * Updates the heart's position and removes it if it goes off-screen.
     *
     * @param deltaTime Time elapsed since the last update, used to update the position.
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        Vector2 currentLocation = this.getTopLeftCorner();

        // Remove the heart if it goes past the bottom of the window
        if (currentLocation.y() >= windowDimensions.y()) {
            gameManager.removeGameObject(this);
        }
    }

    /**
     * Determines if the heart should collide with another game object.
     *
     * @param other The other game object involved in the collision.
     * @return True if the heart should collide with the other game object (i.e., the main paddle),
     *         false otherwise.
     */
    @Override
    public boolean shouldCollideWith(GameObject other) {
        return other.getTag().equals(MAIN_PADDLE_TAG); // Only collide with the main paddle
    }

    /**
     * Handles the collision event between the heart and another game object (main paddle).
     * If the main paddle collides with the heart, the player's lives are increased.
     * The heart is then removed from the game.
     *
     * @param other     The other game object involved in the collision (the main paddle).
     * @param collision The details of the collision.
     */
    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);

        // If the player has gained a life, update the game state
        if (numericLives.increaseLives()) {
            gameManager.addSingleLife(numericLives.getLives() - 1);
        }

        // Remove the heart from the game after collision
        gameManager.removeGameObject(this);
    }
}
