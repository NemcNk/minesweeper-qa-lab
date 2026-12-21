package ui;

import io.qameta.allure.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;


import static org.assertj.core.api.Assertions.assertThat;

/** UI tests for the ResultOverlay component.
 *
 * <p>Verifies result presentation, overlay visibility,
 * elapsed time formatting and user interactions with
 * the result screen.</p>
 */
@Epic("Game")
@Feature("User Interface")
@Severity(SeverityLevel.CRITICAL)
@Tag("UI")
class ResultOverlayTest extends ApplicationTest {

    /** Indicates whether the play again action was executed. */
    private boolean playAgainCalled;

    /** Indicates whether the main menu action was executed. */
    private boolean mainMenuCalled;

    /** Represents the result overlay component under test. */
    private ResultOverlay overlay;

    /** Initializes the result overlay and displays it in the primary stage. */
    @Override
    public void start(javafx.stage.Stage stage) {

        overlay = new ResultOverlay(
                () -> playAgainCalled = true,
                () -> mainMenuCalled = true
        );

        stage.setScene(
                new javafx.scene.Scene(overlay)
        );

        stage.show();
    }

    @Test
    @DisplayName("Should handle hiding overlay without active effects")
    @Story("Animation cleanup")
    @Description(
            "Verifies that hiding the overlay multiple times "
                    + "does not cause errors and leaves it invisible."
    )
    void hidesOverlayWithoutActiveEffects() {

        interact(() -> {
            overlay.hide();
            overlay.hide();
        });

        assertThat(overlay.isVisible()).isFalse();
    }

    @Test
    @DisplayName("Should correctly switch result styles multiple times")
    @Story("Result presentation")
    @Description(
            "Verifies that the overlay correctly updates result styles "
                    + "and content when switching between victory "
                    + "and defeat states multiple times."
    )
    void switchesResultStylesMultipleTimes() {

        interact(() -> {
            overlay.show(true, "Victory!", 60);
            overlay.show(false, "Defeat!", 90);
            overlay.show(true, "Victory again!", 120);
        });

        assertThat(findLabel(UiIds.RESULT_TITLE).getText())
                .isEqualTo("YOU WON!");
        assertThat(findLabel(UiIds.RESULT_SUBTITLE).getText())
                .isEqualTo("Victory again!");
        assertThat(findLabel(UiIds.RESULT_TIME).getText())
                .isEqualTo("02:00");
    }

    @Test
    @DisplayName("Should display result again after hiding overlay")
    @Story("Overlay visibility")
    @Description(
            "Verifies that the overlay can be displayed again "
                    + "after being hidden and correctly presents "
                    + "a new defeat result."
    )
    void displaysResultAgainAfterHiding() {

        interact(() -> {
            overlay.show(true, "Victory!", 60);
            overlay.hide();
            overlay.show(false, "Defeat!", 90);
        });

        assertThat(overlay.isVisible()).isTrue();

        assertThat(findLabel(UiIds.RESULT_TITLE).getText())
                .isEqualTo("GAME OVER");

        assertThat(findLabel(UiIds.RESULT_SUBTITLE).getText())
                .isEqualTo("Defeat!");
    }

    @TmsLink("REQ-036")
    @Test
    @DisplayName("Should format zero elapsed time")
    @Story("Result formatting")
    @Description(
            "Verifies that zero elapsed seconds are correctly "
                    + "formatted as 00:00."
    )
    void formatsZeroElapsedTime() {

        interact(() ->
                overlay.show(true, "Victory!", 0)
        );

        assertThat(findLabel(UiIds.RESULT_TIME).getText())
                .isEqualTo("00:00");
    }

    @Test
    @DisplayName("Should initialize hidden result overlay")
    @Story("Overlay initialization")
    @Description(
            "Verifies that the result overlay is initially hidden "
                    + "and has the expected UI identifier."
    )
    void initializesHiddenOverlay() {

        assertThat(overlay.isVisible()).isFalse();

        assertThat(overlay.getId())
                .isEqualTo(UiIds.RESULT_OVERLAY);
    }

    @TmsLink("REQ-035")
    @Test
    @DisplayName("Should display victory result")
    @Story("Victory presentation")
    @Description(
            "Verifies that the victory screen displays the correct "
                    + "title, subtitle, elapsed time and visibility state."
    )
    void displaysVictoryResult() {

        interact(() ->
                overlay.show(true, "Congratulations!", 125)
        );

        assertThat(findLabel(UiIds.RESULT_TITLE).getText())
                .isEqualTo("YOU WON!");

        assertThat(findLabel(UiIds.RESULT_SUBTITLE).getText())
                .isEqualTo("Congratulations!");

        assertThat(findLabel(UiIds.RESULT_TIME).getText())
                .isEqualTo("02:05");

        assertThat(overlay.isVisible()).isTrue();
    }

    @TmsLink("REQ-035")
    @Test
    @DisplayName("Should display defeat result")
    @Story("Defeat presentation")
    @Description(
            "Verifies that the defeat screen displays the correct "
                    + "title, subtitle, elapsed time and visibility state."
    )
    void displaysDefeatResult() {

        interact(() ->
                overlay.show(false, "You hit a mine!", 75)
        );

        assertThat(findLabel(UiIds.RESULT_TITLE).getText())
                .isEqualTo("GAME OVER");

        assertThat(findLabel(UiIds.RESULT_SUBTITLE).getText())
                .isEqualTo("You hit a mine!");

        assertThat(findLabel(UiIds.RESULT_TIME).getText())
                .isEqualTo("01:15");

        assertThat(overlay.isVisible()).isTrue();
    }

    @TmsLink("REQ-036")
    @Test
    @DisplayName("Should format elapsed time with leading zeros")
    @Story("Result formatting")
    @Description(
            "Verifies that elapsed time values smaller than one minute "
                    + "are formatted with leading zeros."
    )
    void formatsElapsedTime() {

        interact(() ->
                overlay.show(true, "Congratulations!", 5)
        );

        assertThat(findLabel(UiIds.RESULT_TIME).getText())
                .isEqualTo("00:05");
    }

    @TmsLink("REQ-037")
    @Test
    @DisplayName("Should display play again button after victory")
    @Story("Victory presentation")
    @Description(
            "Verifies that the primary action button displays "
                    + "the correct Play Again text after a victory."
    )
    void displaysPlayAgainButton() {

        interact(() ->
                overlay.show(true, "Congratulations!", 60)
        );

        assertThat(findButton(UiIds.RESULT_PRIMARY_BUTTON).getText())
                .isEqualTo("Play Again");
    }

    @TmsLink("REQ-037")
    @Test
    @DisplayName("Should display try again button after defeat")
    @Story("Defeat presentation")
    @Description(
            "Verifies that the primary action button displays "
                    + "the correct Try Again text after a defeat."
    )
    void displaysTryAgainButton() {

        interact(() ->
                overlay.show(false, "Time's up!", 60)
        );

        assertThat(findButton(UiIds.RESULT_PRIMARY_BUTTON).getText())
                .isEqualTo("Try Again");
    }

    @TmsLink("REQ-005")
    @TmsLink("REQ-037")
    @Test
    @DisplayName("Should execute play again action")
    @Story("Result interaction")
    @Description(
            "Verifies that clicking the primary button after victory "
                    + "successfully executes the play again callback."
    )
    void executesPlayAgainAction() {

        interact(() -> {
            overlay.show(true, "Congratulations!", 60);

            findButton(UiIds.RESULT_PRIMARY_BUTTON).fire();
        });

        assertThat(playAgainCalled).isTrue();
    }

    @TmsLink("REQ-006")
    @TmsLink("REQ-037")
    @Test
    @DisplayName("Should execute main menu action")
    @Story("Result interaction")
    @Description(
            "Verifies that clicking the main menu button "
                    + "successfully executes the corresponding callback."
    )
    void executesMainMenuAction() {

        interact(() -> {
            overlay.show(false, "You hit a mine!", 60);

            findButton(UiIds.RESULT_MENU_BUTTON).fire();
        });

        assertThat(mainMenuCalled).isTrue();
    }

    @Test
    @DisplayName("Should hide result overlay")
    @Story("Overlay visibility")
    @Description(
            "Verifies that the result overlay becomes invisible "
                    + "after the hide method is called."
    )
    void hidesOverlay() {

        interact(() -> {
            overlay.show(true, "Congratulations!", 60);
            overlay.hide();
        });

        assertThat(overlay.isVisible()).isFalse();
    }

    @TmsLink("REQ-035")
    @Test
    @DisplayName("Should replace victory result with defeat result")
    @Story("Result presentation")
    @Description(
            "Verifies that displaying a defeat result replaces "
                    + "the previously displayed victory title and subtitle."
    )
    void replacesVictoryWithDefeat() {

        interact(() -> {
            overlay.show(true, "Congratulations!", 60);
            overlay.show(false, "You hit a mine!", 90);
        });

        assertThat(findLabel(UiIds.RESULT_TITLE).getText())
                .isEqualTo("GAME OVER");

        assertThat(findLabel(UiIds.RESULT_SUBTITLE).getText())
                .isEqualTo("You hit a mine!");
    }

    /** Finds and returns a label by its UI identifier.
     *
     * @param id the identifier of the label to locate
     * @return the matching Label component
     */
    private Label findLabel(String id) {

        return lookup("#" + id).queryAs(Label.class);
    }

    /** Finds and returns a button by its UI identifier.
     *
     * @param id the identifier of the button to locate
     * @return the matching Button component
     */
    private Button findButton(String id) {

        return lookup("#" + id).queryButton();
    }
}
