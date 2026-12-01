package ui;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import static org.assertj.core.api.Assertions.assertThat;

/** UI tests for ResultOverlay.
 */
@Epic("Game")
@Feature("User Interface")
@Severity(SeverityLevel.CRITICAL)
@Tag("UI")
class ResultOverlayTest extends ApplicationTest {

    private boolean playAgainCalled;

    private boolean mainMenuCalled;

    private ResultOverlay overlay;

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
    @DisplayName("Should initialize hidden result overlay")
    @Story("Overlay initialization")
    void initializesHiddenOverlay() {

        assertThat(overlay.isVisible()).isFalse();

        assertThat(overlay.getId())
                .isEqualTo(UiIds.RESULT_OVERLAY);

        assertThat(overlay.getStyleClass())
                .contains("result-overlay");
    }

    @Test
    @DisplayName("Should display victory result")
    @Story("Victory presentation")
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

        assertThat(overlay.getStyleClass())
                .contains("won")
                .doesNotContain("lost");
    }

    @Test
    @DisplayName("Should display defeat result")
    @Story("Defeat presentation")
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

        assertThat(overlay.getStyleClass())
                .contains("lost")
                .doesNotContain("won");
    }

    @Test
    @DisplayName("Should format elapsed time with leading zeros")
    @Story("Result formatting")
    void formatsElapsedTime() {

        interact(() ->
                overlay.show(true, "Congratulations!", 5)
        );

        assertThat(findLabel(UiIds.RESULT_TIME).getText())
                .isEqualTo("00:05");
    }

    @Test
    @DisplayName("Should display play again button after victory")
    @Story("Victory presentation")
    void displaysPlayAgainButton() {

        interact(() ->
                overlay.show(true, "Congratulations!", 60)
        );

        assertThat(findButton(UiIds.RESULT_PRIMARY_BUTTON).getText())
                .isEqualTo("Play Again");
    }

    @Test
    @DisplayName("Should display try again button after defeat")
    @Story("Defeat presentation")
    void displaysTryAgainButton() {

        interact(() ->
                overlay.show(false, "Time's up!", 60)
        );

        assertThat(findButton(UiIds.RESULT_PRIMARY_BUTTON).getText())
                .isEqualTo("Try Again");
    }

    @Test
    @DisplayName("Should execute play again action")
    @Story("Result interaction")
    void executesPlayAgainAction() {

        interact(() -> {
            overlay.show(true, "Congratulations!", 60);

            findButton(UiIds.RESULT_PRIMARY_BUTTON).fire();
        });

        assertThat(playAgainCalled).isTrue();
    }

    @Test
    @DisplayName("Should execute main menu action")
    @Story("Result interaction")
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
    void hidesOverlay() {

        interact(() -> {
            overlay.show(true, "Congratulations!", 60);
            overlay.hide();
        });

        assertThat(overlay.isVisible()).isFalse();
    }

    @Test
    @DisplayName("Should replace victory result with defeat result")
    @Story("Result presentation")
    void replacesVictoryWithDefeat() {

        interact(() -> {
            overlay.show(true, "Congratulations!", 60);
            overlay.show(false, "You hit a mine!", 90);
        });

        assertThat(findLabel(UiIds.RESULT_TITLE).getText())
                .isEqualTo("GAME OVER");

        assertThat(findLabel(UiIds.RESULT_SUBTITLE).getText())
                .isEqualTo("You hit a mine!");

        assertThat(overlay.getStyleClass())
                .contains("lost")
                .doesNotContain("won");
    }

    private Label findLabel(String id) {
        return lookup("#" + id).queryAs(Label.class);
    }

    private Button findButton(String id) {
        return lookup("#" + id).queryButton();
    }
}
