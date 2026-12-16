package smoke;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import model.CellState;
import model.Difficulty;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import support.RealAppTestBase;
import ui.CellView;
import ui.UiIds;

import static org.assertj.core.api.Assertions.assertThat;

/** Smoke test of the main player path on the real application.
 *
 * <p>Menu, new game, first move, back to the menu and the statistics
 * screen. Everything is real: random bombs, JavaFX clock, mouse clicks and
 * the statistics repository (on a temporary file). Detailed behaviour is
 * covered by the unit, UI and flow tests; this test only answers
 * "does the application work at all".
 */
@Epic("Game")
@Feature("Smoke Testing")
@Severity(SeverityLevel.CRITICAL)
@Tag("Smoke")
class CoreFlowSmokeTest extends RealAppTestBase {

    @Test
    @Story("Core flow")
    @DisplayName("Should play the first move and navigate between screens")
    @Description("Starts an Easy game with real clicks, opens a cell, "
            + "returns to the menu and opens the empty statistics screen.")
    void shouldNavigateThroughCoreFlow() {

        // Menu -> new game.
        assertThat(isPresent(UiIds.PLAY_BUTTON)).isTrue();

        click(UiIds.difficultyButton(Difficulty.EASY));
        clickUntil(UiIds.PLAY_BUTTON, () -> isPresent(UiIds.GAME_SCREEN));
        awaitNode(UiIds.GAME_SCREEN);
        settle();

        // The whole board is rendered.
        int size = Difficulty.EASY.getSize();
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                assertThat(isPresent(UiIds.cell(x, y)))
                        .as("cell %d-%d", x, y)
                        .isTrue();
            }
        }

        // Pause is unavailable until the first move.
        Button pause = lookup("#" + UiIds.PAUSE_BUTTON).queryButton();
        assertThat(pause.isDisabled()).isTrue();

        // First move: the first click is always safe.
        CellView first = lookup("#" + UiIds.cell(0, 0))
                .queryAs(CellView.class);

        clickUntil(
                UiIds.cell(0, 0),
                () -> first.getCurrentCell().getState() == CellState.OPENED
        );
        awaitTrue("pause becomes available", () -> !pause.isDisabled());

        // Game -> menu. An abandoned game is not recorded.
        clickUntil(UiIds.BACK_BUTTON, () -> isPresent(UiIds.PLAY_BUTTON));

        // Menu -> statistics.
        clickUntil(
                UiIds.STATISTICS_BUTTON,
                () -> isPresent(UiIds.STATISTICS_VIEW)
        );

        assertThat(label(UiIds.statsWins(Difficulty.EASY)).getText())
                .isEqualTo("0");
        assertThat(label(UiIds.statsLosses(Difficulty.EASY)).getText())
                .isEqualTo("0");

        // Statistics -> menu.
        clickUntil(
                UiIds.STATISTICS_BACK_BUTTON,
                () -> isPresent(UiIds.PLAY_BUTTON)
        );
    }

    private Label label(String id) {
        return lookup("#" + id).queryAs(Label.class);
    }
}
