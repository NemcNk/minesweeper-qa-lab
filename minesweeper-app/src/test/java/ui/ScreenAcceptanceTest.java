package ui;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import model.CellContent;
import model.CellSnapshot;
import model.CellState;
import model.Coord;
import model.Difficulty;
import stats.InMemoryStatsRepository;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Acceptance tests verifying that the application's screens meet
 * the specified user interface requirements.
 * Tests cover the visibility, layout, and correct presentation
 * of UI elements across different application screens.
 */
@Epic("Game")
@Feature("User interface")
@Story("Acceptance criteria")
@Severity(SeverityLevel.NORMAL)
@Tag("UI")
class ScreenAcceptanceTest extends ApplicationTest {

    /**
     * Coordinates of the seven segments used to read digits
     * from the seven-segment display.
     * Each array contains the X and Y coordinates of a representative
     * point within the corresponding segment.
     */
    private static final double[][] SEGMENTS = {
            {14, 4}, {25, 12}, {25, 29}, {14, 39}, {3, 29}, {3, 12}, {14, 21}
    };

    /**
     * Binary representations of decimal digits from 0 to 9
     * for a seven-segment display.
     * Each character indicates whether the corresponding segment
     * is illuminated ('1') or switched off ('0').
     * The order of segments matches the {@code SEGMENTS} array.
     */
    private static final String[] DIGITS = {
            "1111110", "0110000", "1101101", "1111001", "0110011",
            "1011011", "1011111", "1110000", "1111111", "1111011"
    };

    /**
     * Primary JavaFX application window used to display the application
     * scene and its graphical interface.
     */
    private Stage stage;

    /**
     * In-memory repository responsible for storing and providing
     * game statistics during the application session.
     */
    private InMemoryStatsRepository stats;

    /**
     * Controller responsible for managing the Minesweeper game interface,
     * handling user interactions, and coordinating application logic.
     */
    private MinesweeperController controller;

    /**
     * Initializes the JavaFX application, creates the game controller,
     * configures the application scene and stylesheet, and displays the main window.
     *
     * @param primaryStage primary application window
     */
    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        stats = new InMemoryStatsRepository();
        controller = new MinesweeperController(
                stage, stats, () -> new Rectangle2D(0, 0, 1920, 1080));
        stage.setScene(new Scene(controller.createContent()));
        stage.getScene().getStylesheets().add(
                getClass().getResource("/styles/application.css").toExternalForm());
        stage.show();
    }

    // Helpers

    /**
     * Finds and returns a button by its CSS identifier.
     *
     * @param id CSS identifier of the button
     * @return button matching the specified identifier
     */
    private Button button(String id) {
        return lookup("#" + id).queryButton();
    }

    /**
     * Finds a button by its identifier, simulates a click on it,
     * and waits for pending JavaFX events to be processed.
     *
     * @param id CSS identifier of the button to click
     */
    private void fire(String id) {
        Button button = button(id);
        interact(button::fire);
        WaitForAsyncUtils.waitForFxEvents();
    }

    /**
     * Checks whether a UI element with the specified CSS identifier
     * is present in the current scene.
     *
     * @param id CSS identifier of the element
     * @return {@code true} if the element is present, {@code false} otherwise
     */
    private boolean present(String id) {
        return lookup("#" + id).tryQuery().isPresent();
    }

    /**
     * Retrieves the text displayed by a label with the specified identifier.
     *
     * @param id CSS identifier of the label
     * @return text displayed by the label
     */
    private String text(String id) {
        return lookup("#" + id).queryAs(Label.class).getText();
    }

    /**
     * Starts a new game with the specified difficulty.
     * Selects the difficulty, presses the play button,
     * and waits until the game screen becomes available.
     *
     * @param difficulty difficulty level of the game
     * @throws TimeoutException if the game screen does not appear within 5 seconds
     */
    private void startGame(Difficulty difficulty) throws TimeoutException {
        fire(UiIds.difficultyButton(difficulty));
        fire(UiIds.PLAY_BUTTON);
        // look for the screen on the JavaFX thread: reading the scene graph
        // from another thread while a large board is added is not safe
        WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS, () -> {
            AtomicBoolean shown = new AtomicBoolean();
            interact(() -> shown.set(present(UiIds.GAME_SCREEN)));
            return shown.get();
        });
        WaitForAsyncUtils.waitForFxEvents();
    }

    /**
     * Finds and returns a cell view at the specified board coordinates.
     *
     * @param x horizontal coordinate of the cell
     * @param y vertical coordinate of the cell
     * @return cell view located at the specified coordinates
     */
    private CellView cell(int x, int y) {
        return lookup("#" + UiIds.cell(x, y)).queryAs(CellView.class);
    }

    /**
     * Simulates a mouse click on a cell at the specified board coordinates.
     *
     * @param x horizontal coordinate of the cell
     * @param y vertical coordinate of the cell
     * @param mouse mouse button used to perform the click
     */
    private void click(int x, int y, javafx.scene.input.MouseButton mouse) {
        CellView cell = cell(x, y);
        interact(() -> javafx.event.Event.fireEvent(cell,
                new javafx.scene.input.MouseEvent(
                        javafx.scene.input.MouseEvent.MOUSE_CLICKED,
                        0, 0, 0, 0, mouse, 1,
                        false, false, false, false,
                        false, false, false, false, false, true, null)));
    }

    /**
     * Simulates losing the current game by opening the first cell
     * and subsequently opening a cell containing a mine.
     *
     * @throws IllegalStateException if no mine is found on the game board
     */
    private void loseGame() {
        click(0, 0, javafx.scene.input.MouseButton.PRIMARY);
        for (Node node : lookup("#" + UiIds.BOARD)
                .queryAs(javafx.scene.layout.GridPane.class).getChildren()) {
            CellView view = (CellView) node;
            if (view.getCurrentCell().getContent() == CellContent.BOMB) {
                String[] parts = view.getId().split("-");
                click(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]),
                        javafx.scene.input.MouseButton.PRIMARY);
                return;
            }
        }
        throw new IllegalStateException("No mine on the board");
    }

    /**
     * Waits until the game result overlay becomes visible
     * and processes pending JavaFX events.
     *
     * @throws TimeoutException if the result overlay does not appear within 5 seconds
     */
    private void awaitResult() throws TimeoutException {
        WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS,
                () -> lookup("#" + UiIds.RESULT_OVERLAY).query().isVisible());
        WaitForAsyncUtils.waitForFxEvents();
    }

    /**
     * Captures a snapshot of the specified JavaFX node.
     *
     * @param node JavaFX node to capture
     * @return image containing the visual representation of the node
     */
    private WritableImage snapshot(Node node) {
        WritableImage[] image = new WritableImage[1];
        interact(() -> {
            image[0] = node.snapshot(null, null);
        });
        return image[0];
    }

    /**
     * Reads the number displayed on a seven-segment display
     * by analyzing the colors of its rendered pixels.
     * If the specified display represents time, inserts a colon
     * between the minutes and seconds.
     *
     * @param id CSS identifier of the canvas containing the display
     * @return string representation of the displayed number,
     *         including a colon for the time display
     */
    private String read(String id) {
        Canvas canvas = lookup("#" + id).queryAs(Canvas.class);
        PixelReader pixels = snapshot(canvas).getPixelReader();
        boolean colon = id.equals(UiIds.TIME_DISPLAY);
        int digits = (int) Math.round(
                (canvas.getWidth() * 1.5 - (colon ? 8 : 0)) / 30);
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < digits; i++) {
            double offset = i * 30 + (colon && i >= digits - 2 ? 8 : 0);
            StringBuilder lit = new StringBuilder();
            for (double[] segment : SEGMENTS) {
                Color color = pixels.getColor(
                        (int) ((offset + segment[0]) * 2.0 / 3.0),
                        (int) (segment[1] * canvas.getHeight() / 42.0));
                lit.append(color.getRed() > 0.6 ? '1' : '0');
            }
            result.append(List.of(DIGITS).indexOf(lit.toString()));
        }
        if (colon) {
            result.insert(result.length() - 2, ':');
        }
        return result.toString();
    }

    /**
     * Checks which face is drawn on the face button of the game screen.
     *
     * <p>The pixels are not compared for equality: on a HiDPI (Retina)
     * screen the canvas of a shown button is rendered at a higher scale
     * than the canvas of a detached reference button, so their edges
     * differ slightly. Instead, the button is compared with a reference of
     * every face, and the closest one has to be the expected face.
     *
     * @param expected face that should be shown
     * @return {@code true} if the expected face is the closest one
     */
    private boolean sameFace(FaceButton.Face expected) {
        FaceButton actual = lookup("#" + UiIds.FACE_BUTTON)
                .queryAs(FaceButton.class);
        // a new won or lost face "pops" for 140 ms
        WaitForAsyncUtils.sleep(500, TimeUnit.MILLISECONDS);
        WritableImage shown = snapshot(actual);

        Map<FaceButton.Face, Double> distances =
                new EnumMap<>(FaceButton.Face.class);
        for (FaceButton.Face face : FaceButton.Face.values()) {
            FaceButton[] reference = new FaceButton[1];
            interact(() -> {
                reference[0] = new FaceButton(() -> { });
                reference[0].setFace(face);
            });
            WaitForAsyncUtils.sleep(500, TimeUnit.MILLISECONDS);
            distances.put(face, distance(shown, snapshot(reference[0])));
        }
        return distances.entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .orElseThrow()
                .getKey() == expected;
    }

    /**
     * Sums the colour differences of two images pixel by pixel.
     *
     * @param first first image
     * @param second second image
     * @return zero for equal images, larger for more different ones
     */
    private static double distance(WritableImage first, WritableImage second) {
        double sum = 0;
        for (int x = 0; x < Math.min(first.getWidth(), second.getWidth()); x++) {
            for (int y = 0; y < Math.min(first.getHeight(), second.getHeight()); y++) {
                Color a = first.getPixelReader().getColor(x, y);
                Color b = second.getPixelReader().getColor(x, y);
                sum += Math.abs(a.getRed() - b.getRed())
                        + Math.abs(a.getGreen() - b.getGreen())
                        + Math.abs(a.getBlue() - b.getBlue());
            }
        }
        return sum;
    }

    /**
     * Verifies that the specified node is visible and entirely contained
     * within the bounds of the application window.
     * Uses AssertJ assertions to check the node's visibility
     * and its position relative to the scene dimensions.
     *
     * @param node JavaFX node whose position and visibility are checked
     */
    private void assertInsideWindow(Node node) {
        Bounds bounds = node.localToScene(node.getBoundsInLocal());
        assertThat(node.isVisible()).as(node.getId()).isTrue();
        assertThat(bounds.getMinX()).as(node.getId()).isGreaterThanOrEqualTo(0);
        assertThat(bounds.getMinY()).as(node.getId()).isGreaterThanOrEqualTo(0);
        assertThat(bounds.getMaxX()).as(node.getId())
                .isLessThanOrEqualTo(stage.getScene().getWidth());
        assertThat(bounds.getMaxY()).as(node.getId())
                .isLessThanOrEqualTo(stage.getScene().getHeight());
    }

    // Main menu and game screen

    @TmsLink("REQ-002")
    @Test
    @DisplayName("AC-1: no level is selected after the application starts")
    void noLevelSelectedAtStart() {
        for (Difficulty difficulty : Difficulty.values()) {
            assertThat(button(UiIds.difficultyButton(difficulty)).getStyleClass())
                    .doesNotContain("selected");
        }
    }

    @TmsLink("REQ-003")
    @TmsLink("REQ-038")
    @ParameterizedTest(name = "REQ-003 AC-1, AC-2, AC-3, AC-4, AC-5, REQ-038 AC-1: new game screen [{0}]")
    @DisplayName("REQ-003 AC-1, AC-2, AC-3, AC-4, AC-5, REQ-038 AC-1: new game screen")
    @EnumSource(Difficulty.class)
    void newGameScreen(Difficulty difficulty) throws TimeoutException {
        startGame(difficulty);
        String time = difficulty.getTimeMinutes() + ":00";

        for (int x = 0; x < difficulty.getSize(); x++) {
            for (int y = 0; y < difficulty.getSize(); y++) {
                assertThat(cell(x, y).getCurrentCell().getState())
                        .isEqualTo(CellState.CLOSED);
            }
        }
        assertThat(present(UiIds.cell(difficulty.getSize(), 0))).isFalse();
        assertThat(present(UiIds.cell(0, difficulty.getSize()))).isFalse();
        assertThat(Integer.parseInt(read(UiIds.MINES_DISPLAY)))
                .isEqualTo(difficulty.getMines());
        assertThat(read(UiIds.TIME_DISPLAY)).isEqualTo(time);
        WaitForAsyncUtils.sleep(1200, TimeUnit.MILLISECONDS);
        assertThat(read(UiIds.TIME_DISPLAY)).isEqualTo(time);
        assertThat(sameFace(FaceButton.Face.PLAYING)).isTrue();
    }

    @TmsLink("REQ-055")
    @TmsLink("REQ-057")
    @ParameterizedTest(name = "REQ-055 AC-1, REQ-057 AC-2: all elements fit the window [{0}]")
    @DisplayName("REQ-055 AC-1, REQ-057 AC-2: all elements fit the window")
    @EnumSource(Difficulty.class)
    void allElementsFit(Difficulty difficulty) throws TimeoutException {
        startGame(difficulty);

        for (String id : List.of(UiIds.MINES_DISPLAY, UiIds.FACE_BUTTON,
                UiIds.TIME_DISPLAY, UiIds.BOARD, UiIds.BACK_BUTTON,
                UiIds.PAUSE_BUTTON)) {
            assertInsideWindow(lookup("#" + id).query());
        }
        assertInsideWindow(cell(0, 0));
        assertInsideWindow(cell(difficulty.getSize() - 1, difficulty.getSize() - 1));
    }

    @TmsLink("REQ-022")
    @Test
    @DisplayName("AC-1, AC-2: TIME shows 10:00 on Easy and two-digit seconds")
    void timeFormat() throws TimeoutException {
        startGame(Difficulty.EASY);
        assertThat(read(UiIds.TIME_DISPLAY)).isEqualTo("10:00");

        click(0, 0, javafx.scene.input.MouseButton.PRIMARY);
        WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS,
                () -> !read(UiIds.TIME_DISPLAY).equals("10:00")
                        || lookup("#" + UiIds.RESULT_OVERLAY).query().isVisible());

        assertThat(read(UiIds.TIME_DISPLAY)).matches("\\d+:\\d{2}");
    }

    @TmsLink("REQ-022")
    @Test
    @DisplayName("AC-1: TIME shows 150:00 on God")
    void timeOnGod() throws TimeoutException {
        startGame(Difficulty.GOD);

        assertThat(read(UiIds.TIME_DISPLAY)).isEqualTo("150:00");
    }

    @TmsLink("REQ-027")
    @Test
    @DisplayName("AC-2: the pause overlay covers the whole board")
    void overlayCoversBoard() throws TimeoutException {
        startGame(Difficulty.EASY);
        click(0, 0, javafx.scene.input.MouseButton.PRIMARY);

        fire(UiIds.PAUSE_BUTTON);

        Node overlay = lookup("#" + UiIds.PAUSE_OVERLAY).query();
        Node board = lookup("#" + UiIds.BOARD).query();
        Bounds cover = overlay.localToScene(overlay.getLayoutBounds());
        Bounds covered = board.localToScene(board.getLayoutBounds());
        assertThat(overlay.isVisible()).isTrue();
        assertThat(cover.getMinX()).isLessThanOrEqualTo(covered.getMinX());
        assertThat(cover.getMinY()).isLessThanOrEqualTo(covered.getMinY());
        assertThat(cover.getMaxX()).isGreaterThanOrEqualTo(covered.getMaxX());
        assertThat(cover.getMaxY()).isGreaterThanOrEqualTo(covered.getMaxY());
    }

    @TmsLink("REQ-005")
    @Test
    @DisplayName("AC-3: restart clears the pause, hides the overlays and shows the playing face")
    void restartClearsOverlays() throws TimeoutException {
        startGame(Difficulty.EASY);
        click(0, 0, javafx.scene.input.MouseButton.PRIMARY);
        if (!button(UiIds.PAUSE_BUTTON).isDisabled()) {
            fire(UiIds.PAUSE_BUTTON);
            clickFace();
            assertThat(lookup("#" + UiIds.PAUSE_OVERLAY).query().isVisible()).isFalse();
            click(0, 0, javafx.scene.input.MouseButton.PRIMARY);
        }
        loseGame();
        awaitResult();

        clickFace();

        assertThat(lookup("#" + UiIds.RESULT_OVERLAY).query().isVisible()).isFalse();
        assertThat(lookup("#" + UiIds.PAUSE_OVERLAY).query().isVisible()).isFalse();
        assertThat(button(UiIds.PAUSE_BUTTON).getText()).contains("Pause");
        assertThat(sameFace(FaceButton.Face.PLAYING)).isTrue();
    }

    /**
     * Simulates a left mouse click on the Face button.
     * <p>
     * Locates the UI element using its {@link UiIds#FACE_BUTTON} identifier,
     * fires a {@link javafx.scene.input.MouseEvent#MOUSE_CLICKED} event
     * on it, and waits for all pending JavaFX events to be processed.
     * </p>
     */
    private void clickFace() {
        Node face = lookup("#" + UiIds.FACE_BUTTON).query();
        interact(() -> javafx.event.Event.fireEvent(face,
                new javafx.scene.input.MouseEvent(
                        javafx.scene.input.MouseEvent.MOUSE_CLICKED,
                        0, 0, 0, 0, javafx.scene.input.MouseButton.PRIMARY, 1,
                        false, false, false, false,
                        true, false, false, false, false, true, null)));
        WaitForAsyncUtils.waitForFxEvents();
    }

    // End of a game

    @TmsLink("REQ-033")
    @TmsLink("REQ-038")
    @Test
    @DisplayName("REQ-033 AC-3, REQ-038 AC-2, AC-3: after a loss only restart and menu work")
    void afterLossOnlyRestartAndMenu() throws TimeoutException {
        startGame(Difficulty.EASY);
        loseGame();
        assertThat(sameFace(FaceButton.Face.LOST)).isTrue();

        assertThat(button(UiIds.PAUSE_BUTTON).isDisabled()).isTrue();
        assertThat(button(UiIds.BACK_BUTTON).isDisabled()).isFalse();
        clickFace();

        assertThat(sameFace(FaceButton.Face.PLAYING)).isTrue();
    }

    @TmsLink("REQ-038")
    @Test
    @DisplayName("AC-2: the won face is shown after a win")
    void wonFace() throws TimeoutException {
        startGame(Difficulty.EASY);
        click(0, 0, javafx.scene.input.MouseButton.PRIMARY);
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                if (cell(x, y).getCurrentCell().getContent() != CellContent.BOMB) {
                    click(x, y, javafx.scene.input.MouseButton.PRIMARY);
                }
            }
        }

        assertThat(sameFace(FaceButton.Face.WON)).isTrue();
    }

    @TmsLink("REQ-035")
    @TmsLink("REQ-036")
    @Test
    @DisplayName("REQ-035 AC-3, REQ-036 AC-1: the result appears after 1 s with the elapsed time")
    void resultDelayAndTime() throws TimeoutException {
        startGame(Difficulty.EASY);
        click(0, 0, javafx.scene.input.MouseButton.PRIMARY);
        WaitForAsyncUtils.sleep(2200, TimeUnit.MILLISECONDS);
        long finished = System.nanoTime();
        loseGame();
        String[] left = read(UiIds.TIME_DISPLAY).split(":");
        int elapsed = 600 - Integer.parseInt(left[0]) * 60 - Integer.parseInt(left[1]);

        awaitResult();

        long delay = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - finished);
        assertThat(delay).isBetween(500L, 1500L);
        assertThat(elapsed).isPositive();
        assertThat(text(UiIds.RESULT_TIME))
                .isEqualTo(String.format("%02d:%02d", elapsed / 60, elapsed % 60));
    }

    // Navigation

    @TmsLink("REQ-006")
    @TmsLink("REQ-037")
    @Test
    @DisplayName("REQ-006 AC-1, REQ-037 AC-2: «Main Menu» on the result screen opens the menu")
    void mainMenuFromResult() throws TimeoutException {
        startGame(Difficulty.EASY);
        loseGame();
        awaitResult();

        fire(UiIds.RESULT_MENU_BUTTON);

        assertThat(present(UiIds.PLAY_BUTTON)).isTrue();
        assertThat(present(UiIds.GAME_SCREEN)).isFalse();
    }

    @TmsLink("REQ-006")
    @Test
    @DisplayName("AC-1, AC-3, AC-4: «Back to menu» leaves the game unrecorded and another can start")
    void backToMenuAndStartAgain() throws TimeoutException {
        startGame(Difficulty.EASY);
        click(0, 0, javafx.scene.input.MouseButton.PRIMARY);

        fire(UiIds.BACK_BUTTON);

        assertThat(present(UiIds.PLAY_BUTTON)).isTrue();
        assertThat(stats.get(Difficulty.EASY).losses()).isZero();
        startGame(Difficulty.MEDIUM);
        assertThat(present(UiIds.cell(11, 11))).isTrue();
    }

    // Statistics

    @TmsLink("REQ-044")
    @Test
    @DisplayName("AC-2: «Back to menu» on the statistics screen returns to the main menu")
    void statisticsBackToMenu() {
        fire(UiIds.STATISTICS_BUTTON);

        fire(UiIds.STATISTICS_BACK_BUTTON);

        assertThat(present(UiIds.PLAY_BUTTON)).isTrue();
    }

    @TmsLink("REQ-045")
    @Test
    @DisplayName("AC-1: the table has five level rows without any games")
    void fiveRowsWithoutGames() {
        fire(UiIds.STATISTICS_BUTTON);

        for (Difficulty difficulty : Difficulty.values()) {
            assertThat(text(UiIds.statsWins(difficulty))).isEqualTo("0");
        }
        assertThat(lookup(".statistics-cell").queryAll()).hasSize(4 * 6);
    }

    @TmsLink("REQ-046")
    @Test
    @DisplayName("AC-1, AC-2, AC-3: the reset dialog asks first and Cancel is the default")
    void resetDialog() {
        stats.recordLoss(Difficulty.EASY);
        AtomicBoolean answer = new AtomicBoolean(true);
        AtomicBoolean answered = new AtomicBoolean();
        Platform.runLater(() -> {
            answer.set(StatisticsView.askToConfirmReset());
            answered.set(true);
        });
        WaitForAsyncUtils.waitForFxEvents();

        DialogPane dialog = lookup(".dialog-pane").queryAs(DialogPane.class);
        List<Button> buttons = new ArrayList<>(dialog.getButtonTypes().stream()
                .map(type -> (Button) dialog.lookupButton(type)).toList());

        assertThat(dialog.getHeaderText()).isEqualTo("Reset all statistics?");
        assertThat(dialog.getContentText()).isEqualTo(
                "All wins, losses and best times will be deleted. This cannot be undone.");
        assertThat(buttons).extracting(Button::getText)
                .containsExactlyInAnyOrder("Reset", "Cancel");
        assertThat(buttons).filteredOn(Button::isDefaultButton)
                .extracting(Button::getText).containsExactly("Cancel");
        assertThat(answered).isFalse();
        assertThat(stats.get(Difficulty.EASY).losses()).isEqualTo(1);

        Button cancel = buttons.stream()
                .filter(b -> b.getText().equals("Cancel")).findFirst().orElseThrow();
        interact(cancel::fire);
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(answer).isFalse();
    }

    // Cells

    @TmsLink("REQ-056")
    @Test
    @DisplayName("AC-3: a closed cell does not show the mine inside")
    void closedMineIsHidden() {
        interact(() -> {
            CellView view = new CellView(36);
            view.setCell(new CellSnapshot(CellContent.BOMB, CellState.CLOSED));
            assertThat(view.getChildren()).isEmpty();
        });
    }
}
