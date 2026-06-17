package bricker.brick_strategies;

import bricker.main.BrickerGameManager;
import danogl.util.Counter;

/**
 * Factory class for creating different types of collision strategies in the Bricker game.
 * Responsible for determining and returning the appropriate strategy based on a provided key.
 *
 *  <p>This class ensures that only a limited number of double-property strategies can exist
 *  at any given time.</p>
 *
 * @author Matan Melamed
 * @author Tamar Ronen
 */
public class CollisionFactory {

    // Constants representing different collision strategy types.
    private static final int EXTRA_BALLS = 0;
    private static final int EXTRA_PADDLE = 1;
    private static final int TURBO = 2;
    private static final int RETURN_DISQUALIFICATION = 3;
    private static final int DOUBLE_PROPERTY = 4;

    // Limits and configuration values.
    private static final int MAX_STRATEGIES = 2;
    private static final int NUM_UNIQ_STRATEGIES = 5;

    private final Counter strategyCounter;

    /**
     * Constructor for the CollisionFactory.
     * Initializes the strategy counter to track the number of active double-property strategies.
     */
    public CollisionFactory() {
        this.strategyCounter = new Counter();
    }

    /**
     * Creates and returns a collision strategy based on the specified key.
     *
     * @param chosenStrategy The key representing the desired strategy.
     * @param gameManager    The game manager, used to provide game state and object collections.
     * @return The collision strategy corresponding to the chosen key.
     */
    public CollisionStrategy buildCollisionStrategy(int chosenStrategy, BrickerGameManager gameManager) {
        switch (chosenStrategy) {
            case EXTRA_BALLS:
                return new MoreBallsCollisionStrategy(gameManager);
            case EXTRA_PADDLE:
                return new ExtraPaddleCollisionStrategy(gameManager);
            case TURBO:
                return new TurboCollisionStrategy(gameManager);
            case RETURN_DISQUALIFICATION:
                return new ReturnDisqualificationCollisionStrategy(gameManager);
            case DOUBLE_PROPERTY:
                // Allow creating double-property strategies only if the limit has not been reached.
                if (strategyCounter.value() < MAX_STRATEGIES) {
                    strategyCounter.increment();
                    return new DoublePropertyCollisionStrategy(this, gameManager,
                            NUM_UNIQ_STRATEGIES);
                }
            default:
                // Regular Bricks at 50% probability.
                return new BasicCollisionStrategy(gameManager);
        }
    }
}
