package smoke;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import model.Difficulty;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;
import stats.DifficultyStats;
import stats.StatsRepository;
import ui.GameScreen;
import ui.MainMenuView;
import ui.MinesweeperController;
import ui.StatisticsView;
import ui.UiIds;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Smoke tests for the main application navigation.
 *
 * <p>Verifies that the application can navigate between
 * its main screens using the actual user interface.
 */
@Epic("Application")
@Feature("Smoke Testing")
@Severity(SeverityLevel.CRITICAL)
@Tag("Smoke")
class MainMenuSmokeTest extends ApplicationTest {

    /** Primary JavaFX stage used to display the application window. */
    private Stage stage;

    /** Controller responsible for managing application screens and navigation. */
    private MinesweeperController controller;

    /** Root container holding the currently displayed application screen. */
    private StackPane root;

    /** Initializes the application with an isolated
     * statistics repository.
     *
     * @param primaryStage primary application stage
     */
    @Override
    public void start(Stage primaryStage) {

        stage = primaryStage;

        StatsRepository stats = mock(StatsRepository.class);

        for (Difficulty difficulty : Difficulty.values()) {
            when(stats.get(difficulty))
                    .thenReturn(DifficultyStats.EMPTY);
        }

        controller = new MinesweeperController(stage, stats);

        root = controller.createContent();

        stage.setScene(new Scene(root));
        stage.show();
    }

    /** Waits until the main menu becomes visible.
     */
    private void waitForMainMenu() {

        org.testfx.util.WaitForAsyncUtils.waitForFxEvents();

        WaitForAsyncUtils.waitForFxEvents();
    }

    @Test
    @DisplayName("Should complete main application navigation")
    @Story("Main application navigation")
    @Description(
            "Verifies the complete navigation flow between "
                    + "the main menu, game screen and statistics screen."
    )
    void completesMainApplicationNavigation() {

        // 1. Verify the initial application screen.
        assertThat(root.getChildren())
                .hasSize(1)
                .first()
                .isInstanceOf(MainMenuView.class);

        // 2. Select a difficulty and start a new game.
        Difficulty difficulty = Difficulty.EASY;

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

        // 3. Wait for the menu animation and screen transition.
        WaitForAsyncUtils.sleep(1200, TimeUnit.MILLISECONDS);
        WaitForAsyncUtils.waitForFxEvents();

        assertThat(root.getChildren())
                .hasSize(1)
                .first()
                .isInstanceOf(GameScreen.class);

        // 4. Return to the main menu.
        Button backButton = lookup(
                "#" + UiIds.BACK_BUTTON
        ).queryButton();

        interact(backButton::fire);

        waitForMainMenu();

        assertThat(root.getChildren())
                .hasSize(1)
                .first()
                .isInstanceOf(MainMenuView.class);

        // 5. Open the statistics screen.
        Button statisticsButton = lookup(
                "#" + UiIds.STATISTICS_BUTTON
        ).queryButton();

        interact(statisticsButton::fire);

        assertThat(root.getChildren())
                .hasSize(1)
                .first()
                .isInstanceOf(StatisticsView.class);

        // 6. Return from statistics to the main menu.
        Button statisticsBackButton = lookup(
                "#" + UiIds.STATISTICS_BACK_BUTTON
        ).queryButton();

        interact(statisticsBackButton::fire);

        waitForMainMenu();

        assertThat(root.getChildren())
                .hasSize(1)
                .first()
                .isInstanceOf(MainMenuView.class);
    }
}

