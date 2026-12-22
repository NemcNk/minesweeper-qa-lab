package core;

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

import model.CellContent;
import model.CellState;
import model.Coord;
import model.Difficulty;
import model.GameConfig;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static core.TestBoards.at;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Acceptance tests verifying the correctness of Minesweeper board
 * generation and game rules.
 * Tests cover mine placement, safe first moves, board layouts,
 * neighboring cell numbers, flood-fill behavior, flag handling,
 * loss and timeout conditions, and layout reproducibility.
 */
@Epic("Game")
@Feature("Board and rules")
@Story("Acceptance criteria")
@Severity(SeverityLevel.NORMAL)
@Tag("Unit")
class BoardRulesAcceptanceTest {

    /**
     * Creates a new game with the specified difficulty and a seeded
     * random number generator to ensure reproducible mine placement.
     *
     * @param difficulty difficulty level determining board dimensions
     *                    and the number of mines
     * @param seed seed used to initialize the random number generator
     * @return a new game with deterministic random mine placement
     */
    private static Game random(Difficulty difficulty, long seed) {
        return new Game(difficulty.createConfig(),
                new RandomBombPlacement(new Random(seed)));
    }

    /**
     * Generates a list containing all coordinates of a square board
     * with the specified dimensions.
     *
     * @param size number of rows and columns in the board
     * @return list of all board cell coordinates
     */
    private static List<Coord> cells(int size) {
        return new BoardGeometry(size, size).getAllCoords().stream().toList();
    }

    /**
     * Retrieves the coordinates of all mines currently present
     * on the specified game board.
     *
     * @param game game whose board is inspected
     * @return set of coordinates containing mines
     */
    private static Set<Coord> bombs(Game game) {
        Set<Coord> result = new HashSet<>();
        for (int y = 0; y < game.getRows(); y++) {
            for (int x = 0; x < game.getColumns(); x++) {
                if (game.getCell(at(x, y)).getContent() == CellContent.BOMB) {
                    result.add(at(x, y));
                }
            }
        }
        return result;
    }

    @TmsLink("REQ-009")
    @ParameterizedTest(name = "AC-3: mines leave room for the safe area [{0}]")
    @DisplayName("AC-3: mines leave room for the safe area")
    @EnumSource(Difficulty.class)
    void minesLeaveRoomForSafeArea(Difficulty difficulty) {
        assertThat(difficulty.getMines())
                .isLessThanOrEqualTo(difficulty.getSize() * difficulty.getSize() - 9);
    }

    @TmsLink("REQ-009")
    @ParameterizedTest(name = "AC-4: 20 layouts are not all the same [{0}]")
    @DisplayName("AC-4: 20 layouts are not all the same")
    @EnumSource(Difficulty.class)
    void layoutsDiffer(Difficulty difficulty) {
        Set<Set<Coord>> layouts = new HashSet<>();
        for (int seed = 0; seed < 20; seed++) {
            Game game = random(difficulty, seed);
            game.pressLeftButton(at(0, 0));
            layouts.add(bombs(game));
        }
        assertThat(layouts).hasSizeGreaterThan(1);
    }

    @TmsLink("REQ-010")
    @ParameterizedTest(name = "AC-1, AC-2, AC-3: first move is safe and opens an empty cell [{0}]")
    @DisplayName("AC-1, AC-2, AC-3: first move is safe and opens an empty cell")
    @EnumSource(Difficulty.class)
    void firstMoveIsSafe(Difficulty difficulty) {
        int last = difficulty.getSize() - 1;
        int mid = difficulty.getSize() / 2;
        // corner (4 safe cells), edge (6), interior (9); each repeated
        List<Coord> clicks = List.of(at(0, 0), at(last, last), at(mid, 0),
                at(0, mid), at(mid, mid));
        BoardGeometry geometry =
                new BoardGeometry(difficulty.getSize(), difficulty.getSize());
        for (int seed = 0; seed < 10; seed++) {
            for (Coord click : clicks) {
                Game game = random(difficulty, seed);
                game.pressLeftButton(click);

                assertThat(game.getState()).isNotEqualTo(model.GameState.LOST_BOMB);
                assertThat(game.getCell(click).getContent()).isEqualTo(CellContent.ZERO);
                assertThat(bombs(game))
                        .doesNotContainAnyElementsOf(geometry.getSafeArea(click));
            }
        }
    }

    @TmsLink("REQ-010")
    @Test
    @DisplayName("AC-4: flags placed before the first move do not break the layout")
    void flagsBeforeFirstMove() {
        Game game = random(Difficulty.EASY, 1);
        game.pressRightButton(at(3, 3));
        game.pressRightButton(at(7, 7));

        game.pressLeftButton(at(0, 0));

        assertThat(bombs(game)).hasSize(Difficulty.EASY.getMines())
                .doesNotContain(at(0, 0), at(1, 0), at(0, 1), at(1, 1));
    }

    @TmsLink("REQ-005")
    @Test
    @DisplayName("AC-4: a new layout is generated at the first move after restart")
    void restartGeneratesNewLayout() {
        AtomicInteger calls = new AtomicInteger();
        Game game = new Game(new GameConfig(5, 5, 1), (geometry, count, safe) ->
                Set.of(calls.incrementAndGet() == 1 ? at(4, 4) : at(4, 0)));
        game.pressLeftButton(at(0, 0));

        game.start();
        game.pressLeftButton(at(0, 0));

        assertThat(calls).hasValue(2);
        assertThat(bombs(game)).containsExactly(at(4, 0));
    }

    @TmsLink("REQ-012")
    @Test
    @DisplayName("AC-1: numbers of a corner, an edge and an interior cell match the neighbours")
    void numbersOnFixedLayout() {
        Game game = TestBoards.game(
                ".*..",
                "*...",
                "..*.",
                "....");
        game.pressLeftButton(at(0, 0));
        game.pressLeftButton(at(2, 0));
        game.pressLeftButton(at(1, 1));

        assertThat(game.getCell(at(0, 0)).getContent().getNumber()).isEqualTo(2);
        assertThat(game.getCell(at(2, 0)).getContent().getNumber()).isEqualTo(1);
        assertThat(game.getCell(at(1, 1)).getContent().getNumber()).isEqualTo(3);
    }

    @TmsLink("REQ-013")
    @Test
    @DisplayName("AC-3: a flagged cell is not opened automatically and keeps the flag")
    void floodFillKeepsFlags() {
        Game game = TestBoards.game(
                "*....",
                ".....",
                ".....");
        game.pressRightButton(at(3, 2));

        game.pressLeftButton(at(4, 0));

        assertThat(game.getCell(at(3, 2)).getState()).isEqualTo(CellState.FLAGGED);
        assertThat(game.getCell(at(4, 2)).getState()).isEqualTo(CellState.OPENED);
    }

    @TmsLink("REQ-031")
    @Test
    @DisplayName("AC-2: other mines are revealed and a correct flag stays")
    void lossKeepsCorrectFlags() {
        Game game = TestBoards.game(
                "*..*",
                "....",
                "...*");
        game.pressLeftButton(at(1, 1));
        game.pressRightButton(at(3, 0));

        game.pressLeftButton(at(0, 0));

        assertThat(game.getCell(at(3, 0)).getState()).isEqualTo(CellState.FLAGGED);
        assertThat(game.getCell(at(3, 2)).getState()).isEqualTo(CellState.OPENED);
    }

    @TmsLink("REQ-008")
    @TmsLink("REQ-032")
    @Test
    @DisplayName("REQ-008 AC-3, REQ-032 AC-2: time-out shows mines and wrong flags without an exploded mine")
    void timeoutHasNoExplodedMine() {
        Game game = TestBoards.game(
                "*..*",
                "....",
                "...*");
        game.pressLeftButton(at(1, 1));
        game.pressRightButton(at(2, 2));

        game.timeout();

        assertThat(game.getCell(at(0, 0)).getState()).isEqualTo(CellState.OPENED);
        assertThat(game.getCell(at(3, 0)).getState()).isEqualTo(CellState.OPENED);
        assertThat(game.getCell(at(2, 2)).getState()).isEqualTo(CellState.WRONG_FLAG);
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 4; x++) {
                assertThat(game.getCell(at(x, y)).getState())
                        .isNotEqualTo(CellState.EXPLODED);
            }
        }
    }

    @TmsLink("REQ-064")
    @Test
    @DisplayName("AC-1: a fixed layout gives the same result over 10 runs")
    void fixedLayoutIsReproducible() {
        List<List<CellState>> runs = new ArrayList<>();
        for (int run = 0; run < 10; run++) {
            Game game = TestBoards.game("*...", "....", "...*");
            game.pressLeftButton(at(1, 1));
            game.pressLeftButton(at(3, 0));
            runs.add(cells(3).stream()
                    .map(c -> game.getCell(c).getState()).toList());
        }
        assertThat(new HashSet<>(runs)).hasSize(1);
    }
}
