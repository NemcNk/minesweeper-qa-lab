package core;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Issue;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import model.CellState;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static core.TestBoards.at;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit tests for {@link BoardState}.
 *
 * <p>Verifies cell state management, opening cells,
 * flag placement, bomb revelation and neighboring flag counting.
 */
@Epic("Game")
@Feature("Core Engine")
@Severity(SeverityLevel.CRITICAL)
@Tag("Unit")
class BoardStateTest {

    private final BoardGeometry geometry = new BoardGeometry(3, 3);

    /** Creates a board state with the specified bomb count.
     *
     * @param totalBombs total number of bombs
     * @return initialized board state
     */
    private BoardState state(int totalBombs) {
        return new BoardState(geometry, totalBombs);
    }

    // Start

    /** Verifies that a new board starts with all cells closed
     * and all counters set to zero.*/
    @TmsLink("REQ-008")
    @Test
    @Story("Board initialization")
    @DisplayName("Should start with all cells closed and zero counters")
    @Description(
            "Verifies that every cell is initially CLOSED "
                    + "and both flagged and opened safe cell counters are zero."
    )
    void shouldStartWithAllCellsClosedAndZeroCounters() {

        BoardState state = state(2);

        for (var coord : geometry.getAllCoords()) {
            assertThat(state.get(coord)).isEqualTo(CellState.CLOSED);
        }

        assertThat(state.getFlaggedCount()).isZero();
        assertThat(state.getOpenedSafeCount()).isZero();
    }

    /** Verifies that starting the board resets all cell states and counters.
     */
    @TmsLink("REQ-005")
    @Test
    @Story("Board initialization")
    @DisplayName("Should reset all cells and counters when restarted")
    @Description(
            "Verifies that restarting the board closes previously opened "
                    + "and flagged cells and resets all counters to zero."
    )
    void shouldResetEverythingWhenStartedAgain() {

        BoardState state = state(2);

        state.setOpened(at(0, 0));
        state.toggleFlag(at(1, 1));

        state.start();

        assertThat(state.get(at(0, 0))).isEqualTo(CellState.CLOSED);
        assertThat(state.get(at(1, 1))).isEqualTo(CellState.CLOSED);
        assertThat(state.getFlaggedCount()).isZero();
        assertThat(state.getOpenedSafeCount()).isZero();
    }

    /** Verifies that reading a cell outside the board throws an exception.
     */
    @Test
    @Story("Cell access")
    @DisplayName("Should throw when reading a cell outside the board")
    @Description(
            "Verifies that attempting to read a cell outside board "
                    + "boundaries throws IndexOutOfBoundsException."
    )
    void shouldThrowWhenReadingOutsideBoard() {

        BoardState state = state(1);

        assertThatThrownBy(() -> state.get(at(3, 3)))
                .isInstanceOf(IndexOutOfBoundsException.class);
    }

    // Opening

    /** Verifies that opening a closed cell updates its state and counter.
     */
    @TmsLink("REQ-011")
    @Test
    @Story("Cell opening")
    @DisplayName("Should open a closed cell and increment the safe cell counter")
    @Description(
            "Verifies that opening a closed cell changes its state "
                    + "to OPENED and increments the opened safe cell counter."
    )
    void shouldOpenClosedCellAndCountIt() {

        BoardState state = state(1);

        state.setOpened(at(0, 0));

        assertThat(state.get(at(0, 0))).isEqualTo(CellState.OPENED);
        assertThat(state.getOpenedSafeCount()).isEqualTo(1);
    }

    /** Verifies that opening the same cell multiple times counts it only once.
     */
    @TmsLink("REQ-011")
    @Test
    @Story("Cell opening")
    @DisplayName("Should count an opened cell only once")
    @Description(
            "Verifies that opening the same cell twice does not "
                    + "increment the opened safe cell counter more than once."
    )
    void shouldCountOpenedCellOnlyOnce() {

        BoardState state = state(1);

        state.setOpened(at(0, 0));
        state.setOpened(at(0, 0));

        assertThat(state.getOpenedSafeCount()).isEqualTo(1);
    }

    /** Verifies that a flagged cell cannot be opened.*/
    @TmsLink("REQ-016")
    @Test
    @Story("Cell opening")
    @DisplayName("Should not open a flagged cell")
    @Description(
            "Verifies that attempting to open a flagged cell "
                    + "does not change its state or increment the safe cell counter."
    )
    void shouldNotOpenFlaggedCell() {

        BoardState state = state(1);

        state.toggleFlag(at(0, 0));
        state.setOpened(at(0, 0));

        assertThat(state.get(at(0, 0))).isEqualTo(CellState.FLAGGED);
        assertThat(state.getOpenedSafeCount()).isZero();
    }

    // Flags

    /** Verifies that toggling a flag places and removes it.
     */
    @TmsLink("REQ-017")
    @TmsLink("REQ-018")
    @Test
    @Story("Flag management")
    @DisplayName("Should place and remove a flag")
    @Description(
            "Verifies that toggling a closed cell places a flag "
                    + "and increments the counter, while toggling it again "
                    + "removes the flag and resets the counter."
    )
    void shouldPlaceAndRemoveFlag() {

        BoardState state = state(2);

        state.toggleFlag(at(1, 1));

        assertThat(state.get(at(1, 1))).isEqualTo(CellState.FLAGGED);
        assertThat(state.getFlaggedCount()).isEqualTo(1);

        state.toggleFlag(at(1, 1));

        assertThat(state.get(at(1, 1))).isEqualTo(CellState.CLOSED);
        assertThat(state.getFlaggedCount()).isZero();
    }

    /** Verifies that the number of flags cannot exceed the bomb count.
     */
    @TmsLink("REQ-019")
    @Test
    @Story("Flag management")
    @DisplayName("Should not allow more flags than the bomb count")
    @Description(
            "Verifies that the number of placed flags cannot exceed "
                    + "the total number of bombs and additional cells "
                    + "remain closed."
    )
    void shouldNotExceedBombCountWhenPlacingFlags() {

        BoardState state = state(2);

        state.toggleFlag(at(0, 0));
        state.toggleFlag(at(1, 0));
        state.toggleFlag(at(2, 0));

        assertThat(state.getFlaggedCount()).isEqualTo(2);
        assertThat(state.get(at(2, 0))).isEqualTo(CellState.CLOSED);
    }

    /** Verifies that removing a flag frees the limit for another flag.
     */
    @TmsLink("REQ-018")
    @TmsLink("REQ-019")
    @Test
    @Story("Flag management")
    @DisplayName("Should allow another flag after removing an existing flag")
    @Description(
            "Verifies that removing a previously placed flag frees "
                    + "the available flag limit for another cell."
    )
    void shouldAllowAnotherFlagAfterRemovingExistingFlag() {

        BoardState state = state(1);

        state.toggleFlag(at(0, 0));
        state.toggleFlag(at(0, 0));
        state.toggleFlag(at(1, 0));

        assertThat(state.get(at(1, 0))).isEqualTo(CellState.FLAGGED);
    }

    /** Verifies that an opened cell cannot be flagged.*/
    @TmsLink("REQ-020")
    @Test
    @Story("Flag management")
    @DisplayName("Should not allow flagging an opened cell")
    @Description(
            "Verifies that attempting to flag an opened cell "
                    + "does not change its state or the flagged counter."
    )
    void shouldNotFlagOpenedCell() {

        BoardState state = state(2);

        state.setOpened(at(0, 0));
        state.toggleFlag(at(0, 0));

        assertThat(state.get(at(0, 0))).isEqualTo(CellState.OPENED);
        assertThat(state.getFlaggedCount()).isZero();
    }

    /** Verifies that flags cannot be placed when the board has no bombs.
     */
    @TmsLink("REQ-019")
    @Test
    @Story("Flag management")
    @DisplayName("Should not allow flags when there are no bombs")
    @Description(
            "Verifies that a board with zero bombs does not allow "
                    + "placing flags on its cells."
    )
    void shouldNotAllowFlagsWhenThereAreNoBombs() {

        BoardState state = state(0);

        state.toggleFlag(at(0, 0));

        assertThat(state.get(at(0, 0))).isEqualTo(CellState.CLOSED);
    }

    // Game over (reveal)

    /** Verifies that exploding a cell marks it as exploded
     * regardless of its previous state.*/
    @TmsLink("REQ-008")
    @TmsLink("REQ-031")
    @Test
    @Story("Bomb revelation")
    @DisplayName("Should mark a cell as exploded regardless of its previous state")
    @Description(
            "Verifies that setting a cell as exploded changes its state "
                    + "to EXPLODED."
    )
    void shouldMarkCellAsExplodedRegardlessOfPreviousState() {

        BoardState state = state(1);

        state.setExploded(at(0, 0));

        assertThat(state.get(at(0, 0))).isEqualTo(CellState.EXPLODED);
    }

    /** Verifies that opening a bomb does not increment the safe cell counter.
     */
    @TmsLink("REQ-011")
    @TmsLink("REQ-031")
    @Test
    @Story("Bomb revelation")
    @DisplayName("Should open a bomb without counting it as a safe cell")
    @Description(
            "Verifies that opening a bomb changes a closed cell "
                    + "to OPENED without incrementing the opened safe cell counter."
    )
    void shouldOpenBombWithoutCountingItAsSafe() {

        BoardState state = state(1);

        state.openBomb(at(0, 0));

        assertThat(state.get(at(0, 0))).isEqualTo(CellState.OPENED);
        assertThat(state.getOpenedSafeCount()).isZero();
    }

    /** Verifies that opening a bomb preserves an existing flag.
     */
    @TmsLink("REQ-008")
    @TmsLink("REQ-031")
    @Test
    @Story("Bomb revelation")
    @DisplayName("Should preserve a flag on an opened bomb")
    @Description(
            "Verifies that opening a bomb that already has a flag "
                    + "does not remove or change the flag."
    )
    void shouldPreserveFlagOnOpenedBomb() {

        BoardState state = state(1);

        state.toggleFlag(at(0, 0));
        state.openBomb(at(0, 0));

        assertThat(state.get(at(0, 0))).isEqualTo(CellState.FLAGGED);
    }

    /** Verifies that an incorrectly placed flag is marked as a wrong flag.
     */
    @TmsLink("REQ-008")
    @TmsLink("REQ-031")
    @Test
    @Story("Bomb revelation")
    @DisplayName("Should mark an incorrect flag as a wrong flag")
    @Description(
            "Verifies that marking an incorrectly placed flag "
                    + "changes its state to WRONG_FLAG."
    )
    void shouldMarkIncorrectFlagAsWrongFlag() {

        BoardState state = state(1);

        state.toggleFlag(at(0, 0));
        state.markWrongFlag(at(0, 0));

        assertThat(state.get(at(0, 0))).isEqualTo(CellState.WRONG_FLAG);
    }

    /** Regression test for BUG-001.
     *
     * <p>Verifies that marking a flag as wrong does not change
     * the flagged cell counter.*/
    @TmsLink("REQ-021")
    @Test
    @Tag("Regression")
    @Issue("BUG-001")
    @Story("Game completion")
    @DisplayName("Should not change the flag counter when marking a wrong flag")
    @Description(
            "Regression test for BUG-001. Verifies that changing "
                    + "a flagged cell to WRONG_FLAG preserves the flagged counter."
    )
    void shouldNotChangeFlagCounterWhenMarkingWrongFlag() {

        BoardState state = state(1);

        state.toggleFlag(at(0, 0));
        state.markWrongFlag(at(0, 0));

        assertThat(state.getFlaggedCount()).isEqualTo(1);
    }

    /** Verifies that cells without flags are not marked as wrong flags.
     */
    @TmsLink("REQ-008")
    @TmsLink("REQ-031")
    @Test
    @Story("Bomb revelation")
    @DisplayName("Should ignore cells without flags when marking wrong flags")
    @Description(
            "Verifies that attempting to mark a cell without a flag "
                    + "as a wrong flag leaves its state unchanged."
    )
    void shouldIgnoreCellsWithoutFlagsWhenMarkingWrongFlags() {

        BoardState state = state(1);

        state.markWrongFlag(at(0, 0));

        assertThat(state.get(at(0, 0))).isEqualTo(CellState.CLOSED);
    }

    // Neighbors

    /** Verifies that only flagged neighboring cells are counted,
     * excluding the cell itself.*/
    @TmsLink("REQ-014")
    @Test
    @Story("Neighbor flag counting")
    @DisplayName("Should count flagged neighbors without counting the cell itself")
    @Description(
            "Verifies that only flagged neighboring cells contribute "
                    + "to the count and that the current cell is excluded."
    )
    void shouldCountFlaggedNeighborsWithoutCountingCellItself() {

        BoardState state = state(8);

        state.toggleFlag(at(0, 0));
        state.toggleFlag(at(1, 0));
        state.toggleFlag(at(1, 1));      // the centre cell itself

        assertThat(state.getFlaggedBoxesAround(at(1, 1))).isEqualTo(2);
    }

    /** Verifies that opened and closed neighboring cells are not counted.
     */
    @TmsLink("REQ-014")
    @Test
    @Story("Neighbor flag counting")
    @DisplayName("Should not count opened or closed neighbors")
    @Description(
            "Verifies that opened and closed neighboring cells "
                    + "do not contribute to the flagged neighbor count."
    )
    void shouldNotCountOpenedOrClosedNeighbors() {

        BoardState state = state(8);

        state.setOpened(at(0, 0));

        assertThat(state.getFlaggedBoxesAround(at(1, 1))).isZero();
    }

    /** Verifies that corner cells count only their existing neighbors.
     */
    @TmsLink("REQ-014")
    @Test
    @Story("Neighbor flag counting")
    @DisplayName("Should count only existing neighbors of a corner cell")
    @Description(
            "Verifies that a corner cell counts its three neighboring "
                    + "flagged cells and ignores cells outside its neighborhood."
    )
    void shouldCountOnlyExistingNeighborsOfCornerCell() {

        BoardState state = state(8);

        state.toggleFlag(at(1, 0));
        state.toggleFlag(at(0, 1));
        state.toggleFlag(at(1, 1));
        state.toggleFlag(at(2, 2));   // not a neighbour of the corner (0,0)

        assertThat(state.getFlaggedBoxesAround(at(0, 0))).isEqualTo(3);
    }
}
