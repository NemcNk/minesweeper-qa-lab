package session;

import core.FixedLayoutGameFactory;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import model.Coord;
import model.Difficulty;
import model.GameState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import stats.DifficultyStats;
import stats.JsonStatsRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.OptionalInt;

import static org.assertj.core.api.Assertions.assertThat;

/** Integration tests for {@link GameSession} and
 * {@link JsonStatsRepository}.
 *
 * <p>Verifies end-to-end game session scenarios without a user interface.
 * A real game with a fixed bomb layout is played through a GameSession,
 * and its results are stored in a real JsonStatsRepository.
 *
 * <p>A second repository instance opened on the same file simulates
 * an application restart and verifies that stored results persist.
 *
 * <p>The 2x2 board has one bomb at (0,0); the other three cells show 1.
 * A first click on (1,1) opens only that cell, so the game goes on.
 */
@Epic("Game")
@Feature("Session Management")
@Severity(SeverityLevel.NORMAL)
@Tag("Integration")
class GameSessionStatsIntegrationTest {

    /** Predefined 2x2 board layout used in integration tests. */
    private static final String[] BOARD_2X2 = {"*.", ".."};

    /** Temporary directory used to store statistics files during tests. */
    @TempDir
    Path dir;

    /** Manual ticker used to control timer progression during tests. */
    private final ManualTicker ticker = new ManualTicker();

    /** Returns the path to the temporary statistics file.
     *
     * @return statistics file path
     */
    private Path file() {
        return dir.resolve("statistics.json");
    }

    /** Opens a new repository instance using the statistics file.
     *
     * <p>Creating a new instance simulates reading persisted data
     * after an application restart.
     *
     * @return newly opened statistics repository
     */
    private JsonStatsRepository open() {
        return new JsonStatsRepository(file());
    }

    /** Creates a game session with the default time limit.
     *
     * @param repository statistics repository
     * @return configured game session
     */
    private GameSession newSession(JsonStatsRepository repository) {
        return newSession(repository, 600);
    }

    /** Creates a game session with a specified time limit.
     *
     * @param repository statistics repository
     * @param timeLimitSeconds game time limit in seconds
     * @return configured game session
     */
    private GameSession newSession(
            JsonStatsRepository repository,
            int timeLimitSeconds
    ) {
        return new GameSession(
                Difficulty.EASY,
                new FixedLayoutGameFactory(BOARD_2X2),
                repository,
                ticker,
                timeLimitSeconds
        );
    }

    /** Creates a board coordinate.
     *
     * @param x column
     * @param y row
     * @return coordinate
     */
    private static Coord at(int x, int y) {
        return new Coord(x, y);
    }

    /** Creates expected difficulty statistics.
     *
     * @param wins number of wins
     * @param losses number of losses
     * @param best best completion time
     * @return expected difficulty statistics
     */
    private static DifficultyStats stats(
            int wins,
            int losses,
            OptionalInt best
    ) {
        return new DifficultyStats(wins, losses, best);
    }

    /** Plays a game that ends with a bomb explosion.
     *
     * @param session game session to play
     */
    private static void loseGame(GameSession session) {
        session.leftClick(at(1, 1));
        session.leftClick(at(0, 0));
    }

    /** Plays a game that ends with a victory.
     *
     * @param session game session to play
     * @param seconds elapsed time before completing the game
     */
    private void winGame(GameSession session, int seconds) {
        session.leftClick(at(1, 1));
        ticker.tick(seconds);
        session.leftClick(at(1, 0));
        session.leftClick(at(0, 1));
    }

    // The main scenario of the project

    /** Verifies that a lost game is stored and survives
     * reopening the statistics repository.
     */
    @TmsLink("REQ-041")
    @TmsLink("REQ-048")
    @Test
    @Story("Result persistence")
    @DisplayName("Lost game is stored and survives application restart")
    @Description(
            "Verifies that losing a game stores one loss in the "
                    + "JSON statistics repository and that the result "
                    + "remains available after opening a new repository "
                    + "instance using the same file."
    )
    void lostGameIsStoredAndSurvivesRestart() {

        GameSession session = newSession(open());

        loseGame(session);

        assertThat(session.getState()).isEqualTo(GameState.LOST_BOMB);

        JsonStatsRepository reopened = open();

        assertThat(reopened.get(Difficulty.EASY))
                .isEqualTo(stats(0, 1, OptionalInt.empty()));
    }

    /** Verifies that playing on EASY does not modify statistics
     * for other difficulty levels.
     */
    @TmsLink("REQ-039")
    @Test
    @Story("Difficulty statistics isolation")
    @DisplayName("Other difficulty statistics remain unchanged")
    @Description(
            "Verifies that completing a game on EASY updates only "
                    + "EASY statistics and leaves all other difficulty "
                    + "statistics empty after reopening the repository."
    )
    void otherDifficultiesStayEmpty() {

        loseGame(newSession(open()));

        JsonStatsRepository reopened = open();

        for (Difficulty difficulty : Difficulty.values()) {
            if (difficulty != Difficulty.EASY) {
                assertThat(reopened.get(difficulty))
                        .isEqualTo(DifficultyStats.EMPTY);
            }
        }
    }

    /** Verifies that a won game is stored with its elapsed time.
     */
    @TmsLink("REQ-040")
    @Test
    @Story("Victory statistics")
    @DisplayName("Won game is stored with its completion time")
    @Description(
            "Verifies that winning a game stores one victory "
                    + "and correctly records the elapsed time "
                    + "as the best completion time."
    )
    void wonGameIsStoredWithItsTime() {

        GameSession session = newSession(open());

        winGame(session, 42);

        assertThat(session.getState()).isEqualTo(GameState.WON);
        assertThat(open().get(Difficulty.EASY))
                .isEqualTo(stats(1, 0, OptionalInt.of(42)));
    }

    /** Verifies that a timeout is stored as a loss.
     */
    @TmsLink("REQ-032")
    @TmsLink("REQ-041")
    @Test
    @Story("Timeout statistics")
    @DisplayName("Timeout is recorded as a game loss")
    @Description(
            "Verifies that reaching the time limit changes the "
                    + "game state to TIMEOUT and records the result "
                    + "as a loss in the statistics repository."
    )
    void timeoutIsStoredAsLoss() {

        GameSession session = newSession(open(), 3);

        session.leftClick(at(1, 1));
        ticker.tick(3);

        assertThat(session.getState()).isEqualTo(GameState.TIMEOUT);
        assertThat(open().get(Difficulty.EASY))
                .isEqualTo(stats(0, 1, OptionalInt.empty()));
    }

    /** Verifies that actions performed after game completion
     * do not modify the stored result.
     */
    @TmsLink("REQ-033")
    @TmsLink("REQ-042")
    @Test
    @Story("Finished session protection")
    @DisplayName("Actions after game completion do not change statistics")
    @Description(
            "Verifies that additional clicks, flag operations "
                    + "and timer ticks after a game has ended "
                    + "do not change the previously stored result."
    )
    void clicksAfterTheGameEndedDoNotChangeStoredResult() {

        GameSession session = newSession(open());

        loseGame(session);
        session.leftClick(at(1, 0));
        session.rightClick(at(0, 1));
        ticker.tick(10);

        assertThat(open().get(Difficulty.EASY))
                .isEqualTo(stats(0, 1, OptionalInt.empty()));
    }

    // Several games and several restarts

    /** Verifies that statistics accumulate across multiple
     * game sessions and repository reopenings.
     */
    @TmsLink("REQ-048")
    @Test
    @Story("Statistics accumulation")
    @DisplayName("Game results accumulate across application restarts")
    @Description(
            "Verifies that results from multiple game sessions "
                    + "are accumulated correctly and persist "
                    + "across repository reopenings."
    )
    void resultsAccumulateAcrossRestarts() {

        loseGame(newSession(open()));
        winGame(newSession(open()), 30);

        assertThat(open().get(Difficulty.EASY))
                .isEqualTo(stats(1, 1, OptionalInt.of(30)));
    }

    /** Verifies that the best completion time is updated
     * only when a new victory is faster.
     */
    @TmsLink("REQ-040")
    @Test
    @Story("Best time tracking")
    @DisplayName("Best completion time changes only when a faster victory occurs")
    @Description(
            "Verifies that a slower victory does not replace "
                    + "the existing best time, while a faster "
                    + "victory updates the stored best completion time."
    )
    void bestTimeImprovesOnlyWhenTheNewTimeIsBetter() {

        winGame(newSession(open()), 30);
        winGame(newSession(open()), 50);

        assertThat(open().get(Difficulty.EASY))
                .isEqualTo(stats(2, 0, OptionalInt.of(30)));

        winGame(newSession(open()), 20);

        assertThat(open().get(Difficulty.EASY))
                .isEqualTo(stats(3, 0, OptionalInt.of(20)));
    }

    /** Verifies that restarting an existing session allows
     * multiple finished games to be stored.
     */
    @TmsLink("REQ-005")
    @TmsLink("REQ-042")
    @Test
    @Story("Session restart")
    @DisplayName("Restarting a session stores every completed game")
    @Description(
            "Verifies that completing a lost game, restarting "
                    + "the same GameSession and winning another game "
                    + "stores both results correctly."
    )
    void restartInsideOneSessionStoresEveryFinishedGame() {

        GameSession session = newSession(open());

        loseGame(session);
        session.restart();
        winGame(session, 7);

        assertThat(open().get(Difficulty.EASY))
                .isEqualTo(stats(1, 1, OptionalInt.of(7)));
    }

    // Games that are not finished are not counted

    /** Verifies that abandoning an unfinished game does not
     * create a statistics file or store a result.
     */
    @TmsLink("REQ-043")
    @Test
    @Story("Unfinished game handling")
    @DisplayName("Abandoned unfinished game is not stored")
    @Description(
            "Verifies that disposing an unfinished game session "
                    + "does not persist any result and does not "
                    + "create the statistics file."
    )
    void abandonedGameWritesNothing() {

        GameSession session = newSession(open());

        session.leftClick(at(1, 1));
        ticker.tick(5);
        session.dispose();

        assertThat(Files.exists(file())).isFalse();
        assertThat(open().get(Difficulty.EASY))
                .isEqualTo(DifficultyStats.EMPTY);
    }

    /** Verifies that restarting an unfinished game does not
     * persist a result.
     */
    @TmsLink("REQ-043")
    @Test
    @Story("Unfinished game handling")
    @DisplayName("Restarting an unfinished game does not store a result")
    @Description(
            "Verifies that restarting a game before it finishes "
                    + "does not create a statistics file or "
                    + "persist an unfinished result."
    )
    void restartOfAnUnfinishedGameWritesNothing() {

        GameSession session = newSession(open());

        session.leftClick(at(1, 1));
        session.restart();

        assertThat(Files.exists(file())).isFalse();
    }

    // Reset

    /** Verifies that resetting the repository removes
     * previously stored results from the file.
     */
    @TmsLink("REQ-047")
    @Test
    @Story("Statistics reset")
    @DisplayName("Reset removes previously stored game results")
    @Description(
            "Verifies that resetting the statistics repository "
                    + "removes previously stored wins and losses "
                    + "and that the cleared statistics remain empty "
                    + "after reopening the repository."
    )
    void resetRemovesStoredResultsFromTheFile() {

        JsonStatsRepository repository = open();

        loseGame(newSession(repository));
        winGame(newSession(repository), 12);
        repository.reset();

        assertThat(open().get(Difficulty.EASY))
                .isEqualTo(DifficultyStats.EMPTY);
    }

    // Production factory: random layout

    /** Verifies that a game created with the production random
     * layout factory is stored exactly once.
     */
    @TmsLink("REQ-042")
    @Test
    @Story("Random game statistics")
    @DisplayName("Random game result is stored exactly once")
    @Description(
            "Verifies that a game using RandomGameFactory is "
                    + "persisted exactly once after completion, "
                    + "with the stored win or loss matching "
                    + "the actual game result."
    )
    void randomGameIsStoredExactlyOnce() {

        JsonStatsRepository repository = open();

        GameSession session = new GameSession(
                Difficulty.EASY,
                new RandomGameFactory(),
                repository,
                ticker
        );

        // Open every cell until the game ends: either a bomb or the last
        // safe cell stops it.
        int size = Difficulty.EASY.getSize();

        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                if (session.getState() != GameState.PLAYING) {
                    break;
                }

                session.leftClick(at(x, y));
            }

            if (session.getState() != GameState.PLAYING) {
                break;
            }
        }

        GameState result = session.getState();
        DifficultyStats stored = open().get(Difficulty.EASY);

        assertThat(result == GameState.WON || result == GameState.LOST_BOMB)
                .isTrue();
        assertThat(stored.wins() + stored.losses()).isEqualTo(1);
        assertThat(stored.wins()).isEqualTo(result == GameState.WON ? 1 : 0);
    }
}

