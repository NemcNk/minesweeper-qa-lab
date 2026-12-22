package core;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import model.Coord;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;

import static core.TestBoards.at;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit tests for {@link BoardGeometry}.
 *
 * <p>Verifies board dimensions, coordinate generation,
 * neighbor calculation and safe area construction.*/
@Epic("Game")
@Feature("Core Engine")
@Severity(SeverityLevel.CRITICAL)
@Tag("Unit")
class BoardGeometryTest {

    private final BoardGeometry geometry = new BoardGeometry(5, 4);

    /** Verifies that board construction rejects non-positive dimensions.
     */
    @Test
    @Story("Board initialization")
    @DisplayName("Should reject non-positive board dimensions")
    @Description(
            "Verifies that constructing a board with zero columns "
                    + "or zero rows throws IllegalArgumentException."
    )
    void shouldRejectNonPositiveDimensions() {

        assertThatThrownBy(() -> new BoardGeometry(0, 3))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> new BoardGeometry(3, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    /** Verifies that every board cell is generated exactly once.
     */
    @Test
    @Story("Coordinate generation")
    @DisplayName("Should contain every board cell exactly once")
    @Description(
            "Verifies that the generated coordinate list contains "
                    + "exactly 20 unique coordinates for a 5x4 board."
    )
    void shouldContainEveryCellExactlyOnce() {

        assertThat(geometry.getAllCoords())
                .hasSize(20)
                .doesNotHaveDuplicates();
    }

    /** Verifies that the generated coordinate list cannot be modified.
     */
    @Test
    @Story("Coordinate generation")
    @DisplayName("Should return an unmodifiable coordinate list")
    @Description(
            "Verifies that attempting to modify the generated "
                    + "coordinate list throws UnsupportedOperationException."
    )
    void shouldReturnUnmodifiableCoordinateList() {

        assertThatThrownBy(() -> geometry.getAllCoords().add(at(0, 0)))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    /** Verifies coordinate boundary validation.*/
    @Test
    @Story("Coordinate validation")
    @DisplayName("Should accept only coordinates inside the board")
    @Description(
            "Verifies that coordinates on board boundaries are accepted, "
                    + "while coordinates outside the board and null "
                    + "are rejected."
    )
    void shouldAcceptOnlyCoordinatesInsideBoard() {

        assertThat(geometry.inRange(at(0, 0))).isTrue();
        assertThat(geometry.inRange(at(4, 3))).isTrue();

        assertThat(geometry.inRange(at(-1, 0))).isFalse();
        assertThat(geometry.inRange(at(0, -1))).isFalse();
        assertThat(geometry.inRange(at(5, 0))).isFalse();
        assertThat(geometry.inRange(at(0, 4))).isFalse();
        assertThat(geometry.inRange(null)).isFalse();
    }

    /** Verifies neighbor calculation for a corner cell.*/
    @TmsLink("REQ-007")
    @Test
    @Story("Neighbor calculation")
    @DisplayName("AC-1: Should return three neighbors for a corner cell")
    @Description(
            "Verifies that a corner cell has exactly three neighboring "
                    + "coordinates on a 5x4 board."
    )
    void shouldReturnThreeNeighborsForCorner() {

        assertThat(geometry.getCoordsAround(at(0, 0)))
                .containsExactlyInAnyOrder(at(1, 0), at(0, 1), at(1, 1));
    }

    /** Verifies neighbor calculation for an edge cell.*/
    @TmsLink("REQ-007")
    @Test
    @Story("Neighbor calculation")
    @DisplayName("AC-2: Should return five neighbors for an edge cell")
    @Description(
            "Verifies that a non-corner edge cell has exactly "
                    + "five neighboring coordinates."
    )
    void shouldReturnFiveNeighborsForEdge() {

        assertThat(geometry.getCoordsAround(at(2, 0))).hasSize(5);
    }

    /** Verifies neighbor calculation for a center cell.*/
    @TmsLink("REQ-007")
    @Test
    @Story("Neighbor calculation")
    @DisplayName("AC-3: Should return eight neighbors without the center cell")
    @Description(
            "Verifies that a center cell has exactly eight neighbors "
                    + "and is not included in its own neighbor list."
    )
    void shouldReturnEightNeighborsForCenterWithoutItself() {

        Coord centre = at(2, 2);

        assertThat(geometry.getCoordsAround(centre))
                .hasSize(8)
                .doesNotContain(centre);
    }

    /** Verifies behavior when requesting neighbors of an invalid cell.
     */
    @Test
    @Story("Neighbor calculation")
    @DisplayName("Should throw when requesting neighbors of an invalid cell")
    @Description(
            "Verifies that requesting neighbors for a coordinate outside "
                    + "the board or a null coordinate throws "
                    + "IndexOutOfBoundsException."
    )
    void shouldThrowForCellOutsideBoard() {

        assertThatThrownBy(() -> geometry.getCoordsAround(at(9, 9)))
                .isInstanceOf(IndexOutOfBoundsException.class);

        assertThatThrownBy(() -> geometry.getCoordsAround(null))
                .isInstanceOf(IndexOutOfBoundsException.class);
    }

    /** Verifies safe area construction for center and corner cells.
     */
    @TmsLink("REQ-010")
    @Test
    @Story("Safe area construction")
    @DisplayName("Should construct a safe area from a cell and its neighbors")
    @Description(
            "Verifies that the safe area contains the selected cell "
                    + "and its neighbors, with nine cells for a center "
                    + "coordinate and four cells for a corner coordinate."
    )
    void shouldConstructSafeAreaFromCellAndNeighbors() {

        assertThat(geometry.getSafeArea(at(2, 2))).hasSize(9);
        assertThat(geometry.getSafeArea(at(0, 0))).hasSize(4);
        assertThat(geometry.getSafeArea(at(0, 0))).contains(at(0, 0));
    }

    /** Verifies behavior when constructing a safe area for an invalid cell.
     */
    @Test
    @Story("Safe area construction")
    @DisplayName("Should throw when constructing a safe area outside the board")
    @Description(
            "Verifies that requesting a safe area for an out-of-board "
                    + "coordinate or a null coordinate throws "
                    + "IndexOutOfBoundsException."
    )
    void shouldThrowWhenConstructingSafeAreaOutsideBoard() {

        assertThatThrownBy(() -> geometry.getSafeArea(at(5, 0)))
                .isInstanceOf(IndexOutOfBoundsException.class);

        assertThatThrownBy(() -> geometry.getSafeArea(null))
                .isInstanceOf(IndexOutOfBoundsException.class);
    }
}

