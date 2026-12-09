package smoke;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import model.CellState;
import model.Difficulty;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;
import stats.DifficultyStats;
import stats.StatsRepository;
import ui.CellView;
import ui.GameScreen;
import ui.MainMenuView;
import ui.MinesweeperController;
import ui.UiIds;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Smoke tests for the Minesweeper gameplay.
 *
 * <p>Verifies that a new game can be started, the game board
 * and controls are displayed, and the player can interact
 * with the board while the game remains active.
 */
@Epic("Application")
@Feature("Smoke Testing")
@Severity(SeverityLevel.CRITICAL)
@Tag("Smoke")
class GamePlaySmokeTest extends ApplicationTest {

    /** Represents the primary application window. */
    private Stage stage;

    /** Represents the application controller. */
    private MinesweeperController controller;

    /** Represents the application root container. */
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

    /** Starts a new game using the specified difficulty.
     *
     * @param difficulty selected game difficulty
     */
    private void startNewGame(Difficulty difficulty) {

        assertThat(root.getChildren())
                .hasSize(1)
                .first()
                .isInstanceOf(MainMenuView.class);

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

        WaitForAsyncUtils.sleep(1200, TimeUnit.MILLISECONDS);
        WaitForAsyncUtils.waitForFxEvents();
    }

    /** Returns the currently displayed game screen.
     *
     * @return active game screen
     */
    private GameScreen getGameScreen() {

        assertThat(root.getChildren())
                .hasSize(1)
                .first()
                .isInstanceOf(GameScreen.class);

        return (GameScreen) root.getChildren().get(0);
    }

    /** Closes the active game session after each test.
     */
    @AfterEach
    void cleanup() {

        if (root != null
                && !root.getChildren().isEmpty()
                && root.getChildren().get(0) instanceof GameScreen) {

            Button backButton = lookup(
                    "#" + UiIds.BACK_BUTTON
            ).queryButton();

            interact(backButton::fire);

            WaitForAsyncUtils.waitForFxEvents();
        }
    }

    @Test
    @DisplayName("Should start a new game successfully")
    @Story("Gameplay")
    @Description(
            "Verifies that selecting a difficulty and starting "
                    + "a new game from the main menu displays "
                    + "the game screen successfully."
    )
    void shouldStartNewGameSuccessfully() {

        // Arrange
        Difficulty difficulty = Difficulty.EASY;

        // Act
        startNewGame(difficulty);

        // Assert
        GameScreen gameScreen = getGameScreen();

        assertThat(gameScreen)
                .isNotNull();

        assertThat(gameScreen.getId())
                .isEqualTo(UiIds.GAME_SCREEN);

        assertThat(stage.isShowing())
                .isTrue();
    }

    @Test
    @DisplayName("Should display game board and controls")
    @Story("Gameplay")
    @Description(
            "Verifies that starting a new game displays "
                    + "the game board, pause button and "
                    + "navigation controls."
    )
    void shouldDisplayGameBoardAndControls() {

        // Arrange
        startNewGame(Difficulty.EASY);

        // Act
        GameScreen gameScreen = getGameScreen();

        GridPane board = (GridPane) lookup(
                "#" + UiIds.BOARD
        ).query();

        Button pauseButton = lookup(
                "#" + UiIds.PAUSE_BUTTON
        ).queryButton();

        Button backButton = lookup(
                "#" + UiIds.BACK_BUTTON
        ).queryButton();

        // Assert
        assertThat(board)
                .isNotNull();

        assertThat(board.getChildren())
                .isNotEmpty();

        assertThat(gameScreen.getChildren())
                .isNotEmpty();

        assertThat(pauseButton)
                .isNotNull()
                .hasFieldOrPropertyWithValue("disabled", true);

        assertThat(backButton).isNotNull();

        assertThat(backButton.isDisabled())
                .isFalse();
    }

    @Test
    @DisplayName("Should open a cell and continue the game")
    @Story("Gameplay")
    @Description(
            "Verifies that clicking a cell opens it, enables "
                    + "the pause functionality and keeps "
                    + "the game screen active."
    )
    void shouldOpenCellAndContinueGame() {

        // Arrange
        startNewGame(Difficulty.EASY);

        CellView cell = (CellView) lookup(
                "#" + UiIds.cell(0, 0)
        ).query();

        // Act
        interact(() -> cell.fireEvent(new javafx.scene.input.MouseEvent(
                javafx.scene.input.MouseEvent.MOUSE_CLICKED,
                cell.getWidth() / 2,
                cell.getHeight() / 2,
                cell.localToScreen(
                        cell.getWidth() / 2,
                        cell.getHeight() / 2
                ).getX(),
                cell.localToScreen(
                        cell.getWidth() / 2,
                        cell.getHeight() / 2
                ).getY(),
                javafx.scene.input.MouseButton.PRIMARY,
                1,
                false,
                false,
                false,
                false,
                true,
                false,
                false,
                true,
                false,
                false,
                null
        )));

        WaitForAsyncUtils.waitForFxEvents();

        // Assert
        assertThat(cell.getCurrentCell().getState())
                .isEqualTo(CellState.OPENED);

        assertThat(getGameScreen())
                .isNotNull();

        assertThat(lookup(
                "#" + UiIds.PAUSE_BUTTON
        ).queryButton().isDisabled())
                .isFalse();
    }
}