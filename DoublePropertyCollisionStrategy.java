package bricker.brick_strategies;

import bricker.main.BrickerGameManager;
import danogl.GameObject;

import java.util.Random;

/**
 * A collision strategy that applies two independent collision behaviors simultaneously.
 * Each behavior is chosen randomly from a set of unique strategies.
 *
 * <p>This strategy encapsulates the functionality of two other collision strategies and
 * applies both when a collision occurs.</p>
 *
 * @author Matan Melamed
 * @author Tamar Ronen
 */
public class DoublePropertyCollisionStrategy implements CollisionStrategy {
    private final CollisionFactory collisionFactory;
    private final BrickerGameManager gameManager;
    private final int numUniqStrategies;
    private final CollisionStrategy firstStrategy;
    private final CollisionStrategy secondStrategy;

    /**
     * Constructs a DoublePropertyCollisionStrategy.
     *
     * @param collisionFactory  The factory used to create collision strategies.
     * @param gameManager       The game manager providing game context.
     * @param numUniqStrategies The number of unique strategies available for random selection.
     */
    public DoublePropertyCollisionStrategy(CollisionFactory collisionFactory, BrickerGameManager gameManager,
                                           int numUniqStrategies) {
        this.collisionFactory = collisionFactory;
        this.gameManager = gameManager;
        this.numUniqStrategies = numUniqStrategies;
        this.firstStrategy = getNewCollisionStrategy();
        this.secondStrategy = getNewCollisionStrategy();
    }

    /*
     * Randomly selects a new collision strategy from the available unique strategies.
     */
    private CollisionStrategy getNewCollisionStrategy() {
        Random rand = new Random();
        int randomProbability = rand.nextInt(numUniqStrategies);
        return collisionFactory.buildCollisionStrategy(randomProbability, gameManager);
    }

    /**
     * Handles the collision between a brick and another game object.
     * Applies the collision effects of both encapsulated strategies to the given objects.
     *
     * @param object1 The first game object involved in the collision.
     * @param object2 The second game object involved in the collision.
     */
    @Override
    public void onCollision(GameObject object1, GameObject object2) {
        firstStrategy.onCollision(object1, object2);
        secondStrategy.onCollision(object1, object2);
    }
}
