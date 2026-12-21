package e2e;

import com.fasterxml.jackson.databind.JsonNode;
import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import javafx.scene.control.Label;
import model.CellState;
import model.Difficulty;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testfx.util.WaitForAsyncUtils;
import support.RealAppTestBase;
import ui.CellView;
import ui.UiIds;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

/** End-to-end tests on the real application.
 *
 * <p>Nothing is substituted: real {@code MinesweeperApp}, random bomb
 * placement, the JavaFX clock, a real mouse and a real JSON statistics
 * file (in a temporary directory). The board layout is random, so a game
 * may end in a win or a loss; the tests only assert what must hold for
 * <em>both</em> outcomes. Cells are opened in a shuffled order whose seed is
 * printed and can be replayed with {@code -De2e.seed=<seed>} (the bomb
 * layout itself is not seeded, so the seed fixes only the click order).
 */
@Epic("Game")
@Feature("End-to-End")
@Severity(SeverityLevel.CRITICAL)
@Tag("E2E")
class FullGameE2ETest extends RealAppTestBase {

    /** Difficulty used by all scenarios (smallest board, 8x8). */
    private static final Difficulty DIFFICULTY = Difficulty.EASY;

    /** Title of the result screen after a win. */
    private static final String WON_TITLE = "YOU WON!";

    /** Seed of the click order. */
    private final long seed = Long.getLong("e2e.seed", System.nanoTime());

    /** Random source for the click order. */
    private final Random random = new Random(seed);

    // Scenarios

    @TmsLink("REQ-040")
    @TmsLink("REQ-041")
    @TmsLink("REQ-045")
    @Test
    @Story("Statistics persistence")
    @DisplayName("Should save a played game and show it in statistics")
    @Description("Plays a full random game with real clicks and checks "
            + "that exactly one result is written to the statistics file "
            + "and displayed on the statistics screen.")
    void shouldSavePlayedGameAndShowItInStatistics() {

        Allure.step("Start an Easy game", () -> {
            startGame();
        });

        AtomicBoolean won = new AtomicBoolean();
        Allure.step("Open cells in random order until the result screen", () -> {
            won.set(playUntilResult());
        });

        Counts counts = fileCounts();
        Allure.step("Check that exactly one result is saved in the file", () -> {
            assertThat(counts.wins()).as("wins, seed=%d", seed)
                    .isEqualTo(won.get() ? 1 : 0);
            assertThat(counts.losses()).as("losses, seed=%d", seed)
                    .isEqualTo(won.get() ? 0 : 1);
        });

        Allure.step("Open the statistics screen from the result screen", () -> {
            openStatisticsFromResultScreen();
        });

        Allure.step("Check that the statistics screen shows the saved result", () -> {
            assertStatisticsScreenShows(counts);
        });
    }

    @TmsLink("REQ-048")
    @Test
    @Story("Statistics persistence")
    @DisplayName("Should keep statistics after the application restarts")
    @Description("Plays a game, restarts the application on the same "
            + "statistics file and checks that the result is loaded.")
    void shouldKeepStatisticsAfterRestart() {

        Allure.step("Start a game and play it to the result screen", () -> {
            startGame();
            playUntilResult();
        });

        Counts beforeRestart = fileCounts();
        Allure.step("Check that one result is saved before the restart", () -> {
            assertThat(beforeRestart.total()).isEqualTo(1);
        });

        Allure.step("Return to the menu and restart the application", () -> {
            returnToMenuFromResultScreen();
            restartApplication();
            awaitNode(UiIds.PLAY_BUTTON);
        });

        Allure.step("Open the statistics screen", () -> {
            clickUntil(
                    UiIds.STATISTICS_BUTTON,
                    () -> isPresent(UiIds.STATISTICS_VIEW)
            );
        });

        Allure.step("Check that the saved result is shown after the restart", () -> {
            assertStatisticsScreenShows(beforeRestart);
        });
    }

    @TmsLink("REQ-040")
    @TmsLink("REQ-041")
    @TmsLink("REQ-048")
    @Test
    @Story("Statistics persistence")
    @DisplayName("Should accumulate results across application sessions")
    @Description("Plays one game, restarts the application and plays "
            + "another; the file and the screen must show both games.")
    void shouldAccumulateResultsAcrossSessions() {

        Allure.step("Play the first game and return to the menu", () -> {
            startGame();
            playUntilResult();
            returnToMenuFromResultScreen();
        });

        Allure.step("Restart the application", () -> {
            restartApplication();
            awaitNode(UiIds.PLAY_BUTTON);
        });

        Allure.step("Play the second game", () -> {
            startGame();
            playUntilResult();
        });

        Counts counts = fileCounts();
        Allure.step("Check that both games are saved in the file", () -> {
            assertThat(counts.total()).as("games in file, seed=%d", seed)
                    .isEqualTo(2);
        });

        Allure.step("Open the statistics screen from the result screen", () -> {
            openStatisticsFromResultScreen();
        });

        Allure.step("Check that the statistics screen shows both games", () -> {
            assertStatisticsScreenShows(counts);
        });
    }

    @TmsLink("REQ-024")
    @TmsLink("REQ-029")
    @Test
    @Story("Game timer")
    @DisplayName("Should count real elapsed time")
    @Description("Makes the first move, waits for real seconds to pass "
            + "and checks that the result screen shows a non-zero time.")
    void shouldCountRealElapsedTime() {

        Allure.step("Start an Easy game", () -> {
            startGame();
        });

        List<int[]> order = shuffledCells();
        Allure.step("Make the first move", () -> {
            openFirstCell(order);
        });

        // Real time passes: the production JavaFX clock must tick.
        Allure.step("Wait for real seconds to pass", () -> {
            WaitForAsyncUtils.sleep(2200, TimeUnit.MILLISECONDS);
        });

        // A first click that already finished the game cannot show the timer.
        assumeFalse(isVisible(UiIds.RESULT_OVERLAY) || anyExploded());

        Allure.step("Open the remaining cells until the result screen", () -> {
            playRemainingCells(order);
            awaitResult();
        });

        Allure.step("Check that the result screen shows a non-zero time", () -> {
            String[] parts = label(UiIds.RESULT_TIME).getText().split(":");
            int seconds = Integer.parseInt(parts[0]) * 60
                    + Integer.parseInt(parts[1]);

            assertThat(seconds).as("elapsed seconds, seed=%d", seed)
                    .isGreaterThanOrEqualTo(1);
        });
    }

    // Steps

    /** Selects the difficulty and starts a new game with real clicks. */
    private void startGame() {
        click(UiIds.difficultyButton(DIFFICULTY));
        clickUntil(UiIds.PLAY_BUTTON, () -> isPresent(UiIds.GAME_SCREEN));
        awaitNode(UiIds.GAME_SCREEN);
        settle();
    }

    /** Opens cells in random order until the game ends.
     *
     * @return true if the game was won, false if it was lost
     */
    private boolean playUntilResult() {
        List<int[]> order = shuffledCells();

        openFirstCell(order);
        playRemainingCells(order);

        return awaitResult();
    }

    /** Opens the first cell of the order. The first click is always safe,
     * so a click that leaves the cell closed was missed and is retried.
     *
     * @param order click order
     */
    private void openFirstCell(List<int[]> order) {
        int x = order.get(0)[0];
        int y = order.get(0)[1];

        clickUntil(
                UiIds.cell(x, y),
                () -> cellAt(x, y).getCurrentCell().getState()
                        != CellState.CLOSED
        );
    }

    /** Clicks every closed cell in the given order until the game ends.
     *
     * <p>Opening every cell necessarily ends the game: either a mine
     * explodes, or all safe cells get opened. The first click is always
     * safe, so the game is never lost on the first move.
     *
     * @param order click order
     */
    private void playRemainingCells(List<int[]> order) {
        for (int[] c : order) {
            if (anyExploded()) {
                return;
            }

            CellView cell = cellAt(c[0], c[1]);

            if (cell.getCurrentCell().getState() == CellState.CLOSED) {
                clickOn(cell);
                WaitForAsyncUtils.waitForFxEvents();
            }
        }
    }

    /** Waits for the result overlay (shown after a short delay).
     *
     * @return true for a win, false for a loss
     */
    private boolean awaitResult() {
        awaitTrue("result overlay", () -> isVisible(UiIds.RESULT_OVERLAY));
        WaitForAsyncUtils.waitForFxEvents();

        String title = label(UiIds.RESULT_TITLE).getText();
        assertThat(title).isIn(WON_TITLE, "GAME OVER");

        return WON_TITLE.equals(title);
    }

    /** Goes from the result screen to the main menu. */
    private void returnToMenuFromResultScreen() {
        clickUntil(
                UiIds.RESULT_MENU_BUTTON,
                () -> isPresent(UiIds.PLAY_BUTTON)
        );
    }

    /** Goes from the result screen to the statistics screen. */
    private void openStatisticsFromResultScreen() {
        returnToMenuFromResultScreen();
        clickUntil(
                UiIds.STATISTICS_BUTTON,
                () -> isPresent(UiIds.STATISTICS_VIEW)
        );
    }

    // Assertions

    /** Checks the statistics screen against the given counts.
     *
     * @param expected counts expected for the played difficulty
     */
    private void assertStatisticsScreenShows(Counts expected) {
        assertThat(label(UiIds.statsWins(DIFFICULTY)).getText())
                .as("wins on screen, seed=%d", seed)
                .isEqualTo(String.valueOf(expected.wins()));
        assertThat(label(UiIds.statsLosses(DIFFICULTY)).getText())
                .as("losses on screen, seed=%d", seed)
                .isEqualTo(String.valueOf(expected.losses()));

        // Without a win there is no best time.
        if (expected.wins() == 0) {
            assertThat(label(UiIds.statsBestTime(DIFFICULTY)).getText())
                    .isEqualTo("—");
        }
    }

    // Helpers

    /** Wins and losses of the played difficulty as stored on disk.
     *
     * @param wins number of wins
     * @param losses number of losses
     */
    private record Counts(int wins, int losses) {
        int total() {
            return wins + losses;
        }
    }

    /** Reads the played difficulty's counters from the statistics file.
     *
     * @return counters stored on disk
     */
    private Counts fileCounts() {
        JsonNode root = readStatsFile();

        assertThat(root.path("version").asInt())
                .as("file format version")
                .isEqualTo(1);

        JsonNode entry = root.path("stats").path(DIFFICULTY.name());

        return new Counts(
                entry.path("wins").asInt(0),
                entry.path("losses").asInt(0)
        );
    }

    private List<int[]> shuffledCells() {
        int size = DIFFICULTY.getSize();
        List<int[]> cells = new ArrayList<>();

        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                cells.add(new int[] {x, y});
            }
        }

        Collections.shuffle(cells, random);

        System.out.println("E2E click-order seed = " + seed);

        return cells;
    }

    private CellView cellAt(int x, int y) {
        return lookup("#" + UiIds.cell(x, y)).queryAs(CellView.class);
    }

    private boolean anyExploded() {
        int size = DIFFICULTY.getSize();

        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                if (cellAt(x, y).getCurrentCell().getState()
                        == CellState.EXPLODED) {
                    return true;
                }
            }
        }

        return false;
    }

    private Label label(String id) {
        return lookup("#" + id).queryAs(Label.class);
    }
}
