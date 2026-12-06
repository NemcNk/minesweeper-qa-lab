package ui;

import io.qameta.allure.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import java.lang.reflect.Field;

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

    /** Reads a private field from the result overlay.
     *
     * @param name the field name
     * @return the current field value
     * @throws ReflectiveOperationException if the field cannot be accessed
     */
    private Object readField(String name)
            throws ReflectiveOperationException {

        Field field = ResultOverlay.class.getDeclaredField(name);
        field.setAccessible(true);

        return field.get(overlay);
    }


    @Test
    @DisplayName("Should stop trophy animation when hiding victory result")
    @Story("Animation cleanup")
    void stopsTrophyAnimationWhenHidingVictoryResult()
            throws Exception {

        interact(() -> {
            overlay.show(true, "Congratulations!", 60);
            overlay.hide();
        });

        assertThat(readField("trophy")).isNull();

        StackPane iconBox = (StackPane) readField("iconBox");

        assertThat(iconBox.getChildren()).isEmpty();
    }

    @Test
    @DisplayName("Should stop bomb delay when hiding defeat result")
    @Story("Animation cleanup")
    void stopsBombDelayWhenHidingDefeatResult()
            throws Exception {

        interact(() -> {
            overlay.show(false, "You hit a mine!", 60);
            overlay.hide();
        });

        assertThat(readField("bombDelay")).isNull();

        StackPane iconBox = (StackPane) readField("iconBox");

        assertThat(iconBox.getChildren()).isEmpty();
    }

    @Test
    @DisplayName("Should handle hiding overlay without active effects")
    @Story("Animation cleanup")
    void hidesOverlayWithoutActiveEffects() {

        interact(() -> {
            overlay.hide();
            overlay.hide();
        });

        assertThat(overlay.isVisible()).isFalse();
    }

    @Test
    @DisplayName("Should release trophy when replacing victory with defeat")
    @Story("Animation cleanup")
    void releasesTrophyWhenReplacingVictoryWithDefeat()
            throws Exception {

        interact(() -> {
            overlay.show(true, "Congratulations!", 60);
            overlay.show(false, "You hit a mine!", 90);
        });

        assertThat(readField("trophy")).isNull();
        assertThat(readField("bombDelay")).isNotNull();
    }

    @Test
    @DisplayName("Should release bomb delay when replacing defeat with victory")
    @Story("Animation cleanup")
    void releasesBombDelayWhenReplacingDefeatWithVictory()
            throws Exception {

        interact(() -> {
            overlay.show(false, "You hit a mine!", 60);
            overlay.show(true, "Congratulations!", 90);
        });

        assertThat(readField("bombDelay")).isNull();
        assertThat(readField("trophy")).isNotNull();
    }

    @Test
    @DisplayName("Should correctly switch result styles multiple times")
    @Story("Result presentation")
    void switchesResultStylesMultipleTimes() {

        interact(() -> {
            overlay.show(true, "Victory!", 60);
            overlay.show(false, "Defeat!", 90);
            overlay.show(true, "Victory again!", 120);
        });

        assertThat(overlay.getStyleClass())
                .contains("won")
                .doesNotContain("lost");
    }

    @Test
    @DisplayName("Should display result again after hiding overlay")
    @Story("Overlay visibility")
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

    @Test
    @DisplayName("Should format zero elapsed time")
    @Story("Result formatting")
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
    void initializesHiddenOverlay() {

        assertThat(overlay.isVisible()).isFalse();

        assertThat(overlay.getId())
                .isEqualTo(UiIds.RESULT_OVERLAY);

        assertThat(overlay.getStyleClass())
                .contains("result-overlay");
    }

    @Test
    @DisplayName("Should create bomb animation after defeat")
    @Story("Defeat presentation")
    void createsBombAnimationAfterDefeat()
            throws Exception {

        interact(() ->
                overlay.show(false, "You hit a mine!", 60)
        );

        StackPane iconBox = (StackPane) readField("iconBox");

        assertThat(iconBox.getChildren()).hasSize(1);

        assertThat(iconBox.getChildren().get(0))
                .isInstanceOf(BombIconAnimation.class);

        assertThat(readField("bombDelay")).isNotNull();
    }

    @Test
    @DisplayName("Should create trophy animation after victory")
    @Story("Victory presentation")
    void createsTrophyAnimationAfterVictory()
            throws Exception {

        interact(() ->
                overlay.show(true, "Congratulations!", 60)
        );

        StackPane iconBox = (StackPane) readField("iconBox");

        assertThat(iconBox.getChildren()).hasSize(1);

        assertThat(iconBox.getChildren().get(0))
                .isInstanceOf(TrophyIcon.class);

        assertThat(readField("trophy"))
                .isInstanceOf(TrophyIcon.class);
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
