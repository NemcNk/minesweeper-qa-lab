package ui;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.stage.Screen;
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
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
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

    /** Fixed screen large enough for every application window. */
    private static final Rectangle2D LARGE_SCREEN =
            new Rectangle2D(0, 0, 1920, 1080);

    /** Fixed screen smaller than the main menu and statistics windows. */
    private static final Rectangle2D SMALL_SCREEN =
            new Rectangle2D(0, 0, 400, 600);

    /** Height of the real screen, used to skip environment-bound checks. */
    private double realScreenHeight;

    /** Waits for the game screen to appear after the explosion animation. */
    private void waitForGameScreen() {

        WaitForAsyncUtils.sleep(1200, TimeUnit.MILLISECONDS);
        WaitForAsyncUtils.waitForFxEvents();
    }

    /** Replaces the controller with one that uses the given screen.
     *
     * @param area the fixed screen the controller must fit into
     */
    private void showWithScreen(Rectangle2D area) {

        interact(() -> {
            controller = new MinesweeperController(
                    stage,
                    stats,
                    () -> area
            );
            stage.getScene().setRoot(controller.createContent());
        });
    }

    /** Initializes the JavaFX stage and controller. */
    @Override
    public void start(Stage primaryStage) {

        stage = primaryStage;
        stats = mock(StatsRepository.class);

        for (Difficulty difficulty : Difficulty.values()) {
            org.mockito.Mockito.when(stats.get(difficulty))
                    .thenReturn(DifficultyStats.EMPTY);
        }

        realScreenHeight = Screen.getPrimary().getVisualBounds().getHeight();

        controller = new MinesweeperController(
                stage,
                stats,
                () -> LARGE_SCREEN
        );

        stage.setScene(
                new javafx.scene.Scene(controller.createContent())
        );

        stage.show();
    }

    @Test
    @DisplayName("Should create controller")
    @Story("Controller initialization")
    @Description(
            "Verifies that the controller is successfully initialized "
                    + "with a stage and statistics repository."
    )
    void createsController() {

        assertThat(controller).isNotNull();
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

    @Test
    @DisplayName("Should reject null screen area")
    @Story("Controller initialization")
    @Description(
            "Verifies that the controller rejects a null screen source."
    )
    void rejectsNullScreenArea() {

        assertThatNullPointerException()
                .isThrownBy(() ->
                        new MinesweeperController(stage, stats, null)
                );
    }

    @Test
    @DisplayName("Should create main application content")
    @Story("Main menu")
    @Description(
            "Verifies that createContent returns a non-null root "
                    + "container containing the main menu."
    )
    void createsMainContent() {

        AtomicReference<StackPane> contentReference =
                new AtomicReference<>();

        interact(() ->
                contentReference.set(controller.createContent())
        );

        assertThat(contentReference.get()).isNotNull();
        assertThat(contentReference.get().getChildren())
                .hasSize(1);
    }

    @Test
    @DisplayName("Should display main menu")
    @Story("Main menu")
    @Description(
            "Verifies that the main menu is displayed after "
                    + "creating the application content."
    )
    void displaysMainMenu() {

        AtomicReference<StackPane> contentReference =
                new AtomicReference<>();

        interact(() ->
                contentReference.set(controller.createContent())
        );

        assertThat(contentReference.get().getChildren())
                .hasSize(1);
    }

    @Test
    @DisplayName("Should configure initial window dimensions")
    @Story("Window configuration")
    @Description(
            "Verifies that the initial main menu sets "
                    + "the expected application window dimensions."
    )
    void configuresInitialWindowDimensions() {

        // The operating system may shrink a window that is taller than
        // the real screen (small CI displays), so this exact check is
        // meaningful only on a large enough screen.
        assumeTrue(
                realScreenHeight >= 850,
                "Real screen is smaller than the main menu window"
        );

        assertThat(stage.getWidth()).isEqualTo(420);
        assertThat(stage.getHeight()).isEqualTo(850);
    }

    @Test
    @DisplayName("Should fit main menu to a small screen")
    @Story("Window configuration")
    @Description(
            "Verifies that the main menu window is limited "
                    + "to the bounds of a screen smaller than the menu."
    )
    void fitsMainMenuToSmallScreen() {

        showWithScreen(SMALL_SCREEN);

        assertThat(stage.getWidth()).isEqualTo(SMALL_SCREEN.getWidth());
        assertThat(stage.getHeight()).isEqualTo(SMALL_SCREEN.getHeight());
    }

    @Test
    @DisplayName("Should fit statistics screen to a small screen")
    @Story("Window configuration")
    @Description(
            "Verifies that the statistics window is limited to the screen "
                    + "width while keeping its height when that fits."
    )
    void fitsStatisticsToSmallScreen() {

        showWithScreen(SMALL_SCREEN);

        Button statisticsButton = lookup(
                "#" + UiIds.STATISTICS_BUTTON
        ).queryButton();

        interact(statisticsButton::fire);

        assertThat(stage.getWidth()).isEqualTo(SMALL_SCREEN.getWidth());
        assertThat(stage.getHeight()).isEqualTo(420);
    }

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

    @Test
    @DisplayName("Should start game with selected difficulty")
    @Story("Game initialization")
    @Description(
            "Verifies that selecting a difficulty and activating "
                    + "the play button displays the game screen."
    )
    void startsGameWithSelectedDifficulty() {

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

    @Test
    @DisplayName("Should resize window after game screen rendering")
    @Story("Window configuration")
    @Description(
            "Verifies that the application window is resized "
                    + "after the game screen has been rendered."
    )
    void resizesWindowAfterGameScreenRendering() {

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

        assertThat(stage.getWidth())
                .isEqualTo(gameScreen.getContentWidth() + 40);

        assertThat(stage.getHeight())
                .isEqualTo(gameScreen.getContentHeight() + 60);
    }
}