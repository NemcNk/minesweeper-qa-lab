package session;

import core.FixedLayoutGameFactory;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import model.CellContent;
import model.CellState;
import model.Coord;
import model.Difficulty;
import model.GameState;
import stats.DifficultyStats;
import stats.InMemoryStatsRepository;
import stats.JsonStatsRepository;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Acceptance tests verifying the correct behavior of a game session.
 * Tests cover game session management, timer functionality,
 * interaction with game statistics.
 */
@Epic("Game")
@Feature("Game session")
@Story("Acceptance criteria")
@Severity(SeverityLevel.NORMAL)
@Tag("Integration")
class GameSessionAcceptanceTest {

    /** Temporary directory used for test files. */
    @TempDir
    Path dir;

    /** Manually controlled ticker used to track time in tests. */
    private final ManualTicker ticker = new ManualTicker();

    /** In-memory repository used to store game statistics during tests. */
    private final InMemoryStatsRepository stats = new InMemoryStatsRepository();

    /**
     * Creates coordinates for the specified cell position.
     *
     * @param x the horizontal coordinate
     * @param y the vertical coordinate
     * @return the coordinates of the specified cell
     */
    private static Coord at(int x, int y) {
        return new Coord(x, y);
    }

    /** Easy session with the real Easy time limit and a fixed 2x2 board. */
    private GameSession easy2x2() {
        return new GameSession(Difficulty.EASY,
                new FixedLayoutGameFactory("*.", ".."), stats, ticker);
    }

    /**
     * Returns the states of all cells on the game board.
     * The states are collected row by row, from top to bottom
     * and from left to right.
     *
     * @param session the game session whose board is inspected
     * @return a list of cell states in iteration order
     */
    private static List<CellState> states(GameSession session) {
        List<CellState> result = new ArrayList<>();
        for (int y = 0; y < session.getBoard().getRows(); y++) {
            for (int x = 0; x < session.getBoard().getColumns(); x++) {
                result.add(session.getBoard().getCell(at(x, y)).getState());
            }
        }
        return result;
    }

    @TmsLink("REQ-015")
    @Test
    @DisplayName("AC-1: pressing an opened empty cell changes neither cells, MINES nor TIME")
    void openedEmptyCellPressChangesNothing() {
        GameSession session = new GameSession(Difficulty.EASY,
                new FixedLayoutGameFactory("*..."), stats, ticker);
        session.rightClick(at(3, 0));
        session.leftClick(at(2, 0));
        session.rightClick(at(3, 0));
        List<CellState> before = states(session);
        int mines = session.getRemainingBombs();
        int time = session.getRemainingSeconds();

        session.leftClick(at(2, 0));

        assertThat(states(session)).isEqualTo(before);
        assertThat(session.getRemainingBombs()).isEqualTo(mines);
        assertThat(session.getRemainingSeconds()).isEqualTo(time);
    }

    @TmsLink("REQ-021")
    @ParameterizedTest(name = "AC-1: MINES starts with the number of mines of the level [{0}]")
    @DisplayName("AC-1: MINES starts with the number of mines of the level")
    @EnumSource(Difficulty.class)
    void minesStartAtLevelValue(Difficulty difficulty) {
        GameSession session = new GameSession(
                difficulty, new RandomGameFactory(), stats, ticker);

        assertThat(session.getRemainingBombs()).isEqualTo(difficulty.getMines());
    }

    @TmsLink("REQ-023")
    @Test
    @DisplayName("AC-2: placing and removing flags does not start the timer")
    void flagsDoNotStartTimer() {
        GameSession session = easy2x2();

        session.rightClick(at(1, 0));
        session.rightClick(at(1, 0));
        ticker.tick(10);

        assertThat(ticker.isRunning()).isFalse();
        assertThat(session.getRemainingSeconds()).isEqualTo(600);
    }

    @TmsLink("REQ-025")
    @ParameterizedTest(name = "AC-1: TIME does not change after the game ends [{0}]")
    @DisplayName("AC-1: TIME does not change after the game ends")
    @EnumSource(value = GameState.class, names = {"WON", "LOST_BOMB"})
    void timeFrozenAfterEnd(GameState outcome) {
        GameSession session = easy2x2();
        session.leftClick(at(1, 1));
        ticker.tick(5);
        if (outcome == GameState.WON) {
            session.leftClick(at(1, 0));
            session.leftClick(at(0, 1));
        } else {
            session.leftClick(at(0, 0));
        }

        ticker.tick(10);

        assertThat(session.getState()).isEqualTo(outcome);
        assertThat(session.getRemainingSeconds()).isEqualTo(595);
    }

    @TmsLink("REQ-029")
    @Test
    @DisplayName("AC-1, AC-2: a win at 8:20 on Easy takes 100 s, pauses not counted")
    void elapsedTimeExcludesPause() {
        GameSession session = easy2x2();
        session.leftClick(at(1, 1));
        ticker.tick(40);
        session.togglePause();
        ticker.tick(300);
        session.togglePause();
        ticker.tick(60);
        assertThat(session.getRemainingSeconds()).isEqualTo(500);

        session.leftClick(at(1, 0));
        session.leftClick(at(0, 1));

        assertThat(session.getElapsedSeconds()).isEqualTo(100);
        assertThat(stats.get(Difficulty.EASY).bestTimeSeconds()).hasValue(100);
    }

    @TmsLink("REQ-030")
    @Test
    @DisplayName("AC-1, AC-3: the win occurs only when the last safe cell is opened")
    void winOnLastSafeCell() {
        GameSession session = easy2x2();
        session.leftClick(at(1, 1));
        session.rightClick(at(1, 0));
        session.leftClick(at(0, 1));
        assertThat(session.getState()).isEqualTo(GameState.PLAYING);

        session.rightClick(at(1, 0));
        session.leftClick(at(1, 0));

        assertThat(session.getState()).isEqualTo(GameState.WON);
    }

    @TmsLink("REQ-042")
    @Test
    @DisplayName("AC-2: restart and leaving after the end do not duplicate the record")
    void finishedGameRecordedOnce() {
        GameSession session = easy2x2();
        session.leftClick(at(1, 1));
        session.leftClick(at(0, 0));

        session.restart();
        session.dispose();

        assertThat(stats.get(Difficulty.EASY).losses()).isEqualTo(1);
        assertThat(stats.get(Difficulty.EASY).wins()).isZero();
    }

    @TmsLink("REQ-043")
    @Test
    @DisplayName("AC-3: closing the application during a game records nothing")
    void closingDuringGameRecordsNothing() {
        Path file = dir.resolve("statistics.json");
        GameSession session = new GameSession(Difficulty.EASY,
                new FixedLayoutGameFactory("*.", ".."),
                new JsonStatsRepository(file), ticker);
        session.leftClick(at(1, 1));
        ticker.tick(5);

        // the application closes: nothing else is called on the session
        assertThat(new JsonStatsRepository(file).get(Difficulty.EASY))
                .isEqualTo(DifficultyStats.EMPTY);
    }

    @TmsLink("REQ-059")
    @ParameterizedTest(name = "AC-1: all scenarios run without exceptions [{0}]")
    @DisplayName("AC-1: all scenarios run without exceptions")
    @EnumSource(Difficulty.class)
    void fullScenariosOnEveryLevel(Difficulty difficulty) {
        JsonStatsRepository file =
                new JsonStatsRepository(dir.resolve("statistics.json"));
        GameSession session = new GameSession(
                difficulty, new RandomGameFactory(), file, ticker);

        // win, with a pause in the middle
        session.leftClick(at(0, 0));
        session.togglePause();
        session.togglePause();
        forEachCell(difficulty, c -> {
            if (session.getBoard().getCell(c).getContent() != CellContent.BOMB) {
                session.leftClick(c);
            }
        });
        assertThat(session.getState()).isEqualTo(GameState.WON);

        // restart and loss by mine
        session.restart();
        session.leftClick(at(0, 0));
        forEachCell(difficulty, c -> {
            if (session.getBoard().getCell(c).getContent() == CellContent.BOMB) {
                session.leftClick(c);
            }
        });
        assertThat(session.getState()).isEqualTo(GameState.LOST_BOMB);

        // restart and loss by time-out
        session.restart();
        session.leftClick(at(0, 0));
        if (session.getState() == GameState.PLAYING) {
            ticker.tick(difficulty.getTimeMinutes() * 60);
            assertThat(session.getState()).isEqualTo(GameState.TIMEOUT);
        }

        file.reset();
        assertThat(file.get(difficulty)).isEqualTo(DifficultyStats.EMPTY);
    }

    @TmsLink("REQ-062")
    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    @DisplayName("AC-1: pause, resume and time expiry on Easy run far below the limit")
    void pauseResumeExpiryWithoutRealTime() {
        GameSession session = easy2x2();
        session.leftClick(at(1, 1));
        session.togglePause();
        ticker.tick(1000);
        session.togglePause();
        ticker.tick(600);

        assertThat(session.getState()).isEqualTo(GameState.TIMEOUT);
    }

    /**
     * Iterates over all cells of the game field and applies the specified action
     * to each cell.
     * The iteration is performed row by row, from top to bottom and from left to right.
     *
     * @param difficulty the difficulty level defining the size of the game field
     * @param action the action to perform on each cell's coordinates
     */
    private static void forEachCell(
            Difficulty difficulty, java.util.function.Consumer<Coord> action) {
        for (int y = 0; y < difficulty.getSize(); y++) {
            for (int x = 0; x < difficulty.getSize(); x++) {
                action.accept(at(x, y));
            }
        }
    }
}
