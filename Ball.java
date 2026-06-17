package bricker.gameobjects;

import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.gui.Sound;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

/**
 * Represents a ball in the Bricker game, which can collide with other objects.
 * The ball has a collision counter, a velocity modifier, and plays a sound upon collision.
 *
 * <p>This class is used for both the main ball and the pucks,
 * with different behaviors depending on the ball's tag.</p>
 *
 * @author Matan Melamed
 * @author Tamar Ronen
 */
public class Ball extends GameObject {

    // Constants for ball types and properties
    private static final String PUCK_BALL_TAG = "puckBall";
    private static final String MAIN_BALL_TAG = "mainBall";
    private final Renderable ballImage;
    private final Sound collisionSound;
    private int collisionCounter;
    private static final float VEL_REFACTOR = 1 / 1.4f;

    /**
     * Constructs a new Ball object.
     *
     * @param topLeftCorner The position of the top-left corner of the ball in window coordinates.
     * @param dimensions    The width and height of the ball in window coordinates.
     * @param renderable    The renderable representing the ball's appearance.
     * @param collisionSound The sound to play when the ball collides.
     */
    public Ball(Vector2 topLeftCorner, Vector2 dimensions, Renderable renderable, Sound collisionSound) {
        super(topLeftCorner, dimensions, renderable);
        this.ballImage = renderable;
        this.collisionSound = collisionSound;
        this.collisionCounter = 0;
    }

    /**
     * Returns the current collision counter for this ball.
     *
     * @return The collision counter.
     */
    public int getCollisionCounter() {
        return collisionCounter;
    }

    /**
     * Handles the logic when a collision occurs between this ball and another object.
     * If the ball is not the main ball or a puck, it checks if the ball has collided the maximum
     * allowed number of times,then resets its velocity and tag to match the behavior of the main ball.
     * The ball's velocity is also updated based on the collision's normal, and a collision sound is played.
     *
     * @param other     The other game object involved in the collision.
     * @param collision The details of the collision.
     */
    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);

        // If the ball is neither the main ball nor a puck, and its tag matches its collision counter - reset
        if (!this.getTag().equals(MAIN_BALL_TAG) && !this.getTag().equals(PUCK_BALL_TAG)) {
            if (Integer.parseInt(this.getTag()) == getCollisionCounter()) {
                this.renderer().setRenderable(ballImage); // Reset to original ball image
                this.setVelocity(this.getVelocity().mult(VEL_REFACTOR)); // Refactor velocity
                this.setTag(MAIN_BALL_TAG); // Set the tag to main ball
            }
        }

        // Flip the velocity based on the collision normal
        Vector2 newVel = getVelocity().flipped(collision.getNormal());
        setVelocity(newVel);

        // Play the collision sound
        collisionSound.play();

        // Increment the collision counter
        this.collisionCounter++;
    }
}
