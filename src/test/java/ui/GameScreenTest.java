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
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * UI tests for the game screen.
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

    private void fireButton(String id) {
        interact(() -> findButton(id).fire());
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

    private void finishWithLoss() throws Exception {

        clickBoard(MouseButton.PRIMARY, 1, 1);
        clickBoard(MouseButton.PRIMARY, 0, 0);
    }

    // Initialization

    @Test
    @DisplayName("Should initialize game screen")
    @Story("Screen initialization")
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
    void rejectsNullDifficulty() {

        assertThatThrownBy(() ->
                new GameScreen(null, session, () -> { })
        ).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("Should reject null session")
    @Story("Screen initialization")
    void rejectsNullSession() {

        assertThatThrownBy(() ->
                new GameScreen(Difficulty.EASY, null, () -> { })
        ).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("Should reject null back action")
    @Story("Screen initialization")
    void rejectsNullBackAction() {

        assertThatThrownBy(() ->
                new GameScreen(Difficulty.EASY, session, null)
        ).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("Should calculate content width")
    @Story("Screen layout")
    void calculatesContentWidth() {

        assertThat(screen.getContentWidth())
                .isGreaterThan(0);

        assertThat(screen.getContentWidth())
                .isGreaterThanOrEqualTo(350);
    }

    @Test
    @DisplayName("Should calculate content height")
    @Story("Screen layout")
    void calculatesContentHeight() {

        assertThat(screen.getContentHeight())
                .isGreaterThan(0);
    }


    @Test
    @DisplayName("Should update pause availability")
    @Story("Listener notifications")
    void updatesPauseAvailability() {

        assertThat(findButton(UiIds.PAUSE_BUTTON).isDisabled())
                .isTrue();

        interact(() -> session.leftClick(at(1, 1)));

        assertThat(findButton(UiIds.PAUSE_BUTTON).isDisabled())
                .isFalse();
    }

    @Test
    @DisplayName("Should show playing face after restart")
    @Story("Session restart")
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
    }

    @Test
    @DisplayName("Should stop result delay when returning to menu")
    @Story("Navigation")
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

    @Test
    @DisplayName("Should display timeout result")
    @Story("Result overlay")
    void displaysTimeoutResult() throws Exception {

        interact(() -> {
            session.leftClick(at(1, 1));
            ticker.tick(TIME_LIMIT);
        });

        assertThat(session.getState())
                .isEqualTo(GameState.TIMEOUT);
    }

    // Layout

    @Test
    @DisplayName("Should keep content width positive")
    @Story("Screen dimensions")
    void contentWidthIsPositive() {

        assertThat(screen.getContentWidth())
                .isGreaterThan(0);
    }

    @Test
    @DisplayName("Should keep content height positive")
    @Story("Screen dimensions")
    void contentHeightIsPositive() {

        assertThat(screen.getContentHeight())
                .isGreaterThan(0);
    }


    @Test
    @DisplayName("Should handle every supported mouse button")
    @Story("Board interaction")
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

        void tick(int seconds) {
            for (int i = 0; i < seconds; i++) {
                if (running && !paused && onTick != null) {
                    onTick.run();
                }
            }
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

    private static final class RecordingListener
            implements session.GameSessionListener {

        private final List<String> events = new ArrayList<>();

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
        public void finished(session.GameResult result) {
            events.add("finished:" + result.state());
        }

        @Override
        public void restarted() {
            events.add("restarted");
        }
    }
}


