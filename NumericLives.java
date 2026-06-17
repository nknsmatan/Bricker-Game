package bricker.gameobjects;

import danogl.GameObject;
import danogl.gui.rendering.TextRenderable;
import danogl.util.Counter;
import danogl.util.Vector2;

import java.awt.*;

/**
 * Represents the player's lives in the Bricker game.
 * The number of lives is displayed on the screen and can be increased or decreased based on game events.
 * The color of the displayed lives changes as the number of lives decreases.
 *
 * @author Matan Melamed
 * @author Tamar Ronen
 */
public class NumericLives extends GameObject {

    private static final int DEFAULT_LIVES = 3;  // The default number of lives for the player
    private final Counter numLives;
    private final TextRenderable renderable;

    /**
     * Constructs a new NumericLives object.
     *
     * @param topLeftCorner The position of the top-left corner of the numeric lives display.
     * @param dimensions    The width and height of the numeric lives display in window coordinates.
     * @param textRenderable The renderable used to display the number of lives.
     */
    public NumericLives(Vector2 topLeftCorner, Vector2 dimensions, TextRenderable textRenderable) {
        super(topLeftCorner, dimensions, textRenderable);
        this.renderable = textRenderable;
        this.numLives = new Counter(DEFAULT_LIVES);
    }

    /**
     * Decreases the player's lives by 1.
     */
    public void decreaseLives() {
        this.numLives.decrement();
    }

    /**
     * Increases the player's lives by 1, up to the default number of lives.
     *
     * @return true if the lives were increased, false if the maximum number of lives is reached.
     */
    public boolean increaseLives() {
        if (numLives.value() <= DEFAULT_LIVES) {  // Prevent lives from exceeding the default maximum
            this.numLives.increment();
            return true;
        }
        return false;
    }

    /**
     * Returns the current number of lives.
     *
     * @return The current number of lives.
     */
    public int getLives() {
        return numLives.value();
    }

    /**
     * Resets the player's lives to the default value.
     */
    public void resetLives() {
        numLives.increaseBy(DEFAULT_LIVES);
    }

    /**
     * Updates the lives display and changes the color based on the current number of lives.
     * The color transitions from green to yellow to red as the number of lives decreases.
     *
     * @param deltaTime The time elapsed since the last update, used to update the state.
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);

        // Update the displayed number of lives
        renderable.setString(Integer.toString(numLives.value()));

        // Change the color of the lives display based on the number of lives
        switch (numLives.value()) {
            case DEFAULT_LIVES - 1:
                renderable.setColor(Color.yellow);  // Two life remaining
                break;
            case 1:
                renderable.setColor(Color.red);  // Last life remaining
                break;
            default:
                renderable.setColor(Color.green);  // More than one life remaining
                break;
        }
    }
}
