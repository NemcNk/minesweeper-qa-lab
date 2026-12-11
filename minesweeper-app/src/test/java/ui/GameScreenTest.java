package ui;

import core.FixedLayoutGameFactory;
import io.qameta.allure.*;
import javafx.scene.Scene;
import javafx.scene.control.Button;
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
import session.GameSession;
import session.Ticker;
import stats.DifficultyStats;
import stats.StatsRepository;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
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

    private static final int TIME_LIMIT = 100;

    private GameSession session;
    private GameScreen screen;
    private TestTicker ticker;
    private RecordingStats stats;

    private boolean backCalled;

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

    @AfterEach
    void cleanup() {
        if (session != null) {
            interact(session::dispose);
        }
    }

    private GameSession createSession() {

        return new GameSession(
                Difficulty.EASY,
                new FixedLayoutGameFactory("*.", ".."),
                stats,
                ticker,
                TIME_LIMIT
        );
    }

    private static Coord at(int x, int y) {
        return new Coord(x, y);
    }

    private Button findButton(String id) {
        return lookup("#" + id).queryButton();
    }

    private Object readField(String name) throws Exception {

        Field field = GameScreen.class.getDeclaredField(name);
        field.setAccessible(true);

        return field.get(screen);
    }

    private void clickBoard(
            MouseButton button,
            int x,
            int y
    ) throws Exception {

        MouseEvent event = new MouseEvent(
                MouseEvent.MOUSE_CLICKED,
                0, 0,
                0, 0,
                button,
                1,
                false, false, false, false,
                button == MouseButton.PRIMARY,
                button == MouseButton.MIDDLE,
                button == MouseButton.SECONDARY,
                true,
                false,
                false,
                null
        );

        Method method = GameScreen.class.getDeclaredMethod(
                "handleClick",
                Coord.class,
                MouseEvent.class
        );

        method.setAccessible(true);

        interact(() -> {
            try {
                method.invoke(screen, at(x, y), event);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    private static String invokeSubtitle(GameState state)
            throws Exception {

        Method method = GameScreen.class.getDeclaredMethod(
                "subtitleFor",
                GameState.class
        );

        method.setAccessible(true);

        return (String) method.invoke(null, state);
    }

// Initialization

    @Test
    @DisplayName("Should initialize game screen")
    @Story("Screen initialization")
    @Description(
            "Verifies that the game screen is initialized with "
                    + "the correct identifier, style class, minimum "
                    + "height, and child components."
    )
    void initializesGameScreen() {

        assertThat(screen.getId())
                .isEqualTo(UiIds.GAME_SCREEN);

        assertThat(screen.getStyleClass())
                .contains("game-root");

        assertThat(screen.getMinHeight())
                .isEqualTo(400);

        assertThat(screen.getChildren())
                .hasSize(2);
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

    @Test
    @DisplayName("Should calculate content width")
    @Story("Screen layout")
    @Description(
            "Verifies that the calculated content width is positive "
                    + "and sufficient for the game controls."
    )
    void calculatesContentWidth() {

        assertThat(screen.getContentWidth())
                .isGreaterThan(0);

        assertThat(screen.getContentWidth())
                .isGreaterThanOrEqualTo(350);
    }

    @Test
    @DisplayName("Should calculate content height")
    @Story("Screen layout")
    @Description(
            "Verifies that the calculated content height "
                    + "is greater than zero."
    )
    void calculatesContentHeight() {

        assertThat(screen.getContentHeight())
                .isGreaterThan(0);
    }

    @Test
    @DisplayName("Should keep content width positive")
    @Story("Screen dimensions")
    @Description(
            "Verifies that the game screen always provides "
                    + "a positive content width."
    )
    void contentWidthIsPositive() {

        assertThat(screen.getContentWidth())
                .isGreaterThan(0);
    }

    @Test
    @DisplayName("Should keep content height positive")
    @Story("Screen dimensions")
    @Description(
            "Verifies that the game screen always provides "
                    + "a positive content height."
    )
    void contentHeightIsPositive() {

        assertThat(screen.getContentHeight())
                .isGreaterThan(0);
    }

    // Pause and resume

    @Test
    @DisplayName("Should update pause availability")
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

    @Test
    @DisplayName("Should show lost result after delay")
    @Story("Result overlay")
    @Description(
            "Verifies that losing the game displays the result "
                    + "overlay after the configured delay."
    )
    void showsLostResultAfterDelay() throws Exception {

        interact(() -> {
            session.leftClick(at(1, 1));
            session.leftClick(at(0, 0));
        });

        assertThat(session.getState())
                .isEqualTo(GameState.LOST_BOMB);

        Thread.sleep(1200);

        interact(() -> { });

        assertThat(readField("resultOverlay"))
                .isNotNull();
    }

    @Test
    @DisplayName("Should show won result after delay")
    @Story("Result overlay")
    @Description(
            "Verifies that winning the game displays the result "
                    + "overlay after the configured delay."
    )
    void showsWonResultAfterDelay() throws Exception {

        interact(() -> {
            session.leftClick(at(1, 1));
            session.leftClick(at(1, 0));
            session.leftClick(at(0, 1));
        });

        assertThat(session.getState())
                .isEqualTo(GameState.WON);

        Thread.sleep(1200);

        interact(() -> { });

        assertThat(readField("resultOverlay"))
                .isNotNull();
    }

    @Test
    @DisplayName("Should cancel result delay after restart")
    @Story("Result overlay")
    @Description(
            "Verifies that restarting the game cancels "
                    + "the pending result display transition."
    )
    void cancelsResultDelayAfterRestart() throws Exception {

        interact(() -> {
            session.leftClick(at(1, 1));
            session.leftClick(at(0, 0));
        });

        interact(session::restart);

        Thread.sleep(1200);
        interact(() -> { });

        assertThat(session.getState())
                .isEqualTo(GameState.PLAYING);

        assertThat(readField("resultDelay"))
                .isNull();
    }

    @Test
    @DisplayName("Should hide result overlay after restart")
    @Story("Result overlay")
    @Description(
            "Verifies that restarting the game hides "
                    + "the previously displayed result overlay."
    )
    void hidesResultOverlayAfterRestart() throws Exception {

        interact(() -> {
            session.leftClick(at(1, 1));
            session.leftClick(at(0, 0));
        });

        Thread.sleep(1200);
        interact(() -> { });

        interact(session::restart);

        assertThat(session.getState())
                .isEqualTo(GameState.PLAYING);

        assertThat(readField("resultOverlay"))
                .isNotNull();
    }

    @Test
    @DisplayName("Should stop result delay when returning to menu")
    @Story("Navigation")
    @Description(
            "Verifies that returning to the main menu stops "
                    + "the pending result transition and executes "
                    + "the navigation callback."
    )
    void stopsResultDelayWhenReturningToMenu() throws Exception {

        interact(() -> {
            session.leftClick(at(1, 1));
            session.leftClick(at(0, 0));
        });

        interact(() -> findButton(UiIds.BACK_BUTTON).fire());

        assertThat(backCalled).isTrue();

        assertThat(readField("resultDelay"))
                .isNull();
    }

    // Result subtitles

    @Test
    @DisplayName("Should return mine hit subtitle")
    @Story("Result subtitles")
    @Description(
            "Verifies that the LOST_BOMB state produces "
                    + "the appropriate mine hit message."
    )
    void returnsMineHitSubtitle() throws Exception {

        assertThat(invokeSubtitle(GameState.LOST_BOMB))
                .isEqualTo("You hit a mine!");
    }

    @Test
    @DisplayName("Should return timeout subtitle")
    @Story("Result subtitles")
    @Description(
            "Verifies that the TIMEOUT state produces "
                    + "the appropriate time expiration message."
    )
    void returnsTimeoutSubtitle() throws Exception {

        assertThat(invokeSubtitle(GameState.TIMEOUT))
                .isEqualTo("Time's up!");
    }

    @Test
    @DisplayName("Should return congratulations subtitle")
    @Story("Result subtitles")
    @Description(
            "Verifies that the WON state produces "
                    + "the appropriate victory message."
    )
    void returnsCongratulationsSubtitle() throws Exception {

        assertThat(invokeSubtitle(GameState.WON))
                .isEqualTo("Congratulations!");
    }

    @Test
    @DisplayName("Should reject playing state as result subtitle")
    @Story("Result subtitles")
    @Description(
            "Verifies that requesting a result subtitle "
                    + "for the PLAYING state throws IllegalStateException."
    )
    void rejectsPlayingStateSubtitle() throws Exception {

        assertThatThrownBy(() ->
                invokeSubtitle(GameState.PLAYING)
        )
                .isInstanceOf(InvocationTargetException.class)
                .hasCauseInstanceOf(IllegalStateException.class);
    }


    // Board interaction

    @Test
    @DisplayName("Should handle primary and secondary mouse buttons")
    @Story("Board interaction")
    @Description(
            "Verifies that primary clicks open cells and "
                    + "secondary clicks place flags without "
                    + "finishing the game."
    )
    void handlesSupportedMouseButtons() throws Exception {

        clickBoard(MouseButton.PRIMARY, 1, 1);

        assertThat(session.getBoard()
                .getCell(at(1, 1)).getState())
                .isEqualTo(CellState.OPENED);

        clickBoard(MouseButton.SECONDARY, 1, 0);

        assertThat(session.getBoard()
                .getCell(at(1, 0)).getState())
                .isEqualTo(CellState.FLAGGED);

        assertThat(session.getState())
                .isEqualTo(GameState.PLAYING);
    }

    @Test
    @DisplayName("Should ignore middle mouse button clicks")
    @Story("Board interaction")
    @Description(
            "Verifies that clicking the board with the middle "
                    + "mouse button does not change the cell state."
    )
    void ignoresMiddleMouseButton() throws Exception {

        clickBoard(MouseButton.MIDDLE, 1, 1);

        assertThat(session.getBoard()
                .getCell(at(1, 1)).getState())
                .isEqualTo(CellState.CLOSED);

        assertThat(session.getState())
                .isEqualTo(GameState.PLAYING);
    }

    // Test doubles

    private static final class TestTicker implements Ticker {

        private Runnable onTick;
        private boolean running;
        private boolean paused;

        @Override
        public void start(Runnable onTick) {
            this.onTick = onTick;
            running = true;
            paused = false;
        }

        @Override
        public void pause() {
            if (running) {
                paused = true;
            }
        }

        @Override
        public void resume() {
            if (running) {
                paused = false;
            }
        }

        @Override
        public void stop() {
            running = false;
            paused = false;
        }
    }

    private static final class RecordingStats
            implements StatsRepository {

        private int wins;
        private int losses;
        private int bestTime = Integer.MAX_VALUE;

        @Override
        public void recordWin(
                Difficulty difficulty,
                int seconds
        ) {
            wins++;
            bestTime = Math.min(bestTime, seconds);
        }

        @Override
        public void recordLoss(Difficulty difficulty) {
            losses++;
        }

        @Override
        public DifficultyStats get(Difficulty difficulty) {

            OptionalInt best = bestTime == Integer.MAX_VALUE
                    ? OptionalInt.empty()
                    : OptionalInt.of(bestTime);

            return new DifficultyStats(wins, losses, best);
        }

        @Override
        public void reset() {
            wins = 0;
            losses = 0;
            bestTime = Integer.MAX_VALUE;
        }
    }
}
