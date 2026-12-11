package ui;

import java.util.Objects;

import javafx.application.Platform;
import javafx.geometry.Rectangle2D;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import model.Difficulty;
import session.GameSession;
import session.RandomGameFactory;
import stats.StatsRepository;

/** Controls navigation between the main menu, game screen,
 * and statistics screen.*/
public final class MinesweeperController {

    /** Root container used to display application screens. */
    private final StackPane root = new StackPane();

    /** Main application window. */
    private final Stage stage;

    /** Repository used to access game statistics. */
    private final StatsRepository stats;

    /** Source of the screen area the window must fit into. */
    private final ScreenArea screen;

    /** Creates a controller that sizes windows to the primary screen.
     * @param stage the main application window
     * @param stats the repository for game statistics.*/
    public MinesweeperController(Stage stage, StatsRepository stats) {
        this(stage, stats, new FxScreenArea());
    }

    /** Creates a controller for the Minesweeper application.
     * @param stage the main application window
     * @param stats the repository for game statistics
     * @param screen the source of the usable screen area.*/
    public MinesweeperController(
            Stage stage,
            StatsRepository stats,
            ScreenArea screen
    ) {
        this.stage = Objects.requireNonNull(stage);
        this.stats = Objects.requireNonNull(stats);
        this.screen = Objects.requireNonNull(screen);
    }

    /** Creates and returns the main application content.
     * @return the root container.*/
    public StackPane createContent() {
        showMenu();

        return root;
    }

    /** Returns the root container used to display application screens.
     *
     * @return the root container.
     */
    StackPane getRoot() {
        return root;
    }

    /** Displays the main menu.*/
    private void showMenu() {
        MainMenuView menu = new MainMenuView(
                this::startGame,
                this::showStatistics
        );

        root.getChildren().setAll(menu);

        resizeWindow(420, 850);
    }

    /** Starts a new game with the selected difficulty.
     * @param difficulty the selected game difficulty.*/
    private void startGame(Difficulty difficulty) {
        // The controller wires the session: random bombs, the real
        // statistics repository and a JavaFX clock.
        GameSession session = new GameSession(
                difficulty,
                new RandomGameFactory(),
                stats,
                new FxTicker()
        );

        GameScreen gameScreen = new GameScreen(
                difficulty,
                session,
                this::showMenu
        );

        root.getChildren().setAll(gameScreen);

        // Wait until the game screen has been rendered
        // before calculating its actual dimensions.
        Platform.runLater(() -> {
            double width = gameScreen.getContentWidth();
            double height = gameScreen.getContentHeight();

            resizeWindow(width + 40, height + 60);
        });
    }

    /** Displays the game statistics screen.*/
    private void showStatistics() {
        StatisticsView statistics = new StatisticsView(
                stats,
                this::showMenu
        );

        root.getChildren().setAll(statistics);

        resizeWindow(520, 420);
    }

    /** Resizes the application window so that it fits the screen,
     * and centers it.
     *
     * @param width the desired window width
     * @param height the desired window height.*/
    private void resizeWindow(double width, double height) {
        Rectangle2D area = screen.visibleBounds();

        stage.setWidth(Math.min(width, area.getWidth()));
        stage.setHeight(Math.min(height, area.getHeight()));

        stage.centerOnScreen();
    }
}
