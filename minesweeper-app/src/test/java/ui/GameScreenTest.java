package ui;

import io.qameta.allure.TmsLink;
import core.FixedLayoutGameFactory;
import io.qameta.allure.*;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.event.Event;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import model.CellState;
import model.Coord;
import model.Difficulty;
import model.GameState;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import session.GameSession;
import session.Ticker;
import stats.DifficultyStats;
import stats.StatsRepository;

import java.util.OptionalInt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** UI tests for the game screen.
 * <p>
 * Verifies screen initialization, layout, board interactions,
 * pause and resume functionality, navigation, session updates,
 * and game result overlays.
 * Uses TestFX to test JavaFX components and custom test doubles
 * to control timer and statistics behavior.
 */
@Epic("Game")
@Feature("Game Screen")
@Severity(SeverityLevel.CRITICAL)
@Tag("UI")
class GameScreenTest extends ApplicationTest {

    /** Maximum duration of a game session in seconds. */
    private static final int TIME_LIMIT = 100;

    private static final int TIMEOUT_SECONDS = 5;

    /** Longer than the 1 s delay before the result overlay appears. */
    private static final int OBSERVATION_MS = 1500;

    /** Game session used during UI tests. */
    private GameSession session;

    /** Game screen displayed during UI tests. */
    private GameScreen screen;

    /** Test ticker used to control timer behavior. */
    private TestTicker ticker;

    /** Test statistics repository that records game results. */
    private RecordingStats stats;

    /** Indicates whether the callback for returning to the menu was invoked. */
    private boolean backCalled;

    /**
     * Initializes test dependencies, creates a game session
     * and displays the game screen on the provided stage.
     *
     * @param stage JavaFX stage used to display the game screen
     */
    @Override
    public void start(Stage stage) {

        ticker = new TestTicker();
        stats = new RecordingStats();

        session = createSession();

        screen = new GameScreen(
                Difficulty.EASY,
                session,
                () -> backCalled = true
        );

        stage.setScene(new Scene(screen));
        stage.show();
    }

    /**
     * Disposes of the game session after each test
     * to release resources and stop background activities.
     */
    @AfterEach
    void cleanup() {
        if (session != null) {
            interact(session::dispose);
        }
    }

    /**
     * Creates a game session with a predefined bomb layout
     * and test dependencies.
     *
     * @return configured game session
     */
    private GameSession createSession() {

        return new GameSession(
                Difficulty.EASY,
                new FixedLayoutGameFactory("*.", ".."),
                stats,
                ticker,
                TIME_LIMIT
        );
    }

    /**
     * Creates a coordinate for the specified board position.
     *
     * @param x horizontal coordinate
     * @param y vertical coordinate
     * @return coordinate representing the specified position
     */
    private static Coord at(int x, int y) {
        return new Coord(x, y);
    }

    /**
     * Finds a button in the JavaFX scene by its identifier.
     *
     * @param id identifier of the button
     * @return button matching the specified identifier
     */
    private Button findButton(String id) {
        return lookup("#" + id).queryButton();
    }

    // Initialization

    /** Delivers a click with the given button to the rendered cell node,
     *  going through the real node and its real event handler. */
    private void clickCell(MouseButton button, int x, int y) {
        Node cell = lookup("#" + UiIds.cell(x, y)).query();
        MouseEvent click = new MouseEvent(
                MouseEvent.MOUSE_CLICKED, 0, 0, 0, 0, button, 1,
                false, false, false, false,
                button == MouseButton.PRIMARY,
                button == MouseButton.MIDDLE,
                button == MouseButton.SECONDARY,
                false, false, true, null
        );
        interact(() -> Event.fireEvent(cell, click));
    }

    /**
     * Finds the game result overlay in the JavaFX scene.
     *
     * @return result overlay node
     */
    private Node resultOverlay() {
        return lookup("#" + UiIds.RESULT_OVERLAY).query();
    }

    /**
     * Retrieves the text of a label identified by its UI identifier.
     *
     * @param id identifier of the label
     * @return current text displayed by the label
     */
    private String labelText(String id) {
        return lookup("#" + id).queryAs(Label.class).getText();
    }

    /**
     * Waits until the game result overlay becomes visible.
     *
     * @throws TimeoutException if the result overlay does not become visible
     *                          within the configured timeout
     */
    private void waitForResultOverlay() throws TimeoutException {
        WaitForAsyncUtils.waitFor(
                TIMEOUT_SECONDS, TimeUnit.SECONDS,
                () -> resultOverlay().isVisible()
        );
    }

    /** The overlay must stay hidden for longer than the result delay. */
    private void assertResultOverlayStaysHidden() {
        assertThatThrownBy(() -> WaitForAsyncUtils.waitFor(
                OBSERVATION_MS, TimeUnit.MILLISECONDS,
                () -> resultOverlay().isVisible()
        )).isInstanceOf(TimeoutException.class);
    }

    /**
     * Simulates a player losing the game by clicking
     * a safe cell followed by a cell containing a mine.
     */
    private void loseByHittingMine() {
        interact(() -> {
            session.leftClick(at(1, 1));
            session.leftClick(at(0, 0));
        });
    }

    @Test
    @DisplayName("Should reject null difficulty")
    @Story("Screen initialization")
    @Description(
            "Verifies that creating a game screen with "
                    + "a null difficulty throws NullPointerException."
    )
    void rejectsNullDifficulty() {

        assertThatThrownBy(() ->
                new GameScreen(null, session, () -> { })
        ).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("Should reject null session")
    @Story("Screen initialization")
    @Description(
            "Verifies that creating a game screen with "
                    + "a null game session throws NullPointerException."
    )
    void rejectsNullSession() {

        assertThatThrownBy(() ->
                new GameScreen(Difficulty.EASY, null, () -> { })
        ).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("Should reject null back action")
    @Story("Screen initialization")
    @Description(
            "Verifies that creating a game screen with "
                    + "a null navigation callback throws "
                    + "NullPointerException."
    )
    void rejectsNullBackAction() {

        assertThatThrownBy(() ->
                new GameScreen(Difficulty.EASY, session, null)
        ).isInstanceOf(NullPointerException.class);
    }

    // Layout

    // Pause and resume

    @TmsLink("REQ-026")
    @Test
    @DisplayName("AC-1, AC-2: Should update pause availability")
    @Story("Listener notifications")
    @Description(
            "Verifies that the pause button becomes enabled "
                    + "after the player makes the first move."
    )
    void updatesPauseAvailability() {

        assertThat(findButton(UiIds.PAUSE_BUTTON).isDisabled())
                .isTrue();

        interact(() -> session.leftClick(at(1, 1)));

        assertThat(findButton(UiIds.PAUSE_BUTTON).isDisabled())
                .isFalse();
    }

    @TmsLink("REQ-027")
    @TmsLink("REQ-028")
    @Test
    @DisplayName("Should pause and resume game using pause button")
    @Story("Pause and resume")
    @Description(
            "Verifies that activating the pause button pauses "
                    + "the game and changes its text to Resume, "
                    + "and activating it again resumes the game."
    )
    void togglesPauseUsingButton() {

        interact(() -> session.leftClick(at(1, 1)));

        Button pauseButton = findButton(UiIds.PAUSE_BUTTON);

        assertThat(pauseButton.isDisabled())
                .isFalse();

        interact(pauseButton::fire);

        assertThat(pauseButton.getText())
                .isEqualTo("▶   Resume");

        interact(pauseButton::fire);

        assertThat(pauseButton.getText())
                .isEqualTo("⏸   Pause");
    }

    @TmsLink("REQ-005")
    @TmsLink("REQ-038")
    @Test
    @DisplayName("Should show playing face after restart")
    @Story("Session restart")
    @Description(
            "Verifies that restarting the game after a loss "
                    + "restores the playing state."
    )
    void restoresPlayingFaceAfterRestart() {

        interact(() -> {
            session.leftClick(at(1, 1));
            session.leftClick(at(0, 0));
            session.restart();
        });

        assertThat(session.getState())
                .isEqualTo(GameState.PLAYING);
    }


    // Game results

    @TmsLink("REQ-031")
    @TmsLink("REQ-035")
    @Test
    @DisplayName("REQ-035 AC-2: Should show lost result after delay")
    @Story("Result overlay")
    @Description(
            "Verifies that hitting a mine shows the GAME OVER overlay "
                    + "with the mine hit message."
    )
    void showsLostResultAfterDelay() throws Exception {
        loseByHittingMine();

        waitForResultOverlay();

        assertThat(session.getState()).isEqualTo(GameState.LOST_BOMB);
        assertThat(labelText(UiIds.RESULT_TITLE)).isEqualTo("GAME OVER");
        assertThat(labelText(UiIds.RESULT_SUBTITLE))
                .isEqualTo("You hit a mine!");
    }

    @TmsLink("REQ-030")
    @TmsLink("REQ-035")
    @Test
    @DisplayName("REQ-035 AC-1: Should show won result after delay")
    @Story("Result overlay")
    @Description(
            "Verifies that opening all safe cells shows the YOU WON! "
                    + "overlay with the congratulations message."
    )
    void showsWonResultAfterDelay() throws Exception {
        interact(() -> {
            session.leftClick(at(1, 1));
            session.leftClick(at(1, 0));
            session.leftClick(at(0, 1));
        });

        waitForResultOverlay();

        assertThat(session.getState()).isEqualTo(GameState.WON);
        assertThat(labelText(UiIds.RESULT_TITLE)).isEqualTo("YOU WON!");
        assertThat(labelText(UiIds.RESULT_SUBTITLE))
                .isEqualTo("Congratulations!");
    }

    @TmsLink("REQ-032")
    @TmsLink("REQ-035")
    @Test
    @DisplayName("REQ-032 AC-3, REQ-035 AC-2: Should show timeout result when time runs out")
    @Story("Result overlay")
    @Description(
            "Verifies that running out of time shows the GAME OVER "
                    + "overlay with the time is up message."
    )
    void showsTimeoutResultWhenTimeRunsOut() throws Exception {
        interact(() -> {
            session.leftClick(at(1, 1));
            for (int i = 0; i < TIME_LIMIT * 2
                    && session.getState() == GameState.PLAYING; i++) {
                ticker.onTick.run();
            }
        });

        waitForResultOverlay();

        assertThat(session.getState()).isEqualTo(GameState.TIMEOUT);
        assertThat(labelText(UiIds.RESULT_TITLE)).isEqualTo("GAME OVER");
        assertThat(labelText(UiIds.RESULT_SUBTITLE))
                .isEqualTo("Time's up!");
    }

    @TmsLink("REQ-005")
    @Test
    @DisplayName("Should not show result after restart")
    @Story("Result overlay")
    @Description(
            "Verifies that restarting right after a loss cancels "
                    + "the pending result overlay."
    )
    void doesNotShowResultAfterRestart() {
        loseByHittingMine();
        interact(session::restart);

        assertThat(session.getState()).isEqualTo(GameState.PLAYING);
        assertResultOverlayStaysHidden();
    }

    @TmsLink("REQ-005")
    @Test
    @DisplayName("Should hide result overlay after restart")
    @Story("Result overlay")
    @Description(
            "Verifies that restarting the game hides "
                    + "the previously displayed result overlay."
    )
    void hidesResultOverlayAfterRestart() throws Exception {
        loseByHittingMine();
        waitForResultOverlay();

        interact(session::restart);

        assertThat(session.getState()).isEqualTo(GameState.PLAYING);
        assertThat(resultOverlay().isVisible()).isFalse();
    }

    @TmsLink("REQ-006")
    @Test
    @DisplayName("Should not show result after returning to menu")
    @Story("Navigation")
    @Description(
            "Verifies that returning to the main menu executes the "
                    + "navigation callback and cancels the pending result."
    )
    void doesNotShowResultAfterReturningToMenu() {
        loseByHittingMine();

        interact(() -> findButton(UiIds.BACK_BUTTON).fire());

        assertThat(backCalled).isTrue();
        assertResultOverlayStaysHidden();
    }

    // Board interaction

    @TmsLink("REQ-011")
    @TmsLink("REQ-017")
    @Test
    @DisplayName("Should handle primary and secondary mouse buttons")
    @Story("Board interaction")
    @Description(
            "Verifies that primary clicks open cells and "
                    + "secondary clicks place flags without "
                    + "finishing the game."
    )
    void handlesSupportedMouseButtons() {
        clickCell(MouseButton.PRIMARY, 1, 1);

        assertThat(session.getBoard().getCell(at(1, 1)).getState())
                .isEqualTo(CellState.OPENED);

        clickCell(MouseButton.SECONDARY, 1, 0);

        assertThat(session.getBoard().getCell(at(1, 0)).getState())
                .isEqualTo(CellState.FLAGGED);
        assertThat(session.getState()).isEqualTo(GameState.PLAYING);
    }

    @Test
    @DisplayName("Should ignore middle mouse button clicks")
    @Story("Board interaction")
    @Description(
            "Verifies that clicking the board with the middle "
                    + "mouse button does not change the cell state."
    )
    void ignoresMiddleMouseButton() {
        clickCell(MouseButton.MIDDLE, 1, 1);

        assertThat(session.getBoard().getCell(at(1, 1)).getState())
                .isEqualTo(CellState.CLOSED);
        assertThat(session.getState()).isEqualTo(GameState.PLAYING);
    }

    // Test doubles

    /**
     * Test implementation of {@link Ticker} that provides manual
     * control over timer state without using real time delays.
     *
     * <p>Tracks running and paused states and stores the callback
     * registered when the ticker is started.
     */
    private static final class TestTicker implements Ticker {

        /** Callback invoked when the ticker advances. */
        private Runnable onTick;

        /** Indicates whether the ticker is currently running. */
        private boolean running;

        /** Indicates whether the running ticker is paused. */
        private boolean paused;

        /**
         * Starts the ticker and registers the callback.
         *
         * @param onTick callback executed when the ticker advances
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
         * Stops the ticker and resets its running and paused states.
         */
        @Override
        public void stop() {
            running = false;
            paused = false;
        }
    }

    /**
     * Test implementation of {@link StatsRepository} that records
     * game results in memory.
     *
     * <p>Tracks wins, losses and the best completion time
     * to verify statistics recording and retrieval.
     */
    private static final class RecordingStats
            implements StatsRepository {

        /** Number of recorded victories. */
        private int wins;

        /** Number of recorded defeats. */
        private int losses;

        /** Best recorded completion time in seconds. */
        private int bestTime = Integer.MAX_VALUE;

        /**
         * Records a victory and updates the best completion time.
         *
         * @param difficulty difficulty level of the completed game
         * @param seconds time taken to complete the game in seconds
         */
        @Override
        public void recordWin(
                Difficulty difficulty,
                int seconds
        ) {
            wins++;
            bestTime = Math.min(bestTime, seconds);
        }

        /**
         * Records a game defeat.
         *
         * @param difficulty difficulty level of the completed game
         */
        @Override
        public void recordLoss(Difficulty difficulty) {
            losses++;
        }

        /**
         * Returns the recorded statistics for the specified difficulty.
         *
         * @param difficulty difficulty level whose statistics are requested
         * @return statistics containing wins, losses and the best completion time
         */
        @Override
        public DifficultyStats get(Difficulty difficulty) {

            OptionalInt best = bestTime == Integer.MAX_VALUE
                    ? OptionalInt.empty()
                    : OptionalInt.of(bestTime);

            return new DifficultyStats(wins, losses, best);
        }

        /**
         * Resets all recorded statistics to their initial values.
         */
        @Override
        public void reset() {
            wins = 0;
            losses = 0;
            bestTime = Integer.MAX_VALUE;
        }
    }

    // Ctrl-click (BUG-002)

    /**
     * Delivers a primary click with the Control key held, as if the
     * application ran on the given operating system.
     *
     * @param osName value of the {@code os.name} system property
     * @param x horizontal coordinate of the cell
     * @param y vertical coordinate of the cell
     */
    private void ctrlClickCell(String osName, int x, int y) {
        Node cell = lookup("#" + UiIds.cell(x, y)).query();
        MouseEvent click = new MouseEvent(
                MouseEvent.MOUSE_CLICKED, 0, 0, 0, 0, MouseButton.PRIMARY, 1,
                false, true, false, false,
                true, false, false,
                false, false, true, null
        );
        String previous = System.getProperty("os.name");
        System.setProperty("os.name", osName);
        try {
            interact(() -> Event.fireEvent(cell, click));
        } finally {
            System.setProperty("os.name", previous);
        }
    }

    /**
     * Returns the state of a cell of the board.
     *
     * @param x horizontal coordinate
     * @param y vertical coordinate
     * @return current state of the cell
     */
    private CellState cellState(int x, int y) {
        return session.getBoard().getCell(at(x, y)).getState();
    }

    /** Regression test for BUG-002: before the first move. */
    @TmsLink("REQ-017")
    @Test
    @Tag("Regression")
    @Issue("BUG-002")
    @DisplayName("AC-1, AC-2: Ctrl-click on macOS flags a cell without starting the game")
    void ctrlClickOnMacPlacesFlag() {
        GameState before = session.getState();
        int mines = session.getRemainingBombs();

        ctrlClickCell("Mac OS X", 0, 0);

        assertThat(cellState(0, 0)).isEqualTo(CellState.FLAGGED);
        assertThat(session.getState()).isEqualTo(before);
        assertThat(session.getRemainingBombs())
                .isEqualTo(mines - 1);
    }

    /** Regression test for BUG-002: removing the flag. */
    @TmsLink("REQ-018")
    @Test
    @Tag("Regression")
    @Issue("BUG-002")
    @DisplayName("AC-1: Ctrl-click on macOS removes a flag")
    void ctrlClickOnMacRemovesFlag() {
        ctrlClickCell("Mac OS X", 0, 0);

        ctrlClickCell("Mac OS X", 0, 0);

        assertThat(cellState(0, 0)).isEqualTo(CellState.CLOSED);
    }

    /** On other systems Ctrl-click stays an ordinary primary click. */
    @Test
    @DisplayName("Ctrl-click on Windows opens the cell as before")
    void ctrlClickOnWindowsOpensCell() {
        ctrlClickCell("Windows 11", 1, 1);

        assertThat(cellState(1, 1)).isEqualTo(CellState.OPENED);
    }
}
