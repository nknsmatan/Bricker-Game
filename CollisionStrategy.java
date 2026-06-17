package bricker.brick_strategies;

import danogl.GameObject;

/**
 * Defines the behavior for collision strategies in the Bricker game.
 * Classes implementing this interface must define the specific actions to be
 * taken when two game objects collide.
 *
 * @author Matan Melamed
 * @author Tamar Ronen
 */
public interface CollisionStrategy {

    /**
     * Handles the logic for a collision between two game objects.
     *
     * @param object1 The first game object involved in the collision.
     * @param object2 The second game object involved in the collision.
     */
    void onCollision(GameObject object1, GameObject object2);
}
