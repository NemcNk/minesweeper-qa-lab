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
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static core.TestBoards.at;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit tests for {@link RandomBombPlacement}.
 *
 * <p>Verifies bomb count, random distribution, safe area exclusion,
 * deterministic placement and validation of available board cells.
 */
@Epic("Game")
@Feature("Core Engine")
@Severity(SeverityLevel.CRITICAL)
@Tag("Unit")
class RandomBombPlacementTest {

    private final BoardGeometry geometry = new BoardGeometry(8, 8);

    /** Verifies that bomb placement accepts the maximum number
     * of bombs that fit outside the safe area.
     */
    @TmsLink("REQ-009")
    @Test
    @Story("Bomb placement boundaries")
    @DisplayName("Should accept the maximum number of bombs outside the safe area")
    @Description(
            "Verifies that the maximum allowed number of bombs "
                    + "can be placed when all cells outside the "
                    + "safe area are available."
    )
    void acceptsExactlyAsManyBombsAsFitOutsideSafeArea() {
        // 64 - 9 = 55: the boundary value must be accepted
        Set<Coord> bombs = new RandomBombPlacement(new Random(3))
                .place(geometry, 55, at(4, 4));

        assertThat(bombs).hasSize(55);
    }

    /** Verifies that bomb placement uses a shuffled layout
     * instead of selecting only the first available cells.
     */
    @TmsLink("REQ-009")
    @Test
    @Story("Bomb distribution")
    @DisplayName("Should distribute bombs randomly instead of selecting the first available cells")
    @Description(
            "Verifies that generated bomb coordinates are not "
                    + "simply the first available cells in board order, "
                    + "confirming that placement uses random distribution."
    )
    void layoutIsShuffledNotJustFirstFreeCells() {
        Coord click = at(4, 4);

        List<Coord> ordered = new ArrayList<>(geometry.getAllCoords());
        ordered.removeAll(geometry.getSafeArea(click));
        Set<Coord> firstTen = new HashSet<>(ordered.subList(0, 10));

        Set<Coord> bombs = new RandomBombPlacement(new Random(1))
                .place(geometry, 10, click);

        assertThat(bombs).isNotEqualTo(firstTen);
    }

    /** Verifies that placement generates exactly the requested
     * number of bombs within the board.
     */
    @TmsLink("REQ-009")
    @Test
    @Story("Bomb placement")
    @DisplayName("Should place exactly the requested number of bombs within the board")
    @Description(
            "Verifies that the placement algorithm generates "
                    + "exactly the requested number of bombs "
                    + "and that all generated coordinates belong "
                    + "to the board."
    )
    void placesExactlyRequestedNumberOfBombs() {

        Set<Coord> bombs = new RandomBombPlacement(new Random(1))
                .place(geometry, 10, at(3, 3));

        assertThat(bombs).hasSize(10);
        assertThat(geometry.getAllCoords()).containsAll(bombs);
    }

    /** Verifies that no bombs are placed inside the safe area.
     */
    @TmsLink("REQ-010")
    @Test
    @Story("Safe area protection")
    @DisplayName("Should keep the entire safe area free of bombs")
    @Description(
            "Verifies that bomb placement excludes every coordinate "
                    + "belonging to the safe area around the first click."
    )
    void keepsSafeAreaFree() {

        Coord click = at(0, 0);

        Set<Coord> bombs = new RandomBombPlacement(new Random(2))
                .place(geometry, 40, click);

        assertThat(bombs).doesNotContainAnyElementsOf(
                geometry.getSafeArea(click)
        );
    }

    /** Verifies that identical random seeds produce identical
     * bomb layouts for the same board and first click.
     */
    @TmsLink("REQ-064")
    @Test
    @Story("Deterministic bomb placement")
    @DisplayName("Should produce identical bomb layouts for the same random seed")
    @Description(
            "Verifies that two placement operations using identical "
                    + "random seeds, board dimensions and safe coordinates "
                    + "produce exactly the same bomb layout."
    )
    void sameSeedGivesSameLayout() {

        Set<Coord> first = new RandomBombPlacement(new Random(7))
                .place(geometry, 10, at(4, 4));

        Set<Coord> second = new RandomBombPlacement(new Random(7))
                .place(geometry, 10, at(4, 4));

        assertThat(first).isEqualTo(second);
    }

    /** Verifies that placement rejects a bomb count exceeding
     * the number of cells available outside the safe area.
     */
    @TmsLink("REQ-009")
    @Test
    @Story("Bomb placement validation")
    @DisplayName("Should reject a bomb count exceeding the available safe-area cells")
    @Description(
            "Verifies that attempting to place more bombs than "
                    + "the available cells outside the safe area "
                    + "throws IllegalArgumentException."
    )
    void failsWhenBombsDoNotFitOutsideSafeArea() {

        // 64 cells minus 9 in the safe zone = 55
        RandomBombPlacement placement =
                new RandomBombPlacement(new Random(3));

        assertThatThrownBy(() -> placement.place(geometry, 56, at(4, 4)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}


