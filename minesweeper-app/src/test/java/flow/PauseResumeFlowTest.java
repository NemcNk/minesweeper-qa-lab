package flow;

import core.FixedLayoutGameFactory;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import model.Coord;
import model.Difficulty;
import model.GameState;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;
import session.GameSession;
import session.Ticker;
import stats.DifficultyStats;
import stats.StatsRepository;
import ui.GameScreen;
import ui.UiIds;

import static org.assertj.core.api.Assertions.assertThat;

/** Flow tests for pause and resume functionality.
 *
 * <p>Verifies that the game can be paused and resumed,
 * the timer stops while paused, and the game board
 * becomes available again after resuming.
 */
@Epic("Game")
@Feature("UI Flows")
@Severity(SeverityLevel.CRITICAL)
@Tag("Integration")
class PauseResumeFlowTest extends ApplicationTest {

    /** Time limit used for the smoke tests. */
    private static final int TIME_LIMIT = 100;

    /** Application window. */
    private Stage stage;

    /** Current game session. */
    private GameSession session;

    /** Current game screen. */
    private GameScreen gameScreen;

    /** Manually controlled game timer. */
    private TestTicker ticker;

    /** Application root container. */
    private StackPane root;

    /** Initializes the game screen with an isolated
     * statistics repository and a manual ticker.
     *
     * @param primaryStage primary application stage
     */
    @Override
    public void start(Stage primaryStage) {

        stage = primaryStage;

        ticker = new TestTicker();

        StatsRepository stats = new RecordingStats();

        session = new GameSession(
                Difficulty.EASY,
                new FixedLayoutGameFactory("*.", ".."),
                stats,
                ticker,
                TIME_LIMIT
        );

        gameScreen = new GameScreen(
                Difficulty.EASY,
                session,
                () -> { }
        );

        root = new StackPane(gameScreen);

        stage.setScene(new javafx.scene.Scene(root));
        stage.show();
    }

    /** Returns the pause/resume button.
     *
     * @return pause button
     */
    private Button getPauseButton() {

        return lookup(
                "#" + UiIds.PAUSE_BUTTON
        ).queryButton();
    }

    /** Returns the game board.
     *
     * @return game board grid
     */
    private GridPane getGameBoard() {

        return lookup(
                "#" + UiIds.BOARD
        ).queryAs(GridPane.class);
    }

    /** Returns the game timer display.
     *
     * @return timer canvas
     */
    private Canvas getTimerDisplay() {

        return lookup(
                "#" + UiIds.TIME_DISPLAY
        ).queryAs(Canvas.class);
    }

    /** Makes the first move to enable pause functionality.
     */
    private void makeFirstMove() {

        interact(() ->
                session.leftClick(new Coord(1, 1))
        );

        WaitForAsyncUtils.waitForFxEvents();
    }

    /** Releases the game session after each test.
     */
    @AfterEach
    void cleanup() {

        if (session != null) {
            interact(session::dispose);
        }
    }

    // Pause functionality

    @TmsLink("REQ-027")
    @Test
    @DisplayName("AC-4: Should pause game successfully")
    @Story("Pause and resume")
    @Description(
            "Verifies that activating the pause button "
                    + "changes the game state to paused, "
                    + "displays the pause overlay and "
                    + "changes the button text to Resume."
    )
    void shouldPauseGameSuccessfully() {

        // Arrange
        makeFirstMove();

        Button pauseButton = getPauseButton();

        assertThat(pauseButton.isDisabled())
                .isFalse();

        // Act
        interact(pauseButton::fire);

        WaitForAsyncUtils.waitForFxEvents();

        // Assert
        assertThat(session.isPaused())
                .isTrue();

        assertThat(pauseButton.getText())
                .isEqualTo("▶   Resume");

        assertThat(lookup(
                "#" + UiIds.PAUSE_OVERLAY
        ).query().isVisible())
                .isTrue();
    }

    // Timer functionality

    @TmsLink("REQ-027")
    @Test
    @DisplayName("Should stop game timer while paused")
    @Story("Pause and resume")
    @Description(
            "Verifies that the game timer stops while "
                    + "the game is paused and does not "
                    + "advance until the game is resumed."
    )
    void shouldStopGameTimerWhilePaused() {

        // Arrange
        makeFirstMove();

        int initialTime = session.getRemainingSeconds();

        Button pauseButton = getPauseButton();

        Canvas timerDisplay = getTimerDisplay();

        assertThat(timerDisplay)
                .isNotNull();

        // Act
        interact(pauseButton::fire);

        WaitForAsyncUtils.waitForFxEvents();

        ticker.tick();

        // Assert
        assertThat(session.isPaused())
                .isTrue();

        assertThat(session.getRemainingSeconds())
                .isEqualTo(initialTime);

        assertThat(ticker.isPaused())
                .isTrue();
    }

    // Resume functionality

    @TmsLink("REQ-028")
    @Test
    @DisplayName("AC-1: Should resume game successfully")
    @Story("Pause and resume")
    @Description(
            "Verifies that activating the Resume button "
                    + "restores the playing state, hides "
                    + "the pause overlay and makes the "
                    + "game board available again."
    )
    void shouldResumeGameSuccessfully() {

        // Arrange
        makeFirstMove();

        Button pauseButton = getPauseButton();

        interact(pauseButton::fire);

        WaitForAsyncUtils.waitForFxEvents();

        assertThat(session.isPaused())
                .isTrue();

        // Act
        interact(pauseButton::fire);

        WaitForAsyncUtils.waitForFxEvents();

        // Assert
        assertThat(session.isPaused())
                .isFalse();

        assertThat(session.getState())
                .isEqualTo(GameState.PLAYING);

        assertThat(pauseButton.getText())
                .isEqualTo("⏸   Pause");

        assertThat(lookup(
                "#" + UiIds.PAUSE_OVERLAY
        ).query().isVisible())
                .isFalse();

        assertThat(getGameBoard())
                .isNotNull();

        assertThat(getGameBoard().isVisible())
                .isTrue();

        assertThat(pauseButton.isDisabled())
                .isFalse();

        assertThat(ticker.isPaused())
                .isFalse();
    }

    /** Test ticker allowing deterministic timer control.
     */
    private static final class TestTicker implements Ticker {

        /** Callback executed on each timer tick. */
        private Runnable onTick;

        /** Indicates whether the ticker is running. */
        private boolean running;

        /** Indicates whether the ticker is paused. */
        private boolean paused;

        /**
         * Starts the ticker and registers the callback to execute on each tick.
         *
         * @param onTick callback to execute when a tick occurs
         */
        @Override
        public void start(Runnable onTick) {

            this.onTick = onTick;

            running = true;
            paused = false;
        }

        /**
         * Pauses the ticker if it is currently running.
         */
        @Override
        public void pause() {

            if (running) {
                paused = true;
            }
        }

        /**
         * Resumes the ticker if it is currently running.
         */
        @Override
        public void resume() {

            if (running) {
                paused = false;
            }
        }

        /**
         * Stops the ticker and clears its running and paused states.
         */
        @Override
        public void stop() {

            running = false;
            paused = false;
        }

        /**
         * Simulates one timer tick by executing the registered callback
         * if the ticker is running and not paused.
         */
        void tick() {

            if (running && !paused && onTick != null) {
                onTick.run();
            }
        }

        boolean isPaused() {
            return paused;
        }
    }

    /** Isolated statistics repository for smoke tests.
     */
    private static final class RecordingStats
            implements StatsRepository {

        /**
         * Records a win without persisting statistics.
         *
         * @param difficulty difficulty level of the completed game
         * @param seconds time taken to complete the game, in seconds
         */
        @Override
        public void recordWin(
                Difficulty difficulty,
                int seconds
        ) {
            // No persistence required.
        }

        /**
         * Records a loss without persisting statistics.
         *
         * @param difficulty difficulty level of the lost game
         */
        @Override
        public void recordLoss(Difficulty difficulty) {
            // No persistence required.
        }

        /**
         * Returns empty statistics for the requested difficulty.
         *
         * @param difficulty difficulty level whose statistics are requested
         * @return empty difficulty statistics
         */
        @Override
        public DifficultyStats get(Difficulty difficulty) {
            return DifficultyStats.EMPTY;
        }

        /**
         * Resets statistics without performing any persistence operations.
         */
        @Override
        public void reset() {
            // No persistence required.
        }
    }
}

