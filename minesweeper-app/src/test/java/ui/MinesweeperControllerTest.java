package ui;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import javafx.stage.Screen;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import model.Difficulty;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;
import stats.DifficultyStats;
import stats.StatsRepository;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.mockito.Mockito.mock;

/** UI tests for {@link MinesweeperController}.
 *
 * <p>Verifies controller initialization, main menu creation,
 * window configuration and navigation between application screens.
 */
@Epic("Game")
@Feature("Application Controller")
@Severity(SeverityLevel.CRITICAL)
@Tag("UI")
class MinesweeperControllerTest extends ApplicationTest {

    /** Represents the primary application stage. */
    private Stage stage;

    /** Represents the statistics repository. */
    private StatsRepository stats;

    /** Represents the controller under test. */
    private MinesweeperController controller;

    /** Waits for the game screen to appear after the explosion animation. */
    private void waitForGameScreen() throws Exception {
        WaitForAsyncUtils.waitFor(
                5, TimeUnit.SECONDS,
                () -> !controller.getRoot().getChildren().isEmpty()
                        && controller.getRoot().getChildren().get(0)
                        instanceof GameScreen
        );
        WaitForAsyncUtils.waitForFxEvents();
    }

    @Override
    public void start(Stage primaryStage) {

        stage = primaryStage;
        stats = mock(StatsRepository.class);

        for (Difficulty difficulty : Difficulty.values()) {
            org.mockito.Mockito.when(stats.get(difficulty))
                    .thenReturn(DifficultyStats.EMPTY);
        }

        controller = new MinesweeperController(stage, stats);

        stage.setScene(
                new javafx.scene.Scene(controller.createContent())
        );

        stage.show();
    }

    @Test
    @DisplayName("Should reject null stage")
    @Story("Controller initialization")
    @Description(
            "Verifies that the controller rejects a null application stage."
    )
    void rejectsNullStage() {

        assertThatNullPointerException()
                .isThrownBy(() ->
                        new MinesweeperController(null, stats)
                );
    }

    @Test
    @DisplayName("Should reject null statistics repository")
    @Story("Controller initialization")
    @Description(
            "Verifies that the controller rejects a null statistics repository."
    )
    void rejectsNullStatisticsRepository() {

        assertThatNullPointerException()
                .isThrownBy(() ->
                        new MinesweeperController(stage, null)
                );
    }

    @TmsLink("REQ-054")
    @Test
    @DisplayName("Should display main menu")
    @Story("Main menu")
    @Description(
            "Verifies that the main menu is displayed after "
                    + "creating the application content."
    )
    void displaysMainMenu() {
        assertThat(lookup("#" + UiIds.PLAY_BUTTON).queryButton())
                .isNotNull();
        assertThat(lookup("#" + UiIds.STATISTICS_BUTTON).queryButton())
                .isNotNull();
    }

    @Test
    @DisplayName("Should configure initial window dimensions")
    @Story("Window configuration")
    @Description(
            "Verifies that the initial main menu sets "
                    + "the expected application window dimensions."
    )
    void configuresInitialWindowDimensions() {

        // the window never exceeds the screen: CI runners can have
        // a screen that is only 768 pixels high
        Rectangle2D area = Screen.getPrimary().getVisualBounds();

        assertThat(stage.getWidth())
                .isEqualTo(Math.min(420, area.getWidth()));
        assertThat(stage.getHeight())
                .isEqualTo(Math.min(850, area.getHeight()));
    }

    @TmsLink("REQ-044")
    @Test
    @DisplayName("Should display statistics screen")
    @Story("Statistics navigation")
    @Description(
            "Verifies that clicking the statistics button displays "
                    + "the statistics screen and resizes the application window."
    )
    void displaysStatisticsScreen() {

        Button statisticsButton = lookup(
                "#" + UiIds.STATISTICS_BUTTON
        ).queryButton();

        interact(statisticsButton::fire);

        assertThat(controller.getRoot().getChildren())
                .hasSize(1)
                .first()
                .isInstanceOf(StatisticsView.class);

        assertThat(stage.getWidth()).isEqualTo(520);
        assertThat(stage.getHeight()).isEqualTo(420);
    }

    @TmsLink("REQ-003")
    @Test
    @DisplayName("Should start game with selected difficulty")
    @Story("Game initialization")
    @Description(
            "Verifies that selecting a difficulty and activating "
                    + "the play button displays the game screen."
    )
    void startsGameWithSelectedDifficulty() throws Exception {

        Difficulty difficulty = Difficulty.values()[0];

        Button difficultyButton = lookup(
                "#" + UiIds.difficultyButton(difficulty)
        ).queryButton();

        Button playButton = lookup(
                "#" + UiIds.PLAY_BUTTON
        ).queryButton();

        interact(() -> {
            difficultyButton.fire();
            playButton.fire();
        });

        waitForGameScreen();

        assertThat(controller.getRoot().getChildren())
                .hasSize(1)
                .first()
                .isInstanceOf(GameScreen.class);
    }

    @TmsLink("REQ-057")
    @Test
    @DisplayName("Should resize window after game screen rendering")
    @Story("Window configuration")
    @Description(
            "Verifies that the application window is resized "
                    + "after the game screen has been rendered."
    )
    void resizesWindowAfterGameScreenRendering() throws Exception {

        Difficulty difficulty = Difficulty.values()[0];

        Button difficultyButton = lookup(
                "#" + UiIds.difficultyButton(difficulty)
        ).queryButton();

        Button playButton = lookup(
                "#" + UiIds.PLAY_BUTTON
        ).queryButton();

        interact(() -> {
            difficultyButton.fire();
            playButton.fire();
        });

        waitForGameScreen();

        GameScreen gameScreen = (GameScreen) controller.getRoot()
                .getChildren()
                .get(0);

        WaitForAsyncUtils.waitFor(
                5, TimeUnit.SECONDS,
                () -> stage.getWidth() == gameScreen.getContentWidth() + 40
                        && stage.getHeight()
                        == gameScreen.getContentHeight() + 60
        );

        assertThat(stage.getWidth())
                .isEqualTo(gameScreen.getContentWidth() + 40);

        assertThat(stage.getHeight())
                .isEqualTo(gameScreen.getContentHeight() + 60);
    }
}