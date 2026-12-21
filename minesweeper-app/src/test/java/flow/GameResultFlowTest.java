package flow;

import core.FixedLayoutGameFactory;
import io.qameta.allure.*;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import model.Coord;
import model.Difficulty;
import model.GameState;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import session.GameSession;
import session.Ticker;
import stats.DifficultyStats;
import stats.StatsRepository;
import ui.GameScreen;
import ui.UiIds;

import java.lang.reflect.Field;
import java.util.OptionalInt;

import static org.assertj.core.api.Assertions.assertThat;

/** Flow tests for game completion and result presentation.
 *
 * <p>Verifies victory, defeat, result overlay visibility,
 * result information, restarting and navigation to the menu.
 *
 * <p>Also checks that game statistics are recorded correctly
 * and that result-related delays are stopped when leaving the screen.
 */
@Epic("Game")
@Feature("UI Flows")
@Severity(SeverityLevel.CRITICAL)
@Tag("Integration")
class GameResultFlowTest extends ApplicationTest {

    /** Maximum time allowed for the test game, in seconds. */
    private static final int TIME_LIMIT = 100;

    /** Game session used by the tests. */
    private GameSession session;

    /** Game screen displayed during the tests. */
    private GameScreen screen;

    /** Statistics repository that records game results. */
    private RecordingStats stats;

    /** Indicates whether the callback for returning to the menu was invoked. */
    private boolean backCalled;

    /** Initializes the game session, test dependencies and JavaFX scene.
     *
     * <p>Creates a game with a predefined mine layout and displays
     * the game screen on the provided stage.
     *
     * @param stage JavaFX stage used to display the game screen
     */
    @Override
    public void start(Stage stage) {

        stats = new RecordingStats();

        session = new GameSession(
                Difficulty.EASY,
                new FixedLayoutGameFactory(
                        "*.",
                        ".."
                ),
                stats,
                new TestTicker(),
                TIME_LIMIT
        );

        screen = new GameScreen(
                Difficulty.EASY,
                session,
                () -> backCalled = true
        );

        stage.setScene(new Scene(screen));
        stage.show();
    }

    /** Disposes of the game session after each test.
     *
     * <p>Ensures that session resources and background tasks
     * are properly released.
     */
    @AfterEach
    void cleanup() {
        if (session != null) {
            interact(session::dispose);
        }
    }

    // Helpers

    /** Creates a coordinate for the specified cell.
     *
     * @param x horizontal coordinate
     * @param y vertical coordinate
     * @return coordinate representing the specified cell
     */
    private static Coord at(int x, int y) {
        return new Coord(x, y);
    }

    /** Finds a button by its JavaFX identifier.
     *
     * @param id identifier of the button
     * @return button matching the specified identifier
     */
    private Button findButton(String id) {
        return lookup("#" + id).queryButton();
    }

    /** Finds a label by its JavaFX identifier.
     *
     * @param id identifier of the label
     * @return label matching the specified identifier
     */
    private Label findLabel(String id) {
        return lookup("#" + id).queryAs(Label.class);
    }

    /** Reads the value of a private field from the game screen.
     *
     * <p>Uses reflection to access fields that are not publicly exposed.
     *
     * @param name name of the field to read
     * @return current value of the specified field
     * @throws Exception if the field cannot be found or accessed
     */
    private Object readField(String name) throws Exception {

        Field field = GameScreen.class.getDeclaredField(name);
        field.setAccessible(true);

        return field.get(screen);
    }

    /** Waits for the delayed result screen to become available.
     *
     * <p>Waits for the configured UI delay and then synchronizes
     * with the JavaFX application thread.
     *
     * @throws InterruptedException if the waiting thread is interrupted
     */
    private void waitForResult() throws InterruptedException {
        Thread.sleep(1200);
        interact(() -> { });
    }

    /** Performs moves that cause the player to lose the game.
     *
     * <p>The first move starts the game, and the second move
     * opens the cell containing a mine.
     */
    private void loseGame() {

        // First move starts the game.
        session.leftClick(at(1, 1));

        // The cell at (0, 0) contains a mine.
        session.leftClick(at(0, 0));
    }

    /** Performs moves that cause the player to win the game.
     *
     * <p>The first move starts the game, and the remaining safe cells
     * are opened to complete the game successfully.
     */
    private void winGame() {

        // First move starts the game.
        session.leftClick(at(1, 1));

        // Open both remaining safe cells.
        session.leftClick(at(1, 0));
        session.leftClick(at(0, 1));
    }

    // Victory

    /** Verifies that opening all safe cells completes the game successfully.
     *
     * <p>Checks that the game enters the {@link GameState#WON} state
     * and that exactly one victory is recorded in the statistics.
     */
    @TmsLink("REQ-030")
    @Test
    @Story("Game completion")
    @DisplayName("Should complete game successfully")
    void shouldCompleteGameSuccessfully() {

        interact(this::winGame);

        assertThat(session.getState())
                .isEqualTo(GameState.WON);

        assertThat(stats.wins)
                .isEqualTo(1);

        assertThat(stats.losses)
                .isZero();
    }

    /** Verifies that the victory result overlay appears after a delay.
     *
     * <p>Checks the visibility of the result overlay and the
     * victory title and subtitle.
     *
     * @throws InterruptedException if the waiting thread is interrupted
     */
    @TmsLink("REQ-030")
    @TmsLink("REQ-035")
    @Test
    @Story("Victory presentation")
    @DisplayName("Should display victory result after delay")
    void shouldDisplayVictoryResultAfterDelay()
            throws InterruptedException {

        interact(this::winGame);

        waitForResult();

        assertThat(lookup("#" + UiIds.RESULT_OVERLAY)
                .query().isVisible())
                .isTrue();

        assertThat(findLabel(UiIds.RESULT_TITLE).getText())
                .isEqualTo("YOU WON!");

        assertThat(findLabel(UiIds.RESULT_SUBTITLE).getText())
                .isEqualTo("Congratulations!");
    }

    /** Verifies that the victory result displays the elapsed game time.
     *
     * <p>Checks that the displayed time follows the MM:SS format.
     *
     * @throws InterruptedException if the waiting thread is interrupted
     */
    @TmsLink("REQ-036")
    @Test
    @Story("Victory presentation")
    @DisplayName("Should display victory result time")
    void shouldDisplayVictoryResultTime()
            throws InterruptedException {

        interact(this::winGame);

        waitForResult();

        assertThat(findLabel(UiIds.RESULT_TIME).getText())
                .matches("\\d{2}:\\d{2}");
    }

    // Defeat

    /** Verifies that opening a mine causes the player to lose the game.
     *
     * <p>Checks the resulting game state and ensures that only one loss
     * is recorded in the statistics.
     */
    @TmsLink("REQ-031")
    @Test
    @Story("Game completion")
    @DisplayName("Should complete game with defeat")
    void shouldCompleteGameWithDefeat() {

        interact(this::loseGame);

        assertThat(session.getState())
                .isEqualTo(GameState.LOST_BOMB);

        assertThat(stats.losses)
                .isEqualTo(1);

        assertThat(stats.wins)
                .isZero();
    }

    /** Verifies that the defeat result overlay appears after a delay.
     *
     * <p>Checks the visibility of the result overlay and the
     * defeat title and subtitle.
     *
     * @throws InterruptedException if the waiting thread is interrupted
     */
    @TmsLink("REQ-035")
    @Test
    @Story("Defeat presentation")
    @DisplayName("Should display defeat result after delay")
    void shouldDisplayDefeatResultAfterDelay()
            throws InterruptedException {

        interact(this::loseGame);

        waitForResult();

        assertThat(lookup("#" + UiIds.RESULT_OVERLAY)
                .query().isVisible())
                .isTrue();

        assertThat(findLabel(UiIds.RESULT_TITLE).getText())
                .isEqualTo("GAME OVER");

        assertThat(findLabel(UiIds.RESULT_SUBTITLE).getText())
                .isEqualTo("You hit a mine!");
    }

    /** Verifies that the defeat result displays the elapsed game time.
     *
     * <p>Checks that the displayed time follows the MM:SS format.
     *
     * @throws InterruptedException if the waiting thread is interrupted
     */
    @TmsLink("REQ-036")
    @Test
    @Story("Defeat presentation")
    @DisplayName("Should display defeat result time")
    void shouldDisplayDefeatResultTime()
            throws InterruptedException {

        interact(this::loseGame);

        waitForResult();

        assertThat(findLabel(UiIds.RESULT_TIME).getText())
                .matches("\\d{2}:\\d{2}");
    }

    // Restart

    /** Verifies that the game can be restarted after winning.
     *
     * <p>Checks that the session returns to the playing state,
     * the game is not paused, the result overlay is hidden
     * and the pause button is disabled.
     *
     * @throws InterruptedException if the waiting thread is interrupted
     */
    @TmsLink("REQ-005")
    @TmsLink("REQ-037")
    @Test
    @Story("Game restart")
    @DisplayName("Should restart game after victory")
    void shouldRestartGameAfterVictory()
            throws InterruptedException {

        interact(this::winGame);

        waitForResult();

        interact(() ->
                findButton(UiIds.RESULT_PRIMARY_BUTTON).fire()
        );

        assertThat(session.getState())
                .isEqualTo(GameState.PLAYING);

        assertThat(session.isPaused())
                .isFalse();

        assertThat(lookup("#" + UiIds.RESULT_OVERLAY)
                .query().isVisible())
                .isFalse();

        assertThat(findButton(UiIds.PAUSE_BUTTON).isDisabled())
                .isTrue();
    }

    /** Verifies that the game can be restarted after losing.
     *
     * <p>Checks that the session returns to the playing state,
     * the result overlay is hidden and the pause button is disabled.
     *
     * @throws InterruptedException if the waiting thread is interrupted
     */
    @TmsLink("REQ-005")
    @TmsLink("REQ-037")
    @Test
    @Story("Game restart")
    @DisplayName("Should restart game after defeat")
    void shouldRestartGameAfterDefeat()
            throws InterruptedException {

        interact(this::loseGame);

        waitForResult();

        interact(() ->
                findButton(UiIds.RESULT_PRIMARY_BUTTON).fire()
        );

        assertThat(session.getState())
                .isEqualTo(GameState.PLAYING);

        assertThat(lookup("#" + UiIds.RESULT_OVERLAY)
                .query().isVisible())
                .isFalse();

        assertThat(findButton(UiIds.PAUSE_BUTTON).isDisabled())
                .isTrue();
    }

    /** Verifies that a new game can be completed after restarting from defeat.
     *
     * <p>Checks that the second game can be won and that the statistics
     * correctly contain one loss and one victory.
     *
     * @throws InterruptedException if the waiting thread is interrupted
     */
    @TmsLink("REQ-005")
    @TmsLink("REQ-037")
    @Test
    @Story("Game restart")
    @DisplayName("Should allow playing again after defeat")
    void shouldAllowPlayingAgainAfterDefeat()
            throws InterruptedException {

        interact(this::loseGame);

        waitForResult();

        interact(() ->
                findButton(UiIds.RESULT_PRIMARY_BUTTON).fire()
        );

        interact(this::winGame);

        assertThat(session.getState())
                .isEqualTo(GameState.WON);

        assertThat(stats.losses)
                .isEqualTo(1);

        assertThat(stats.wins)
                .isEqualTo(1);
    }

    // Navigation

    /** Verifies that the player can return to the main menu
     * using the button on the result screen.
     *
     * <p>Checks that the navigation callback is invoked.
     *
     * @throws InterruptedException if the waiting thread is interrupted
     */
    @TmsLink("REQ-006")
    @TmsLink("REQ-037")
    @Test
    @Story("Navigation")
    @DisplayName("Should return to main menu from result screen")
    void shouldReturnToMainMenuFromResultScreen()
            throws InterruptedException {

        interact(this::loseGame);

        waitForResult();

        interact(() ->
                findButton(UiIds.RESULT_MENU_BUTTON).fire()
        );

        assertThat(backCalled)
                .isTrue();
    }

    /** Verifies that returning to the main menu stops the result delay.
     *
     * <p>Triggers a defeat and immediately navigates back to the menu.
     * Checks that the navigation callback is invoked and the result
     * delay reference is cleared.
     */
    @TmsLink("REQ-006")
    @Test
    @Story("Navigation")
    @DisplayName("Should stop result delay when returning to menu")
    void shouldStopResultDelayWhenReturningToMenu() {

        interact(this::loseGame);

        interact(() ->
                findButton(UiIds.BACK_BUTTON).fire()
        );

        assertThat(backCalled)
                .isTrue();

        assertThat(readResultDelay())
                .isNull();
    }

    /** Reads the result delay field from the game screen.
     *
     * <p>Wraps reflection-related exceptions into a runtime exception
     * to simplify its use in assertions.
     *
     * @return current value of the result delay field
     * @throws RuntimeException if the field cannot be accessed
     */
    private Object readResultDelay() {
        try {
            return readField("resultDelay");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // Statistics

    /** Verifies that a victory is recorded only once.
     *
     * <p>Attempts an additional move after completing the game
     * and checks that the victory counter is not incremented again.
     */
    @TmsLink("REQ-040")
    @TmsLink("REQ-042")
    @Test
    @Story("Statistics")
    @DisplayName("Should record victory only once")
    void shouldRecordVictoryOnlyOnce() {

        interact(() -> {
            winGame();

            session.leftClick(at(0, 0));
        });

        assertThat(stats.wins)
                .isEqualTo(1);

        assertThat(stats.losses)
                .isZero();
    }

    /** Verifies that a defeat is recorded only once.
     *
     * <p>Attempts an additional move after losing the game
     * and checks that the loss counter is not incremented again.
     */
    @TmsLink("REQ-041")
    @TmsLink("REQ-042")
    @Test
    @Story("Statistics")
    @DisplayName("Should record defeat only once")
    void shouldRecordDefeatOnlyOnce() {

        interact(() -> {
            loseGame();

            session.leftClick(at(1, 0));
        });

        assertThat(stats.losses)
                .isEqualTo(1);

        assertThat(stats.wins)
                .isZero();
    }

    // Test doubles

    /** Test implementation of {@link Ticker}.
     *
     * <p>Provides controllable timer state without starting
     * a real background timer.
     */
    private static final class TestTicker implements Ticker {

        /** Callback executed on timer ticks. */
        private Runnable onTick;

        /** Indicates whether the ticker is running. */
        private boolean running;

        /** Indicates whether the ticker is paused. */
        private boolean paused;

        /** Starts the ticker and stores the supplied tick callback.
         *
         * @param onTick callback to execute on timer ticks
         */
        @Override
        public void start(Runnable onTick) {
            this.onTick = onTick;
            running = true;
            paused = false;
        }

        /** Pauses the ticker if it is currently running.
         */
        @Override
        public void pause() {
            if (running) {
                paused = true;
            }
        }

        /** Resumes the ticker if it is currently running.
         */
        @Override
        public void resume() {
            if (running) {
                paused = false;
            }
        }

        /** Stops the ticker and resets its running and paused states.
         */
        @Override
        public void stop() {
            running = false;
            paused = false;
        }
    }

    /** Test implementation of {@link StatsRepository}.
     *
     * <p>Stores victory and defeat counters in memory and tracks
     * the best completion time for testing game statistics.
     */
    private static final class RecordingStats
            implements StatsRepository {

        /** Number of recorded victories. */
        private int wins;

        /** Number of recorded defeats. */
        private int losses;

        /** Best recorded completion time in seconds. */
        private int bestTime = Integer.MAX_VALUE;

        /** Records a victory and updates the best completion time.
         *
         * @param difficulty difficulty level of the completed game
         * @param seconds completion time in seconds
         */
        @Override
        public void recordWin(
                Difficulty difficulty,
                int seconds
        ) {
            wins++;
            bestTime = Math.min(bestTime, seconds);
        }

        /** Records a defeat.
         *
         * @param difficulty difficulty level of the lost game
         */
        @Override
        public void recordLoss(Difficulty difficulty) {
            losses++;
        }

        /** Returns the statistics for the specified difficulty.
         *
         * <p>If no victory has been recorded, the best time is
         * represented by an empty {@link OptionalInt}.
         *
         * @param difficulty difficulty level whose statistics are requested
         * @return statistics containing victory count, defeat count
         *         and optional best completion time
         */
        @Override
        public DifficultyStats get(Difficulty difficulty) {

            OptionalInt best = bestTime == Integer.MAX_VALUE
                    ? OptionalInt.empty()
                    : OptionalInt.of(bestTime);

            return new DifficultyStats(
                    wins,
                    losses,
                    best
            );
        }

        /** Resets all recorded statistics.
         *
         * <p>Clears victory and defeat counters and restores
         * the initial best-time value.
         */
        @Override
        public void reset() {
            wins = 0;
            losses = 0;
            bestTime = Integer.MAX_VALUE;
        }
    }
}
