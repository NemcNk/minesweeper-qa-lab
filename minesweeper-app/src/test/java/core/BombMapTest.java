package core;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;

import model.CellContent;
import model.Coord;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static core.TestBoards.at;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit tests for {@link BombMap}.
 *
 * <p>Verifies bomb map generation, bomb placement validation,
 * neighboring bomb counters and map reset behavior.
 */
@Epic("Game")
@Feature("Core Engine")
@Severity(SeverityLevel.CRITICAL)
@Tag("Unit")
class BombMapTest {

    private final BoardGeometry geometry = new BoardGeometry(3, 3);

    /** Creates a bomb map with a predefined bomb layout.
     *
     * @param bombs total number of bombs
     * @param layout predefined bomb coordinates
     * @return bomb map with the specified placement strategy
     */
    private BombMap map(int bombs, Set<Coord> layout) {
        return new BombMap(geometry, bombs, (g, count, safe) -> layout);
    }

    /** Verifies that reading a cell before map generation
     * throws an exception.*/
    @Test
    @Story("Map initialization")
    @DisplayName("Should reject reading cells before map generation")
    @Description(
            "Verifies that a newly created bomb map is not generated "
                    + "and attempting to read a cell before generation "
                    + "throws IllegalStateException."
    )
    void shouldRejectReadingBeforeGeneration() {

        BombMap map = map(1, Set.of(at(1, 1)));

        assertThat(map.isGenerated()).isFalse();

        assertThatThrownBy(() -> map.get(at(0, 0)))
                .isInstanceOf(IllegalStateException.class);
    }

    /** Verifies that a central bomb produces a number one
     * in every neighboring cell.*/
    @TmsLink("REQ-012")
    @Test
    @Story("Neighbor bomb counting")
    @DisplayName("Should assign number one to every neighbor of a central bomb")
    @Description(
            "Verifies that a bomb placed in the center of the board "
                    + "causes every neighboring cell to contain NUM1."
    )
    void shouldAssignNumberOneToEveryNeighborOfCentralBomb() {

        BombMap map = map(1, Set.of(at(1, 1)));

        map.start(at(0, 0));

        assertThat(map.get(at(1, 1))).isEqualTo(CellContent.BOMB);

        for (Coord around : geometry.getCoordsAround(at(1, 1))) {
            assertThat(map.get(around)).isEqualTo(CellContent.NUM1);
        }
    }

    /** Verifies that numbered cells contain the exact count
     * of adjacent bombs.*/
    @TmsLink("REQ-012")
    @Test
    @Story("Neighbor bomb counting")
    @DisplayName("Should count all adjacent bombs correctly")
    @Description(
            "Verifies that cells adjacent to two bombs contain NUM2, "
                    + "cells adjacent to one bomb contain NUM1, "
                    + "and cells without adjacent bombs contain ZERO."
    )
    void shouldCountAllAdjacentBombsCorrectly() {

        BombMap map = map(2, Set.of(at(0, 0), at(2, 0)));

        map.start(at(1, 2));

        assertThat(map.get(at(1, 0))).isEqualTo(CellContent.NUM2);
        assertThat(map.get(at(1, 1))).isEqualTo(CellContent.NUM2);
        assertThat(map.get(at(0, 1))).isEqualTo(CellContent.NUM1);
        assertThat(map.get(at(1, 2))).isEqualTo(CellContent.ZERO);
    }

    /** Verifies that the sum of all numbered cells equals
     * the total number of bomb-neighbor pairs.*/
    @TmsLink("REQ-012")
    @Test
    @Story("Neighbor bomb counting")
    @DisplayName("Should preserve the total number of bomb-neighbor pairs")
    @Description(
            "Verifies that the sum of all numbered cell values "
                    + "equals the total number of neighboring relationships "
                    + "between bombs and board cells."
    )
    void shouldPreserveTotalBombNeighborPairs() {

        Set<Coord> bombs = Set.of(
                at(0, 0),
                at(2, 0),
                at(1, 2)
        );

        BombMap map = map(bombs.size(), bombs);

        map.start(at(0, 2));

        int sumOfNumbers = geometry.getAllCoords().stream()
                .map(map::get)
                .filter(CellContent::isNumber)
                .mapToInt(CellContent::getNumber)
                .sum();

        int bombNeighbourPairs = bombs.stream()
                .mapToInt(bomb -> geometry.getCoordsAround(bomb).size())
                .sum();

        assertThat(sumOfNumbers).isEqualTo(bombNeighbourPairs);
    }

    /** Verifies that map generation rejects a placement strategy
     * returning an incorrect number of bombs.*/
    @TmsLink("REQ-009")
    @Test
    @Story("Bomb placement validation")
    @DisplayName("Should reject an incorrect number of placed bombs")
    @Description(
            "Verifies that map generation throws IllegalStateException "
                    + "when the placement strategy returns fewer bombs "
                    + "than requested and leaves the map ungenerated."
    )
    void shouldRejectIncorrectNumberOfPlacedBombs() {

        BombMap map = map(2, Set.of(at(1, 1)));

        assertThatThrownBy(() -> map.start(at(0, 0)))
                .isInstanceOf(IllegalStateException.class);

        assertThat(map.isGenerated()).isFalse();
    }

    /** Verifies that bomb placement outside the board is rejected.
     */
    @Test
    @Story("Bomb placement validation")
    @DisplayName("Should reject bombs placed outside the board")
    @Description(
            "Verifies that attempting to generate a map with a bomb "
                    + "outside board boundaries throws "
                    + "IndexOutOfBoundsException."
    )
    void shouldRejectBombOutsideBoard() {

        BombMap map = map(1, Set.of(at(5, 5)));

        assertThatThrownBy(() -> map.start(at(0, 0)))
                .isInstanceOf(IndexOutOfBoundsException.class);
    }

    /** Verifies that resetting a generated map clears its layout.
     */
    @Test
    @Story("Map reset")
    @DisplayName("Should clear the generated map when reset")
    @Description(
            "Verifies that resetting a generated map changes its "
                    + "generated state to false and prevents access "
                    + "to previously generated cell contents."
    )
    void shouldClearGeneratedMapWhenReset() {

        BombMap map = map(1, Set.of(at(1, 1)));

        map.start(at(0, 0));
        map.reset();

        assertThat(map.isGenerated()).isFalse();

        assertThatThrownBy(() -> map.get(at(1, 1)))
                .isInstanceOf(IllegalStateException.class);
    }
}

