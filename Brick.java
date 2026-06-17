package bricker.gameobjects;

import bricker.brick_strategies.CollisionStrategy;
import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

/**
 * Represents a brick in the Bricker game.
 * The brick can have different behaviors upon collision, determined by the assigned collision strategy.
 *
 * @author Matan Melamed
 * @author Tamar Ronen
 */
public class Brick extends GameObject {

    private final CollisionStrategy strategy;

    /**
     * Constructs a new Brick object.
     *
     * @param topLeftCorner The position of the top-left corner of the brick in window coordinates.
     * @param dimensions    The width and height of the brick in window coordinates.
     * @param renderable    The renderable representing the brick's appearance.
     * @param strategy      The collision strategy that defines the behavior when the brick collides
     *                      with other objects.
     */
    public Brick(Vector2 topLeftCorner, Vector2 dimensions, Renderable renderable, CollisionStrategy strategy) {
        super(topLeftCorner, dimensions, renderable);
        this.strategy = strategy;
    }

    /**
     * Handles the logic when a collision occurs between this brick and another game object.
     * It invokes the strategy's onCollision method to determine how the brick reacts to the collision.
     *
     * @param other     The other game object involved in the collision.
     * @param collision The details of the collision.
     */
    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);
        this.strategy.onCollision(this, other);
    }
}
