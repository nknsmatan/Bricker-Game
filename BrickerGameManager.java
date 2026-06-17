package bricker.main;

import bricker.brick_strategies.CollisionFactory;
import bricker.brick_strategies.CollisionStrategy;
import bricker.gameobjects.*;
import danogl.GameManager;
import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.collisions.Layer;
import danogl.components.CoordinateSpace;
import danogl.gui.*;
import danogl.gui.rendering.Renderable;
import danogl.gui.rendering.TextRenderable;
import danogl.util.Counter;
import danogl.util.Vector2;

import java.awt.event.KeyEvent;
import java.util.Random;

/**
 * The main game manager for the Bricker game, responsible for initializing, running the game loop,
 * and handling the interaction between game objects like the ball, paddle, bricks, and walls.
 * It also manages the game state, including win/loss conditions.
 *
 * @author Matan Melamed
 * @author Tamar Ronen
 */
public class BrickerGameManager extends GameManager {

    // Default values for the game setup
    private static final int DEFAULT_NUM_ROWS = 7;
    private static final int DEFAULT_BRICKS_PER_ROW = 8;
    private static final int DEFAULT_BRICK_HEIGHT = 15;
    private static final int START_X_OF_BRICKS = 18;
    private static final int START_Y_OF_BRICKS = 10;
    private static final int SPACE_BETWEEN_BRICKS = 5;
    private static final int RANDOM_PROBABILITY = 10;

    private static final int BALL_DIAMETER = 20;
    private static final float BALL_SPEED = 250;

    private static final int NUMBER_OF_WALLS = 3;
    private static final int NUM_OF_VERTICAL_WALLS  = 2;
    private static final float WALL_THICKNESS = 15;
    private static final int LEFT_WALL_INDEX = 0;
    private static final int RIGHT_WALL_INDEX = 1;
    private static final int TOP_WALL_INDEX = 2;

    private static final float PADDLE_INDENTATION = 40;

    private static final float SCREEN_RATIO = 0.5f;

    private static final int NUMERIC_LIVES_INDENTATION = 33;
    private static final int NUMERIC_LIVES_DIMENSION = 25;
    private static final int NUMERIC_LIVES_MAXIMUM = 4;

    private static final int GRAPHIC_LIVES_INDENTATION_X = 25;
    private static final int GRAPHIC_LIVES_INDENTATION_Y = 30;
    private static final int GRAPHIC_LIVES_SPACE = 30;
    private static final int GRAPHIC_LIVES_DIMENSION = 25;

    // File paths for assets
    private static final String BRICK_ASSETS_PATH = "assets/brick.png";
    private static final String BALL_ASSETS_PATH = "assets/ball.png";
    private static final String COLLISION_SOUND_ASSETS_PATH = "assets/blop.wav";
    private static final String PADDLE_ASSETS_PATH = "assets/paddle.png";
    private static final String BACKGROUND_ASSETS_PATH = "assets/DARK_BG2_small.jpeg";
    private static final String TEXT_RENDERABLE_STRING = "numeric lives";
    private static final String HEART_ASSETS_PATH = "assets/heart.png";

    // Messages for game outcomes
    private static final String VICTORY_ANNOUNCEMENT = "You won! Play again?";
    private static final String LOSS_ANNOUNCEMENT = "You lose! Play again?";

    // Tags for game objects
    private static final String MAIN_BALL_TAG = "mainBall";
    private static final String MAIN_PADDLE_TAG = "MainPaddle";

    // Constants for window size and argument length
    private static final int DEFAULT_WINDOW_WIDTH = 700;
    private static final int DEFAULT_WINDOW_HEIGHT = 500;
    private static final int ARGUMENT_LENGTH = 2;

    private int numRows;
    private int bricksPerRow;

    private Ball ball;
    private NumericLives numericLives;
    private GameObject[] hearts;
    private Counter brickCounter;

    // Utilities for game management
    private Vector2 windowDimensions;
    private WindowController windowController;
    private UserInputListener inputListener;
    private ImageReader imageReader;
    private SoundReader soundReader;

    /**
     * Constructs a new BrickerGameManager instance, setting the default number of rows and bricks per row.
     *
     * @param windowTitle The title to display on the window.
     * @param windowDimensions The dimensions of the game window.
     */
    public BrickerGameManager(String windowTitle, Vector2 windowDimensions) {
        super(windowTitle, windowDimensions);
        this.numRows = DEFAULT_NUM_ROWS;
        this.bricksPerRow = DEFAULT_BRICKS_PER_ROW;
    }

    /**
     * Initializes the game, setting up the game elements such as the ball, paddle, bricks, walls,
     * and background.
     *
     * @param imageReader The image reader used to load game assets.
     * @param soundReader The sound reader used to load sound assets.
     * @param inputListener The listener for user input (keyboard).
     * @param windowController The controller for window actions.
     */
    @Override
    public void initializeGame(ImageReader imageReader, SoundReader soundReader,
                               UserInputListener inputListener, WindowController windowController) {
        this.imageReader = imageReader;
        this.soundReader = soundReader;
        this.windowController = windowController;
        this.inputListener = inputListener;
        super.initializeGame(imageReader, soundReader, inputListener, windowController);
        windowDimensions = windowController.getWindowDimensions();
        brickCounter = new Counter();
        ball = createBall(BALL_ASSETS_PATH, MAIN_BALL_TAG, new Vector2(BALL_DIAMETER, BALL_DIAMETER),
                windowDimensions.mult(SCREEN_RATIO));
        setMainBallVelocity();
        createNumericLives();
        createBricks();
        createPaddle(setPaddleInitialCenter(), MAIN_PADDLE_TAG, PADDLE_INDENTATION);
        createWalls();
        createBackground();
        createLivesIcon();
    }

    /**
     * Updates the game each frame and checks for game end conditions.
     *
     * @param deltaTime The time elapsed since the last update.
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        checkForGameEnd();
    }

    /**
     * Adds a single life icon to the UI at the specified index.
     *
     * @param lifeIndex The index where the heart icon will be added.
     */
    public void addSingleLife(int lifeIndex) {
        Renderable heartRender = imageReader.readImage(HEART_ASSETS_PATH,true);
        float startX = WALL_THICKNESS + GRAPHIC_LIVES_INDENTATION_X;
        GameObject livesIcon = new GameObject(new Vector2(startX + GRAPHIC_LIVES_SPACE * (lifeIndex),
                windowDimensions.y()-GRAPHIC_LIVES_INDENTATION_Y),
                new Vector2(GRAPHIC_LIVES_DIMENSION, GRAPHIC_LIVES_DIMENSION), heartRender);
        gameObjects().addGameObject(livesIcon, Layer.UI);
        hearts[lifeIndex] = livesIcon;
    }

    /**
     * Creates a heart object to be dropped into the game world when certain conditions are met.
     *
     * @param spawnLocation The location where the heart will spawn.
     */
    public void createHeart(Vector2 spawnLocation) {
        Renderable heartImage = imageReader.readImage(HEART_ASSETS_PATH,true);
        Heart heart = new Heart(spawnLocation, new Vector2(GRAPHIC_LIVES_DIMENSION, GRAPHIC_LIVES_DIMENSION),
                heartImage, this);
        heart.setVelocity(Vector2.DOWN.mult(100));
        gameObjects().addGameObject(heart);
    }

    /**
     * Creates the ball for the game and adds it to the game world.
     *
     * @param image The image of the ball.
     * @param ballTag The tag to assign to the ball for identification.
     * @param ballDimension The dimensions of the ball.
     * @param ballPosition The position where the ball will be placed.
     * @return The created Ball object.
     */
    public Ball createBall(String image, String ballTag, Vector2 ballDimension, Vector2 ballPosition) {
        Renderable ballImage = imageReader.readImage(image, true);
        Sound collisionSound = soundReader.readSound(COLLISION_SOUND_ASSETS_PATH);
        Ball ball = new Ball(Vector2.ZERO, ballDimension, ballImage, collisionSound);
        ball.setTag(ballTag);
        ball.setCenter(ballPosition);
        gameObjects().addGameObject(ball);
        return ball;
    }

    /**
     * Creates the paddle at a specific position in the window.
     *
     * @param initialCenterPosition The initial center position of the paddle.
     * @param paddleTag The tag used to identify the paddle.
     * @param paddleIndentation The indentation of the paddle from the window's bottom.
     */
    public void createPaddle(Vector2 initialCenterPosition, String paddleTag, float paddleIndentation) {
        Renderable paddleImage = imageReader.readImage(PADDLE_ASSETS_PATH, true);
        GameObject paddle = new Paddle(Vector2.ZERO, paddleImage, inputListener, paddleIndentation, this);
        paddle.setCenter(initialCenterPosition);
        paddle.setTag(paddleTag);
        gameObjects().addGameObject(paddle);
    }

    /**
     * Retrieves the current brick counter.
     *
     * @return The current value of the brick counter.
     */
    public Counter getBrickCounter() {
        return brickCounter;
    }

    /**
     * Retrieves the current window dimensions.
     *
     * @return The window dimensions as a Vector2.
     */
    public Vector2 getWindowDimensions() {
        return windowDimensions;
    }

    /**
     * Retrieves the image reader used for loading assets.
     *
     * @return The ImageReader object.
     */
    public ImageReader getImageReader() {
        return imageReader;
    }

    /**
     * Retrieves the main ball object.
     *
     * @return The Ball object.
     */
    public Ball getBall() {
        return ball;
    }

    /**
     * Retrieves the game objects' collection.
     *
     * @return The GameObjectCollection holding all game objects.
     */
    public GameObjectCollection getGameObjects() {
        return gameObjects();
    }

    /**
     * Removes an object from the default layer.
     * @param object the object to remove
     * @return false if the object does not exist in the collection, or it exists but is already queued for
     * removal,true if removal was successful.
     */
    public boolean removeGameObject(GameObject object) {
        return gameObjects().removeGameObject(object);
    }

    /**
     * Removes an object from a specific layer.
     * @param object the object to remove
     * @param layer the number of the layer
     * @return false if the object does not exist in the collection, or it exists but is already queued for
     * removal,true if removal was successful.
     */
    public boolean removeGameObject(GameObject object,int layer) {
        return gameObjects().removeGameObject(object,layer);
    }

    /**
     * Retrieves the diameter of the main ball.
     *
     * @return The ball's diameter.
     */
    public int getMainBallDiameter() {
        return BALL_DIAMETER;
    }

    /**
     * Retrieves the numeric lives object.
     *
     * @return The numeric lives object.
     */
    public NumericLives getNumericLives() {
        return numericLives;
    }

    /*
     * Creates the numeric lives icon and adds it to the game world.
     */
    private void createLivesIcon() {
        hearts = new GameObject[NUMERIC_LIVES_MAXIMUM];
        for (int i = 0; i < numericLives.getLives(); i++) {
            addSingleLife(i);
        }
    }

    /*
     * Creates the numeric lives object and display that is shown on the UI.
     */
    private void createNumericLives() {
        TextRenderable textRenderable = new TextRenderable(TEXT_RENDERABLE_STRING);
        NumericLives numericLives = new NumericLives(new Vector2(WALL_THICKNESS,
                windowDimensions.y()-NUMERIC_LIVES_INDENTATION),
                new Vector2(NUMERIC_LIVES_DIMENSION, NUMERIC_LIVES_DIMENSION), textRenderable);
        gameObjects().addGameObject(numericLives, Layer.UI);
        this.numericLives = numericLives;
    }

    /*
     * Creates the background image for the game and sets it as the background layer.
     */
    private void createBackground() {
        Renderable backgroundImage = imageReader.readImage(BACKGROUND_ASSETS_PATH, false);
        GameObject background = new GameObject(Vector2.ZERO, windowDimensions, backgroundImage);
        background.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        gameObjects().addGameObject(background, Layer.BACKGROUND);
    }

    /*
     * Creates and places the bricks in the game world based on the number of rows and bricks per row.
     */
    private void createBricks() {
        float brickWidth = setBrickWidth();
        float brickHeight = setBrickHeight();
        Renderable brickImage = imageReader.readImage(BRICK_ASSETS_PATH, true);
        for (int row = 0; row < numRows; row++) {
            for (int col = 0; col < bricksPerRow; col++) {
                Vector2 brickPosition =
                        new Vector2(START_X_OF_BRICKS + col * (brickWidth + SPACE_BETWEEN_BRICKS),
                                START_Y_OF_BRICKS + row * (brickHeight + SPACE_BETWEEN_BRICKS));
                GameObject brick = new Brick(brickPosition, new Vector2(brickWidth, brickHeight),
                        brickImage, setBrickCollisionStrategy());
                brickCounter.increment();
                gameObjects().addGameObject(brick, Layer.STATIC_OBJECTS);
            }
        }
    }

    /*
     * Sets the collision strategy for the bricks with some randomness.
     */
    private CollisionStrategy setBrickCollisionStrategy() {
        Random rand = new Random();
        int randomProbability = rand.nextInt(RANDOM_PROBABILITY);
        CollisionFactory collisionFactory = new CollisionFactory();
        return collisionFactory.buildCollisionStrategy(randomProbability, this);
    }

    /*
     * Sets the width of the bricks so they fit within the window, considering wall thickness and spacing.
     */
    private float setBrickWidth() {
        return (windowDimensions.x() - NUM_OF_VERTICAL_WALLS * WALL_THICKNESS)
                / bricksPerRow - SPACE_BETWEEN_BRICKS;
    }

    /*
     * Sets the height of the bricks, adjusting if necessary to fit the window vertically.
     */
    private float setBrickHeight() {
        float brickHeight = DEFAULT_BRICK_HEIGHT;
        if ((brickHeight + SPACE_BETWEEN_BRICKS) * numRows >= windowDimensions.y()
                - WALL_THICKNESS - PADDLE_INDENTATION) {
            brickHeight = (windowDimensions.y() - WALL_THICKNESS - PADDLE_INDENTATION)
                    / numRows - SPACE_BETWEEN_BRICKS;
        }
        return brickHeight;
    }

    /*
     * Sets the initial velocity of the main ball when the game starts.
     */
    private void setMainBallVelocity() {
        float ballVelDirection = BALL_SPEED;
        float ballVelX = setVelocityDirection(ballVelDirection);
        float ballVelY = setVelocityDirection(ballVelDirection);
        ball.setVelocity(new Vector2(ballVelX, ballVelY));
    }

    /*
     * Randomly determines the velocity direction (either positive or negative) for the ball.
     */
    private float setVelocityDirection(float ballVelDirection) {
        Random rand = new Random();
        if (rand.nextBoolean()) {
            ballVelDirection *= -1;
        }
        return ballVelDirection;
    }

    /*
     * Sets the initial center position of the paddle based on the screen size and ratio.
     */
    private Vector2 setPaddleInitialCenter() {
        return new Vector2(windowDimensions.x() * SCREEN_RATIO,
                windowDimensions.y() - PADDLE_INDENTATION);
    }

    /*
     * Creates the walls (left, right, and top) around the game area to contain the ball.
     */
    private void createWalls() {
        GameObject[] walls = new GameObject[NUMBER_OF_WALLS];
        walls[LEFT_WALL_INDEX] = createWall(Vector2.ZERO, new Vector2(WALL_THICKNESS, windowDimensions.y()));
        walls[RIGHT_WALL_INDEX] = createWall(new Vector2(windowDimensions.x() - WALL_THICKNESS, 0),
                new Vector2(WALL_THICKNESS, windowDimensions.y()));
        walls[TOP_WALL_INDEX] = createWall(Vector2.ZERO, new Vector2(windowDimensions.x(), WALL_THICKNESS));
        for (GameObject wall : walls) {
            gameObjects().addGameObject(wall, Layer.STATIC_OBJECTS);
        }
    }

    /*
     * Creates a wall object at the specified position and dimensions.
     */
    private GameObject createWall(Vector2 position, Vector2 dimensions) {
        return new GameObject(position, dimensions, null);
    }

    /*
     * Checks if the game has ended, either through a win or loss, and handles the end game logic.
     */
    private void checkForGameEnd() {
        float ballHeight = ball.getCenter().y();
        if (ballHeight > windowDimensions.y()) {
            if (numericLives.getLives() > 1) {
                numericLives.decreaseLives();
                gameObjects().removeGameObject(hearts[numericLives.getLives()], Layer.UI);
                hearts[numericLives.getLives()] = null;
                ball.setCenter(windowDimensions.mult(SCREEN_RATIO));
            }
            else {
                showGameOver(LOSS_ANNOUNCEMENT);
            }
        }
        else if (brickCounter.value() == 0 || inputListener.isKeyPressed(KeyEvent.VK_W)){
            showGameOver(VICTORY_ANNOUNCEMENT);
        }
    }

    /*
     * Displays the game over message and provides the option for the player to play again or quit.
     */
    private void showGameOver(String prompt) {
        boolean playAgain = windowController.openYesNoDialog(prompt);
        if (playAgain) {
            numericLives.resetLives();
            brickCounter.increaseBy(numRows * bricksPerRow);
            windowController.resetGame();
        } else {
            windowController.closeWindow();
        }
    }

    /**
     * The main entry point of the game. Initializes and runs the game.
     *
     * @param args Command-line arguments to configure the game (number of rows, number of bricks per row).
     */
    public static void main(String[] args) {
        BrickerGameManager brickerGameManager = new BrickerGameManager("bricker",
                new Vector2(DEFAULT_WINDOW_WIDTH, DEFAULT_WINDOW_HEIGHT));
        if (args.length == ARGUMENT_LENGTH) {
            brickerGameManager.numRows = Integer.parseInt(args[0]);
            brickerGameManager.bricksPerRow = Integer.parseInt(args[1]);
        }
        brickerGameManager.run();
    }
}
