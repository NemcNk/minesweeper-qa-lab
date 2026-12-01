package ui;

import core.BoardReader;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import javafx.event.Event;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import model.CellContent;
import model.CellSnapshot;
import model.CellState;
import model.Coord;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** UI tests for {@link BoardView}.
 *
 * <p>Verifies board initialization, grid configuration,
 * cell positioning, board dimensions, mouse event handling
 * and synchronization between the underlying board data
 * and visual cell representations.
 */
@Epic("Game")
@Feature("User Interface")
@Severity(SeverityLevel.CRITICAL)
@Tag("UI")
class BoardViewTest extends ApplicationTest {

    /** Defines the number of board columns. */
    private static final int COLUMNS = 4;

    /** Defines the number of board rows. */
    private static final int ROWS = 3;

    /** Defines the size of each cell in pixels. */
    private static final int CELL_SIZE = 40;

    /** Defines the spacing between adjacent cells in pixels. */
    private static final int GAP = 2;

    /** Provides access to the underlying board data. */
    private BoardReader board;

    /** Represents the visual game board under test. */
    private BoardView boardView;

    /** Initializes the JavaFX stage and creates the board view. */
    @Override
    public void start(javafx.stage.Stage stage) {

        board = mock(BoardReader.class);

        when(board.getColumns()).thenReturn(COLUMNS);
        when(board.getRows()).thenReturn(ROWS);

        when(board.getCell(any(Coord.class)))
                .thenReturn(closedCell());

        boardView = new BoardView(
                board,
                CELL_SIZE,
                (coord, event) -> {
                }
        );

        stage.setScene(
                new javafx.scene.Scene(boardView.getNode())
        );

        stage.show();
    }

    @Test
    @DisplayName("Should create grid with all board cells")
    @Story("Board initialization")
    @Description(
            "Verifies that the board grid contains exactly "
                    + "one visual cell for every board coordinate."
    )
    void createsGridWithAllCells() {

        GridPane grid = boardView.getNode();

        assertThat(grid).isNotNull();
        assertThat(grid.getChildren())
                .hasSize(COLUMNS * ROWS);
    }

    @Test
    @DisplayName("Should assign board identifier")
    @Story("Board initialization")
    @Description(
            "Verifies that the created GridPane receives "
                    + "the identifier defined by UiIds.BOARD."
    )
    void assignsBoardId() {

        assertThat(boardView.getNode().getId())
                .isEqualTo(UiIds.BOARD);
    }

    @Test
    @DisplayName("Should assign identifiers to all cells")
    @Story("Board initialization")
    @Description(
            "Verifies that every visual cell receives an identifier "
                    + "corresponding to its column and row coordinates."
    )
    void assignsCellIds() {

        GridPane grid = boardView.getNode();

        for (int y = 0; y < ROWS; y++) {
            for (int x = 0; x < COLUMNS; x++) {

                String expectedId = UiIds.cell(x, y);

                assertThat(grid.getChildren())
                        .anySatisfy(node ->
                                assertThat(node.getId())
                                        .isEqualTo(expectedId)
                        );
            }
        }
    }

    @Test
    @DisplayName("Should configure grid spacing")
    @Story("Board initialization")
    @Description(
            "Verifies that the GridPane uses the expected "
                    + "horizontal and vertical spacing between cells."
    )
    void configuresGridSpacing() {

        GridPane grid = boardView.getNode();

        assertThat(grid.getHgap()).isEqualTo(GAP);
        assertThat(grid.getVgap()).isEqualTo(GAP);
    }

    @Test
    @DisplayName("Should configure grid alignment")
    @Story("Board initialization")
    @Description(
            "Verifies that the GridPane aligns its contents "
                    + "to the center."
    )
    void configuresGridAlignment() {

        assertThat(boardView.getNode().getAlignment())
                .isEqualTo(Pos.CENTER);
    }

    @Test
    @DisplayName("Should calculate board width including gaps")
    @Story("Board dimensions")
    @Description(
            "Verifies that the total board width includes "
                    + "the width of all cells and horizontal gaps."
    )
    void calculatesBoardWidth() {

        double expectedWidth =
                COLUMNS * CELL_SIZE + (COLUMNS - 1) * GAP;

        assertThat(boardView.getBoardWidth())
                .isEqualTo(expectedWidth);
    }

    @Test
    @DisplayName("Should calculate board height including gaps")
    @Story("Board dimensions")
    @Description(
            "Verifies that the total board height includes "
                    + "the height of all cells and vertical gaps."
    )
    void calculatesBoardHeight() {

        double expectedHeight =
                ROWS * CELL_SIZE + (ROWS - 1) * GAP;

        assertThat(boardView.getBoardHeight())
                .isEqualTo(expectedHeight);
    }

    @Test
    @DisplayName("Should place cells at their corresponding coordinates")
    @Story("Board initialization")
    @Description(
            "Verifies that every visual cell is placed in the "
                    + "GridPane column and row matching its board coordinates."
    )
    void placesCellsAtCorrectCoordinates() {

        GridPane grid = boardView.getNode();

        for (Node node : grid.getChildren()) {

            Integer column = GridPane.getColumnIndex(node);
            Integer row = GridPane.getRowIndex(node);

            assertThat(column).isNotNull();
            assertThat(row).isNotNull();

            assertThat(column).isBetween(0, COLUMNS - 1);
            assertThat(row).isBetween(0, ROWS - 1);

            assertThat(node.getId())
                    .isEqualTo(UiIds.cell(column, row));
        }
    }

    @Test
    @DisplayName("Should forward cell click events to handler")
    @Story("Cell interaction")
    @Description(
            "Verifies that clicking a visual cell forwards "
                    + "its coordinates and the original mouse event "
                    + "to the supplied click handler."
    )
    void forwardsClickEvents() {

        AtomicReference<Coord> clickedCoord =
                new AtomicReference<>();

        AtomicReference<MouseEvent> receivedEvent =
                new AtomicReference<>();

        interact(() -> {

            BoardView view = new BoardView(
                    board,
                    CELL_SIZE,
                    (coord, event) -> {
                        clickedCoord.set(coord);
                        receivedEvent.set(event);
                    }
            );

            Node cell = findCell(view, 2, 1);

            MouseEvent event = new MouseEvent(
                    MouseEvent.MOUSE_CLICKED,
                    10, 10,
                    10, 10,
                    MouseButton.PRIMARY,
                    1,
                    false, false, false, false,
                    true, false, false,
                    false, false, false,
                    null
            );

            Event.fireEvent(cell, event);
        });

        assertThat(clickedCoord.get())
                .isEqualTo(new Coord(2, 1));

        assertThat(receivedEvent.get())
                .isNotNull();
    }

    @Test
    @DisplayName("Should read all cell snapshots during initialization")
    @Story("Board synchronization")
    @Description(
            "Verifies that the board requests the current state "
                    + "of every cell when the BoardView is initialized."
    )
    void readsAllCellsDuringInitialization() {

        verify(board, times(COLUMNS * ROWS))
                .getCell(any(Coord.class));
    }

    @Test
    @DisplayName("Should initialize all cells with board snapshots")
    @Story("Board synchronization")
    @Description(
            "Verifies that every visual cell stores the snapshot "
                    + "provided by the underlying board."
    )
    void initializesCellsWithBoardSnapshots() {

        for (Node node : boardView.getNode().getChildren()) {

            CellView cell = (CellView) node;

            assertThat(cell.getCurrentCell())
                    .isEqualTo(closedCell());
        }
    }

    @Test
    @DisplayName("Should preserve unchanged cell snapshots")
    @Story("Board synchronization")
    @Description(
            "Verifies that cells with unchanged snapshots "
                    + "retain their current visual state after an update."
    )
    void preservesUnchangedCells() {

        CellView cell = findCellView(boardView, 1, 1);

        CellSnapshot original = cell.getCurrentCell();

        boardView.update();

        assertThat(cell.getCurrentCell())
                .isSameAs(original);
    }

    @Test
    @DisplayName("Should detect changes in cell content")
    @Story("Board synchronization")
    @Description(
            "Verifies that changing cell content while preserving "
                    + "its state causes the corresponding visual cell "
                    + "to receive the new snapshot."
    )
    void detectsContentChanges() {

        CellSnapshot changedCell = new CellSnapshot(
                CellContent.BOMB,
                CellState.CLOSED
        );

        interact(() -> {
            when(board.getCell(new Coord(0, 0)))
                    .thenReturn(changedCell);

            boardView.update();
        });

        CellView cell = findCellView(boardView, 0, 0);

        assertThat(cell.getCurrentCell())
                .isEqualTo(changedCell);
    }

    @Test
    @DisplayName("Should detect changes in cell state")
    @Story("Board synchronization")
    @Description(
            "Verifies that changing cell state while preserving "
                    + "its content causes the corresponding visual cell "
                    + "to receive the new snapshot."
    )
    void detectsStateChanges() {

        CellSnapshot changedCell = new CellSnapshot(
                CellContent.ZERO,
                CellState.FLAGGED
        );

        interact(() -> {
            when(board.getCell(new Coord(0, 0)))
                    .thenReturn(changedCell);

            boardView.update();
        });

        CellView cell = findCellView(boardView, 0, 0);

        assertThat(cell.getCurrentCell())
                .isEqualTo(changedCell);

        assertThat(cell.getStyleClass())
                .contains("closed");
    }

    @Test
    @DisplayName("Should preserve grid structure after update")
    @Story("Board synchronization")
    @Description(
            "Verifies that updating cell snapshots does not "
                    + "change the number or identifiers of visual cells."
    )
    void preservesGridAfterUpdate() {

        GridPane grid = boardView.getNode();

        int initialCellCount = grid.getChildren().size();

        boardView.update();

        assertThat(grid.getChildren())
                .hasSize(initialCellCount);

        assertThat(grid.getChildren())
                .allSatisfy(node ->
                        assertThat(node.getId()).isNotNull()
                );
    }

    /** Creates a closed empty cell snapshot.
     *
     * @return a snapshot representing a closed empty cell
     */
    private CellSnapshot closedCell() {

        return new CellSnapshot(
                CellContent.ZERO,
                CellState.CLOSED
        );
    }

    /** Finds a visual cell by its board coordinates.
     *
     * @param view the board view
     * @param column the cell column
     * @param row the cell row
     * @return the matching cell node
     */
    private Node findCell(
            BoardView view,
            int column,
            int row
    ) {

        return view.getNode().getChildren()
                .stream()
                .filter(node ->
                        UiIds.cell(column, row).equals(node.getId()))
                .findFirst()
                .orElseThrow();
    }

    /** Finds a CellView by its board coordinates.
     *
     * @param view the board view
     * @param column the cell column
     * @param row the cell row
     * @return the matching cell view
     */
    private CellView findCellView(
            BoardView view,
            int column,
            int row
    ) {

        return (CellView) findCell(view, column, row);
    }
}

