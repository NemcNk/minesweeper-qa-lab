package session;

import core.FixedLayoutGameFactory;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import model.CellContent;
import model.CellState;
import model.Coord;
import model.Difficulty;
import model.GameState;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import stats.DifficultyStats;
import stats.StatsRepository;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit tests for {@link GameSession}.
 *
 * <p>Tests session rules without JavaFX:
 * time is controlled by a {@link ManualTicker},
 * the bomb layout is fixed and statistics are recorded
 * by a test repository.
 *
 * <p>The 2x2 board contains one bomb at (0,0).
 * The 3x3 board contains one bomb at (0,0),
 * and clicking (2,2) opens all safe cells.
 */
@Epic("Game")
@Feature("Session Management")
@Severity(SeverityLevel.CRITICAL)
@Tag("Unit")
class GameSessionTest {

    /** Maximum duration of a game session in seconds. */
    private static final int LIMIT = 100;

    /** Manual ticker used to control the passage of time during tests. */
    private final ManualTicker ticker = new ManualTicker();

    /** Test statistics repository that records game results. */
    private final RecordingStats stats = new RecordingStats();

    /** Test event listener that records game session notifications. */
    private final RecordingListener listener = new RecordingListener();

    /** Creates a coordinate for the specified cell.
     *
     * @param x column index
     * @param y row index
     * @return cell coordinate
     */
    private static Coord at(int x, int y) {
        return new Coord(x, y);
    }

    /** Creates a session with a fixed 2x2 board.
     *
     * @return configured game session
     */
    private GameSession session2x2() {
        return session(LIMIT, "*.", "..");
    }

    /** Creates a session with a fixed 3x3 board.
     *
     * @return configured game session
     */
    private GameSession session3x3() {
        return session(LIMIT, "*..", "...", "...");
    }

    /** Creates a game session with a custom time limit and board layout.
     *
     * @param limitSeconds session time limit in seconds
     * @param rows fixed board layout
     * @return configured game session
     */
    private GameSession session(int limitSeconds, String... rows) {
        GameSession session = new GameSession(
                Difficulty.EASY,
                new FixedLayoutGameFactory(rows),
                stats,
                ticker,
                limitSeconds
        );

        session.setListener(listener);

        return session;
    }

    /** Returns the state of a cell at the specified coordinates.
     *
     * @param session game session
     * @param x column index
     * @param y row index
     * @return current cell state
     */
    private static CellState stateOf(
            GameSession session,
            int x,
            int y
    ) {
        return session.getBoard().getCell(at(x, y)).getState();
    }

    // Construction

    @TmsLink("REQ-001")
    @TmsLink("REQ-022")
    @Test
    @DisplayName("Should use difficulty time limit by default")
    @Story("Session initialization")
    @Description(
            "Verifies that a newly created session uses the time limit "
                    + "defined by the selected difficulty when no custom "
                    + "time limit is provided."
    )
    void usesDifficultyTimeLimitByDefault() {

        GameSession session = new GameSession(
                Difficulty.EASY,
                new FixedLayoutGameFactory("*.", ".."),
                stats,
                ticker
        );

        assertThat(session.getRemainingSeconds())
                .isEqualTo(Difficulty.EASY.getTimeMinutes() * 60);
    }

    @Test
    @DisplayName("Should reject non-positive time limit")
    @Story("Session initialization")
    @Description(
            "Verifies that creating a session with a zero or negative "
                    + "time limit results in an IllegalArgumentException."
    )
    void rejectsNonPositiveTimeLimit() {

        assertThatThrownBy(() -> session(0, "*.", ".."))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Should reject factory that returns null")
    @Story("Session initialization")
    @Description(
            "Verifies that the session rejects a game factory "
                    + "that returns a null game instance."
    )
    void rejectsFactoryThatReturnsNull() {

        assertThatThrownBy(() -> new GameSession(
                Difficulty.EASY,
                difficulty -> null,
                stats,
                ticker
        )).isInstanceOf(NullPointerException.class);
    }

    // Timer

    @TmsLink("REQ-023")
    @Test
    @DisplayName("AC-1: Should not start timer before first left click")
    @Story("Timer management")
    @Description(
            "Verifies that right-clicking and attempting to pause "
                    + "before the first left click do not start the timer "
                    + "or change the remaining time."
    )
    void timerDoesNotRunBeforeFirstLeftClick() {

        GameSession session = session2x2();

        session.rightClick(at(1, 0));
        session.togglePause();
        ticker.tick(10);

        assertThat(ticker.isRunning()).isFalse();
        assertThat(session.isPaused()).isFalse();
        assertThat(session.isPauseAvailable()).isFalse();
        assertThat(session.getRemainingSeconds()).isEqualTo(LIMIT);
    }

    @TmsLink("REQ-023")
    @TmsLink("REQ-026")
    @Test
    @DisplayName("Should start timer and enable pause on first left click")
    @Story("Timer management")
    @Description(
            "Verifies that the first left click starts the timer "
                    + "and makes the pause functionality available."
    )
    void firstLeftClickStartsTimerAndEnablesPause() {

        GameSession session = session2x2();

        session.leftClick(at(1, 1));

        assertThat(ticker.isRunning()).isTrue();
        assertThat(session.isPauseAvailable()).isTrue();
        assertThat(listener.events).contains("pauseAvailable:true");
    }

    @TmsLink("REQ-024")
    @Test
    @DisplayName("AC-2: Should count down and report every second")
    @Story("Timer management")
    @Description(
            "Verifies that the remaining time decreases with each timer "
                    + "tick, elapsed time is updated and time changes "
                    + "are reported to the session listener."
    )
    void timerCountsDownAndReportsEverySecond() {

        GameSession session = session2x2();

        session.leftClick(at(1, 1));
        ticker.tick(5);

        assertThat(session.getRemainingSeconds()).isEqualTo(LIMIT - 5);
        assertThat(session.getElapsedSeconds()).isEqualTo(5);
        assertThat(listener.events).contains("time:99", "time:95");
    }

    @TmsLink("REQ-016")
    @TmsLink("REQ-023")
    @Test
    @DisplayName("REQ-016 AC-2, REQ-023 AC-3: Should not start timer when clicking flagged cell")
    @Story("Timer management")
    @Description(
            "Verifies that clicking a flagged cell does not open it, "
                    + "start the timer or enable the pause functionality."
    )
    void clickingFlaggedCellDoesNotStartTimer() {

        GameSession session = session2x2();

        session.rightClick(at(1, 0));
        session.leftClick(at(1, 0));

        assertThat(stateOf(session, 1, 0))
                .isEqualTo(CellState.FLAGGED);
        assertThat(ticker.isRunning()).isFalse();
        assertThat(session.isPauseAvailable()).isFalse();
        assertThat(session.getRemainingSeconds()).isEqualTo(LIMIT);
    }

    @TmsLink("REQ-016")
    @TmsLink("REQ-023")
    @Test
    @DisplayName("REQ-016 AC-3: Should start timer after removing flag and clicking cell")
    @Story("Timer management")
    @Description(
            "Verifies that removing a flag allows the first left click "
                    + "to open the cell, start the timer and enable pause."
    )
    void removingFlagAllowsFirstLeftClickToStartTimer() {

        GameSession session = session2x2();

        session.rightClick(at(1, 0));
        session.rightClick(at(1, 0));
        session.leftClick(at(1, 0));

        assertThat(stateOf(session, 1, 0))
                .isEqualTo(CellState.OPENED);
        assertThat(ticker.isRunning()).isTrue();
        assertThat(session.isPauseAvailable()).isTrue();
        assertThat(listener.events)
                .containsOnlyOnce("pauseAvailable:true");
    }

    @TmsLink("REQ-028")
    // Pause

    @TmsLink("REQ-027")
    @Test
    @DisplayName("REQ-027 AC-1, AC-3, REQ-028 AC-2, AC-3: Should stop timer and block clicks while paused")
    @Story("Pause management")
    @Description(
            "Verifies that pausing stops the timer and blocks board "
                    + "interactions until the session is resumed. "
                    + "Also verifies that the timer continues correctly "
                    + "after resuming."
    )
    void pauseStopsTimerAndBlocksClicksUntilResume() {

        GameSession session = session2x2();

        session.leftClick(at(1, 1));
        ticker.tick(3);

        session.togglePause();
        ticker.tick(10);
        session.leftClick(at(1, 0));
        session.rightClick(at(0, 1));

        assertThat(session.isPaused()).isTrue();
        assertThat(session.getRemainingSeconds()).isEqualTo(LIMIT - 3);
        assertThat(stateOf(session, 1, 0)).isEqualTo(CellState.CLOSED);
        assertThat(stateOf(session, 0, 1)).isEqualTo(CellState.CLOSED);
        assertThat(listener.events).contains("pause:true");

        session.togglePause();
        ticker.tick(2);

        assertThat(session.isPaused()).isFalse();
        assertThat(session.getRemainingSeconds()).isEqualTo(LIMIT - 5);
        assertThat(listener.events).contains("pause:false");

        session.leftClick(at(1, 0));

        assertThat(stateOf(session, 1, 0)).isEqualTo(CellState.OPENED);
    }

    @TmsLink("REQ-033")
    @TmsLink("REQ-026")
    @Test
    @DisplayName("REQ-026 AC-3, REQ-033 AC-2: Should make pause unavailable after game ends")
    @Story("Pause management")
    @Description(
            "Verifies that the pause functionality is unavailable "
                    + "and the session is not paused after the game ends."
    )
    void pauseIsUnavailableAfterGameEnds() {

        GameSession session = session2x2();

        session.leftClick(at(1, 1));
        session.leftClick(at(0, 0));
        session.togglePause();

        assertThat(session.getState()).isEqualTo(GameState.LOST_BOMB);
        assertThat(session.isPauseAvailable()).isFalse();
        assertThat(session.isPaused()).isFalse();
    }

    // Flags

    @TmsLink("REQ-017")
    @TmsLink("REQ-023")
    @Test
    @DisplayName("REQ-017 AC-1, AC-2: Should place flag without starting timer")
    @Story("Flag management")
    @Description(
            "Verifies that right-clicking a closed cell places a flag, "
                    + "updates the remaining bomb count and does not "
                    + "start the timer."
    )
    void rightClickPlacesFlagWithoutStartingTimer() {

        GameSession session = session2x2();

        session.rightClick(at(1, 0));

        assertThat(stateOf(session, 1, 0)).isEqualTo(CellState.FLAGGED);
        assertThat(session.getRemainingBombs()).isZero();
        assertThat(listener.events).contains("mines:0");
        assertThat(ticker.isRunning()).isFalse();
    }

    @TmsLink("REQ-031")
    @TmsLink("REQ-025")
    @TmsLink("REQ-041")
    @TmsLink("REQ-042")
    @Test
    @DisplayName("REQ-031 AC-4: Should record loss once and stop timer")
    @Story("Game result handling")
    @Description(
            "Verifies that losing by opening a bomb records exactly "
                    + "one loss, stops the timer, notifies the listener "
                    + "and ignores further input."
    )
    void lossIsRecordedOnceAndStopsTimer() {

        GameSession session = session2x2();

        session.leftClick(at(1, 1));
        ticker.tick(4);
        session.leftClick(at(0, 0));

        // Input received after the game ends must be ignored.
        session.leftClick(at(1, 0));
        session.rightClick(at(0, 1));
        ticker.tick(5);

        assertThat(session.getState()).isEqualTo(GameState.LOST_BOMB);
        assertThat(stats.losses).isEqualTo(1);
        assertThat(stats.wins).isEmpty();
        assertThat(ticker.isRunning()).isFalse();
        assertThat(stateOf(session, 1, 0)).isEqualTo(CellState.CLOSED);
        assertThat(listener.results)
                .containsExactly(new GameResult(GameState.LOST_BOMB, 4));
    }

    @TmsLink("REQ-029")
    @TmsLink("REQ-040")
    @Test
    @DisplayName("Should record win with elapsed time")
    @Story("Game result handling")
    @Description(
            "Verifies that winning records the difficulty and elapsed time, "
                    + "stops the timer, disables pause and notifies "
                    + "the session listener."
    )
    void winIsRecordedWithElapsedTime() {

        GameSession session = session2x2();

        session.leftClick(at(1, 1));
        ticker.tick(7);
        session.leftClick(at(1, 0));
        session.leftClick(at(0, 1));

        assertThat(session.getState()).isEqualTo(GameState.WON);
        assertThat(stats.wins).containsExactly("EASY:7");
        assertThat(stats.losses).isZero();
        assertThat(ticker.isRunning()).isFalse();
        assertThat(session.isPauseAvailable()).isFalse();
        assertThat(listener.results)
                .containsExactly(new GameResult(GameState.WON, 7));
    }

    @TmsLink("REQ-029")
    @TmsLink("REQ-040")
    @Test
    @DisplayName("Should record win with zero seconds on first click")
    @Story("Game result handling")
    @Description(
            "Verifies that a game won by opening all safe cells "
                    + "on the first click is recorded with zero elapsed "
                    + "seconds and the timer remains stopped."
    )
    void winningOnFirstClickIsRecordedWithZeroSeconds() {

        GameSession session = session3x3();

        session.leftClick(at(2, 2));

        assertThat(session.getState()).isEqualTo(GameState.WON);
        assertThat(stats.wins).containsExactly("EASY:0");
        assertThat(ticker.isRunning()).isFalse();
    }

    @TmsLink("REQ-029")
    @TmsLink("REQ-032")
    @TmsLink("REQ-041")
    @Test
    @DisplayName("REQ-029 AC-3, REQ-032 AC-1: Should record timeout as loss")
    @Story("Game result handling")
    @Description(
            "Verifies that reaching the time limit changes the session "
                    + "state to TIMEOUT, records a loss, stops the timer "
                    + "and notifies the listener with the elapsed time."
    )
    void timeoutIsRecordedAsLoss() {

        GameSession session = session(3, "*.", "..");

        session.leftClick(at(1, 1));
        ticker.tick(3);
        ticker.tick(3);

        assertThat(session.getState()).isEqualTo(GameState.TIMEOUT);
        assertThat(session.getRemainingSeconds()).isZero();
        assertThat(stats.losses).isEqualTo(1);
        assertThat(stats.wins).isEmpty();
        assertThat(ticker.isRunning()).isFalse();
        assertThat(stateOf(session, 0, 0)).isEqualTo(CellState.OPENED);
        assertThat(listener.results)
                .containsExactly(new GameResult(GameState.TIMEOUT, 3));
    }

    @TmsLink("REQ-042")
    @Test
    @DisplayName("Should record result only once when ticker continues ticking")
    @Story("Game result handling")
    @Description(
            "Verifies that an already queued timer callback cannot "
                    + "record the same game result multiple times "
                    + "after the session has ended."
    )
    void resultIsRecordedOnlyOnceWhenTickerContinuesTicking() {

        // Simulates a tick that was already queued before stop().
        LeakyTicker leaky = new LeakyTicker();

        GameSession session = new GameSession(
                Difficulty.EASY,
                new FixedLayoutGameFactory("*.", ".."),
                stats,
                leaky,
                2
        );

        session.setListener(listener);

        session.leftClick(at(1, 1));
        session.leftClick(at(0, 0));
        leaky.tick();
        leaky.tick();

        assertThat(session.getState()).isEqualTo(GameState.LOST_BOMB);
        assertThat(stats.losses).isEqualTo(1);
        assertThat(listener.results).hasSize(1);
    }

    // Restart

    @TmsLink("REQ-005")
    @Test
    @DisplayName("AC-2: Should reset timer, board and pause on restart")
    @Story("Session restart")
    @Description(
            "Verifies that restarting a finished game restores the initial "
                    + "board, time limit, bomb count and pause availability, "
                    + "and stops the timer."
    )
    void restartResetsTimerBoardAndPause() {

        GameSession session = session2x2();

        session.leftClick(at(1, 1));
        ticker.tick(4);
        session.leftClick(at(0, 0));
        session.restart();

        assertThat(session.getState()).isEqualTo(GameState.PLAYING);
        assertThat(session.getRemainingSeconds()).isEqualTo(LIMIT);
        assertThat(session.getRemainingBombs()).isEqualTo(1);
        assertThat(session.isPauseAvailable()).isFalse();
        assertThat(ticker.isRunning()).isFalse();
        assertThat(stateOf(session, 0, 0)).isEqualTo(CellState.CLOSED);
        assertThat(session.getBoard().getCell(at(0, 0)).getContent())
                .isEqualTo(CellContent.ZERO);
        assertThat(listener.events).contains("restarted", "time:100");
    }

    @TmsLink("REQ-005")
    @TmsLink("REQ-042")
    @Test
    @DisplayName("Should allow recording the next result after restart")
    @Story("Session restart")
    @Description(
            "Verifies that restarting a completed session allows "
                    + "the next game result to be recorded independently."
    )
    void restartAllowsRecordingNextResult() {

        GameSession session = session2x2();

        session.leftClick(at(1, 1));
        session.leftClick(at(0, 0));
        session.restart();
        session.leftClick(at(1, 1));
        session.leftClick(at(0, 0));

        assertThat(stats.losses).isEqualTo(2);
    }

    @TmsLink("REQ-026")
    @Test
    @DisplayName("Should notify pause unavailable after finishing")
    @Story("Game result handling")
    @Description(
            "Verifies that finishing a game notifies the listener "
                    + "that the pause functionality is no longer available."
    )
    void finishingNotifiesPauseUnavailable() {

        GameSession session = session2x2();

        session.leftClick(at(1, 1));

        listener.events.clear();

        session.leftClick(at(0, 0));

        assertThat(listener.events)
                .contains("pauseAvailable:false");
    }

    @TmsLink("REQ-005")
    @TmsLink("REQ-027")
    @Test
    @DisplayName("Should clear pause state when restarting during pause")
    @Story("Session restart")
    @Description(
            "Verifies that restarting a paused session clears "
                    + "the pause state and restores the initial time."
    )
    void restartDuringPauseClearsPause() {

        GameSession session = session2x2();

        session.leftClick(at(1, 1));
        session.togglePause();
        session.restart();
        ticker.tick(5);

        assertThat(session.isPaused()).isFalse();
        assertThat(session.getRemainingSeconds()).isEqualTo(LIMIT);
        assertThat(listener.events).contains("pause:false");
    }

    @TmsLink("REQ-005")
    @TmsLink("REQ-043")
    @Test
    @DisplayName("REQ-005 AC-6, REQ-043 AC-1: Should not record result when restarting unfinished game")
    @Story("Session restart")
    @Description(
            "Verifies that restarting an unfinished game does not "
                    + "record a win or a loss in the statistics repository."
    )
    void restartingUnfinishedGameDoesNotRecordResult() {

        GameSession session = session2x2();

        session.leftClick(at(1, 1));
        session.restart();

        assertThat(stats.losses).isZero();
        assertThat(stats.wins).isEmpty();
    }

    StatsRepository failingStats = new StatsRepository() {

        @Override
        public void recordWin(Difficulty difficulty, int seconds) {
            throw new IllegalStateException("Save failed");
        }

        @Override
        public void recordLoss(Difficulty difficulty) {
            throw new IllegalStateException("Save failed");
        }

        @Override
        public DifficultyStats get(Difficulty difficulty) {
            return DifficultyStats.EMPTY;
        }

        @Override
        public void reset() {
            // Nothing to reset.
        }
    };

    @TmsLink("REQ-023")
    @Test
    @DisplayName("Should not restart timer on subsequent left click")
    @Story("Timer management")
    @Description(
            "Verifies that subsequent left clicks do not restart "
                    + "the timer or emit duplicate pause availability events."
    )
    void subsequentLeftClickDoesNotRestartTimer() {

        GameSession session = session2x2();

        session.leftClick(at(1, 1));
        ticker.tick(3);

        session.leftClick(at(1, 0));

        assertThat(session.getRemainingSeconds()).isEqualTo(LIMIT - 3);
        assertThat(session.isPauseAvailable()).isTrue();
        assertThat(listener.events)
                .containsOnlyOnce("pauseAvailable:true");
    }

    @TmsLink("REQ-026")
    @Test
    @DisplayName("Should notify that pause is unavailable after restart")
    @Story("Session restart")
    @Description(
            "Verifies that restarting a game notifies the listener "
                    + "that the pause functionality is unavailable "
                    + "until the first move of the new game."
    )
    void restartNotifiesPauseAvailabilityChanged() {

        GameSession session = session2x2();

        session.leftClick(at(1, 1));

        listener.events.clear();

        session.restart();

        assertThat(listener.events)
                .contains("pauseAvailable:false");
    }

    @TmsLink("REQ-005")
    @Test
    @DisplayName("Should notify board change after restart")
    @Story("Session restart")
    @Description(
            "Verifies that restarting a game notifies the listener "
                    + "about the board reset so that the view "
                    + "can render the initial board state."
    )
    void restartNotifiesBoardChanged() {

        GameSession session = session2x2();

        listener.events.clear();

        session.restart();

        assertThat(listener.events)
                .contains("board");
    }

    @TmsLink("REQ-005")
    @TmsLink("REQ-021")
    @Test
    @DisplayName("Should notify remaining bombs after restart")
    @Story("Session restart")
    @Description(
            "Verifies that restarting a game notifies the listener "
                    + "about the restored number of remaining bombs."
    )
    void restartNotifiesRemainingBombsChanged() {

        GameSession session = session2x2();

        session.rightClick(at(1, 0));

        listener.events.clear();

        session.restart();

        assertThat(listener.events)
                .contains("mines:1");
    }

    // Dispose

    @TmsLink("REQ-006")
    @Test
    @DisplayName("AC-2: Should stop timer and ignore input after disposal")
    @Story("Session lifecycle")
    @Description(
            "Verifies that disposing a session stops its timer, "
                    + "disables pause functionality and prevents "
                    + "subsequent input, restart and statistics updates."
    )
    void disposeStopsTimerAndIgnoresInput() {

        GameSession session = session2x2();

        session.leftClick(at(1, 1));
        session.dispose();

        session.leftClick(at(1, 0));
        session.rightClick(at(0, 1));
        session.togglePause();
        session.restart();
        ticker.tick(5);

        assertThat(ticker.isRunning()).isFalse();
        assertThat(session.isPauseAvailable()).isFalse();
        assertThat(stateOf(session, 1, 0)).isEqualTo(CellState.CLOSED);
        assertThat(stats.losses).isZero();
        assertThat(stats.wins).isEmpty();
    }

    @TmsLink("REQ-053")
    @Test
    @DisplayName("AC-1: Should handle statistics repository failure")
    @Story("Game result handling")
    @Description(
            "Verifies that a runtime exception thrown by the statistics "
                    + "repository is handled without interrupting "
                    + "game completion or preventing listener notification."
    )
    void shouldHandleStatisticsRepositoryFailure() {

        GameSession session = new GameSession(
                Difficulty.EASY,
                new FixedLayoutGameFactory("*.", ".."),
                failingStats,
                ticker,
                LIMIT
        );

        session.setListener(listener);

        session.leftClick(at(1, 1));
        session.leftClick(at(0, 0));

        assertThat(session.getState())
                .isEqualTo(GameState.LOST_BOMB);

        assertThat(listener.results)
                .containsExactly(
                        new GameResult(GameState.LOST_BOMB, 0)
                );
    }

    @TmsLink("REQ-011")
    @Test
    @DisplayName("Should notify board change after left click")
    @Story("Board updates")
    @Description(
            "Verifies that an accepted left-click action notifies "
                    + "the listener about the board change "
                    + "so that the view can be refreshed."
    )
    void leftClickNotifiesBoardChanged() {

        GameSession session = session2x2();

        listener.events.clear();

        session.leftClick(at(1, 1));

        assertThat(listener.events)
                .contains("board");
    }



    @TmsLink("REQ-006")
    @Test
    @DisplayName("Should allow disposing session more than once")
    void disposeCanBeCalledMultipleTimes() {

        GameSession session = session2x2();

        session.leftClick(at(1, 1));

        session.dispose();
        session.dispose();

        assertThat(ticker.isRunning()).isFalse();
        assertThat(session.isPauseAvailable()).isFalse();
    }

    @TmsLink("REQ-032")
    @Test
    @DisplayName("Should notify board change after timeout")
    @Story("Timer management")
    @Description(
            "Verifies that expiration of the time limit notifies "
                    + "the listener about the board change "
                    + "after the game enters the timeout state."
    )
    void timeoutNotifiesBoardChanged() {

        GameSession session = session(2, "*.", "..");

        session.leftClick(at(1, 1));

        listener.events.clear();

        ticker.tick(2);

        assertThat(listener.events)
                .contains("board");
    }

    // Test doubles

    /** A ticker that deliberately ignores stop(), simulating
     * an already queued tick.
     */
    private static final class LeakyTicker implements Ticker {

        private Runnable onTick;

        @Override
        public void start(Runnable onTick) {
            this.onTick = onTick;
        }

        @Override
        public void pause() {
            // Intentionally ignored.
        }

        @Override
        public void resume() {
            // Intentionally ignored.
        }

        @Override
        public void stop() {
            // Intentionally ignored.
        }

        /** Executes the stored timer callback.
         */
        void tick() {
            onTick.run();
        }
    }

    /** In-memory statistics repository used to record
     * wins and losses during session tests.
     */
    private static final class RecordingStats implements StatsRepository {

        private final List<String> wins = new ArrayList<>();
        private int losses;

        @Override
        public void recordWin(Difficulty difficulty, int seconds) {
            wins.add(difficulty + ":" + seconds);
        }

        @Override
        public void recordLoss(Difficulty difficulty) {
            losses++;
        }

        @Override
        public DifficultyStats get(Difficulty difficulty) {
            return DifficultyStats.EMPTY;
        }

        @Override
        public void reset() {
            wins.clear();
            losses = 0;
        }
    }

    /** Test listener that records session events and game results
     * for subsequent assertions.
     */
    private static final class RecordingListener
            implements GameSessionListener {

        private final List<String> events = new ArrayList<>();
        private final List<GameResult> results = new ArrayList<>();

        @Override
        public void boardChanged() {
            events.add("board");
        }

        @Override
        public void minesChanged(int remaining) {
            events.add("mines:" + remaining);
        }

        @Override
        public void timeChanged(int remainingSeconds) {
            events.add("time:" + remainingSeconds);
        }

        @Override
        public void pauseChanged(boolean paused) {
            events.add("pause:" + paused);
        }

        @Override
        public void pauseAvailabilityChanged(boolean available) {
            events.add("pauseAvailable:" + available);
        }

        @Override
        public void finished(GameResult result) {
            results.add(result);
        }

        @Override
        public void restarted() {
            events.add("restarted");
        }
    }
}


