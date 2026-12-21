package flow;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import model.Difficulty;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import stats.InMemoryStatsRepository;
import stats.StatsRepository;
import ui.StatisticsView;
import ui.UiIds;

import static org.assertj.core.api.Assertions.assertThat;

/** Flow tests for statistics display and reset operations.
 *
 * <p>Verifies that actual game statistics are displayed correctly,
 * reset operations clear stored data and the interface reflects
 * the updated repository state.
 */
@Epic("Game")
@Feature("UI Flows")
@Severity(SeverityLevel.CRITICAL)
@Tag("Integration")
class StatisticsResetFlowTest extends ApplicationTest {

    /** Repository containing the statistics used by the tests. */
    private StatsRepository stats;

    /** Statistics screen displayed during the tests. */
    private StatisticsView view;

    /** Indicates whether the callback for returning to the menu was invoked. */
    private boolean backCalled;

    /** Initializes the statistics repository and JavaFX screen.
     *
     * <p>Creates predefined statistics for every difficulty level
     * and displays the statistics view on the provided stage.
     *
     * @param stage JavaFX stage used to display the statistics screen
     */
    @Override
    public void start(Stage stage) {

        // Replace with the actual repository implementation.
        stats = new InMemoryStatsRepository();

        stats.recordWin(Difficulty.EASY, 125);
        stats.recordWin(Difficulty.EASY, 90);
        stats.recordLoss(Difficulty.EASY);

        stats.recordWin(Difficulty.MEDIUM, 180);
        stats.recordLoss(Difficulty.MEDIUM);

        stats.recordLoss(Difficulty.HARD);

        view = createView();

        stage.setScene(new Scene(view));
        stage.show();
    }

    /** Creates the statistics view with the configured repository,
     * navigation callback and automatic reset confirmation.
     *
     * @return initialized statistics view
     */
    private StatisticsView createView() {

        return new StatisticsView(
                stats,
                () -> backCalled = true,
                () -> true
        );
    }

    /** Finds a statistics label using its JavaFX identifier.
     *
     * @param id identifier of the requested label
     * @return label matching the specified identifier
     */
    private Label findLabel(String id) {
        return lookup("#" + id).queryAs(Label.class);
    }

    /** Finds a button using its JavaFX identifier.
     *
     * @param id identifier of the requested button
     * @return button matching the specified identifier
     */
    private Button findButton(String id) {
        return lookup("#" + id).queryButton();
    }

    /** Verifies that statistics from completed games
     * are displayed correctly for every difficulty.
     *
     * <p>Checks the number of victories, defeats and the best
     * completion time for EASY, MEDIUM and HARD difficulties.
     */
    @TmsLink("REQ-040")
    @TmsLink("REQ-045")
    @Test
    @Story("Statistics display")
    @DisplayName("Should display statistics from completed games")
    @Description(
            "Verifies that wins, losses and the best completion "
                    + "time recorded in the repository are displayed "
                    + "correctly for each difficulty."
    )
    void displaysStatisticsFromCompletedGames() {

        assertThat(findLabel(
                UiIds.statsWins(Difficulty.EASY)
        ).getText()).isEqualTo("2");

        assertThat(findLabel(
                UiIds.statsLosses(Difficulty.EASY)
        ).getText()).isEqualTo("1");

        assertThat(findLabel(
                UiIds.statsBestTime(Difficulty.EASY)
        ).getText()).isEqualTo("1:30");

        assertThat(findLabel(
                UiIds.statsWins(Difficulty.MEDIUM)
        ).getText()).isEqualTo("1");

        assertThat(findLabel(
                UiIds.statsLosses(Difficulty.MEDIUM)
        ).getText()).isEqualTo("1");

        assertThat(findLabel(
                UiIds.statsBestTime(Difficulty.MEDIUM)
        ).getText()).isEqualTo("3:00");

        assertThat(findLabel(
                UiIds.statsWins(Difficulty.HARD)
        ).getText()).isEqualTo("0");

        assertThat(findLabel(
                UiIds.statsLosses(Difficulty.HARD)
        ).getText()).isEqualTo("1");

        assertThat(findLabel(
                UiIds.statsBestTime(Difficulty.HARD)
        ).getText()).isEqualTo("—");
    }

    /** Verifies that confirming a statistics reset
     * clears all stored statistics.
     *
     * <p>Activates the reset button and checks that wins,
     * losses and best completion times are removed
     * from the repository for every difficulty.
     */
    @TmsLink("REQ-047")
    @Test
    @Story("Statistics reset")
    @DisplayName("Should clear statistics for all difficulties")
    @Description(
            "Verifies that confirming a statistics reset removes "
                    + "all recorded wins, losses and best completion times."
    )
    void clearsStatisticsForAllDifficulties() {

        interact(() ->
                findButton(UiIds.STATISTICS_RESET_BUTTON).fire()
        );

        for (Difficulty difficulty : Difficulty.values()) {

            assertThat(stats.get(difficulty).wins()).isZero();

            assertThat(stats.get(difficulty).losses()).isZero();

            assertThat(stats.get(difficulty).bestTimeSeconds())
                    .isEmpty();
        }
    }

    /** Verifies that the statistics table is refreshed
     * immediately after resetting the repository.
     *
     * <p>Checks that every difficulty displays zero victories,
     * zero defeats and an em dash instead of the unavailable
     * best completion time.
     */
    @TmsLink("REQ-045")
    @TmsLink("REQ-047")
    @Test
    @Story("Statistics interface update")
    @DisplayName("Should refresh statistics table after reset")
    @Description(
            "Verifies that the statistics table displays zero wins, "
                    + "zero losses and unavailable best times "
                    + "after the repository has been reset."
    )
    void refreshesStatisticsTableAfterReset() {

        interact(() ->
                findButton(UiIds.STATISTICS_RESET_BUTTON).fire()
        );

        for (Difficulty difficulty : Difficulty.values()) {

            assertThat(findLabel(
                    UiIds.statsWins(difficulty)
            ).getText()).isEqualTo("0");

            assertThat(findLabel(
                    UiIds.statsLosses(difficulty)
            ).getText()).isEqualTo("0");

            assertThat(findLabel(
                    UiIds.statsBestTime(difficulty)
            ).getText()).isEqualTo("—");
        }
    }

    /** Verifies that the player can return to the main menu
     * using the navigation button on the statistics screen.
     *
     * <p>Activates the back button and checks that
     * the corresponding navigation callback is invoked.
     */
    @TmsLink("REQ-044")
    @Test
    @Story("Statistics navigation")
    @DisplayName("Should return to main menu from statistics")
    @Description(
            "Verifies that activating the back button "
                    + "requests navigation to the main menu."
    )
    void returnsToMainMenuFromStatistics() {

        interact(() ->
                findButton(UiIds.STATISTICS_BACK_BUTTON).fire()
        );

        assertThat(backCalled).isTrue();
    }
}
