package core;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Issue;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import model.CellContent;
import model.CellState;
import model.Coord;
import model.Difficulty;
import model.GameConfig;
import model.GameState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;
import java.util.Random;

import static core.TestBoards.at;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit tests for the {@link Game} class.
 *
 * <p>Verifies core game mechanics, including initialization,
 * cell opening, win and loss conditions, timeout handling,
 * flag management, chord operations, input validation,
 * restarting and random bomb placement.*/
@Epic("Game")
@Feature("Core Engine")
@Severity(SeverityLevel.CRITICAL)
@Tag("Unit")
class GameTest {

    /** Creates a 3x3 board with one bomb in the upper-left corner.
     *
     * @return a game with a predefined 3x3 board.*/
    private static Game board3x3() {
        return TestBoards.game(
                "*..",
                "...",
                "...");
    }

    /** Creates a 2x2 board with one bomb in the upper-left corner.
     *
     * @return a game with a predefined 2x2 board.*/
    private static Game board2x2() {
        return TestBoards.game(
                "*.",
                "..");
    }

    /** Returns the state of a cell at the specified coordinates.
     *
     * @param game game instance
     * @param x    column coordinate
     * @param y    row coordinate
     * @return current cell state.*/
    private static CellState stateOf(Game game, int x, int y) {
        return game.getCell(at(x, y)).getState();
    }

    // start

    @TmsLink("REQ-003")
    @Test
    @Story("Game initialization")
    @DisplayName("Should initialize a new game in PLAYING state")
    @Description("Verifies that a newly created game is in PLAYING state, has not started and reports the correct remaining bomb count.")
    void newGameIsPlayingAndNotStarted() {
        Game game = board3x3();

        assertThat(game.getState()).isEqualTo(GameState.PLAYING);
        assertThat(game.isStarted()).isFalse();
        assertThat(game.getRemainingBombs()).isEqualTo(1);
    }

    @TmsLink("REQ-010")
    @Test
    @Story("Game initialization")
    @DisplayName("Should keep cell content hidden before the first click")
    @Description("Verifies that cell content remains hidden before the first click.")
    void contentIsHiddenBeforeFirstClick() {
        Game game = board3x3();

        assertThat(game.getCell(at(0, 0)).getContent())
                .isEqualTo(CellContent.ZERO);
        assertThat(stateOf(game, 0, 0)).isEqualTo(CellState.CLOSED);
    }

    @TmsLink("REQ-010")
    @Test
    @Story("Game initialization")
    @DisplayName("Should use the entire small board as the safe area")
    @Description("Verifies that a small board uses its entire area as the safe area and therefore cannot contain bombs.")
    void smallBoardUsesWholeBoardAsSafeArea() {
        // 2x2 = 4 cells, the safe area is min(9, 4) = 4, so 0 bombs fit
        assertThatCode(() -> new Game(new GameConfig(2, 2, 0)))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> new Game(new GameConfig(2, 2, 1)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @TmsLink("REQ-001")
    @TmsLink("REQ-003")
    @Test
    @Story("Game initialization")
    @DisplayName("Should create a playable game using the selected difficulty")
    @Description(
            "Verifies that the public constructor creates a playable "
                    + "game using the selected difficulty configuration."
    )
    void publicConstructorCreatesPlayableGame() {
        Game game = new Game(Difficulty.EASY.createConfig());

        assertThat(game.getState()).isEqualTo(GameState.PLAYING);
        assertThat(game.getColumns()).isEqualTo(8);
        assertThat(game.getRows()).isEqualTo(8);
    }

    // opening cells

    @TmsLink("REQ-013")
    @Test
    @Story("Cell opening")
    @DisplayName("Should open all safe cells when clicking an empty area")
    @Description("Verifies that opening an empty area reveals all safe cells and results in a win.")
    void clickOnEmptyAreaOpensEverythingExceptBombAndWins() {
        Game game = board3x3();

        game.pressLeftButton(at(2, 2));

        assertThat(game.getState()).isEqualTo(GameState.WON);
        assertThat(stateOf(game, 0, 0)).isEqualTo(CellState.CLOSED);
        assertThat(stateOf(game, 1, 0)).isEqualTo(CellState.OPENED);
    }

    @TmsLink("REQ-011")
    @TmsLink("REQ-012")
    @Test
    @Story("Cell opening")
    @DisplayName("REQ-011 AC-1: Should open only the clicked numbered cell")
    @Description("Verifies that clicking a numbered cell opens only that cell without changing the game state.")
    void clickOnNumberOpensOnlyThatCell() {
        Game game = board3x3();

        game.pressLeftButton(at(1, 1));

        assertThat(stateOf(game, 1, 1)).isEqualTo(CellState.OPENED);
        assertThat(game.getCell(at(1, 1)).getContent())
                .isEqualTo(CellContent.NUM1);
        assertThat(stateOf(game, 2, 2)).isEqualTo(CellState.CLOSED);
        assertThat(game.getState()).isEqualTo(GameState.PLAYING);
    }

    @TmsLink("REQ-015")
    @Test
    @Story("Cell opening")
    @DisplayName("Should not open neighbours when clicking an already opened empty cell")
    @Description("Verifies that clicking an already opened empty cell does not open its neighbours.")
    void clickingOpenedEmptyCellDoesNotOpenNeighbours() {
        Game game = TestBoards.game("*...");

        game.pressRightButton(at(3, 0));
        game.pressLeftButton(at(2, 0));
        game.pressRightButton(at(3, 0));
        game.pressLeftButton(at(2, 0));

        assertThat(game.getCell(at(3, 0)).getState()).isEqualTo(CellState.CLOSED);
        assertThat(game.getState()).isEqualTo(GameState.PLAYING);
    }

    @TmsLink("REQ-010")
    @Test
    @Story("Cell opening")
    @DisplayName("Should start the game and reveal content on the first click")
    @Description("Verifies that the first valid left click starts the game and reveals the actual cell content.")
    void firstClickStartsGameAndRevealsContent() {
        Game game = board3x3();

        game.pressLeftButton(at(1, 1));

        assertThat(game.isStarted()).isTrue();
        assertThat(game.getCell(at(0, 0)).getContent())
                .isEqualTo(CellContent.BOMB);
    }

    @TmsLink("REQ-011")
    @TmsLink("REQ-031")
    @Test
    @Story("Game completion")
    @DisplayName("REQ-011 AC-2, REQ-031 AC-1: Should lose the game and mark the exploded cell when opening a bomb")
    @Description("Verifies that opening a bomb causes a loss and marks the exploded cell.")
    void openingBombLosesAndMarksExplodedCell() {
        Game game = board2x2();

        game.pressLeftButton(at(1, 1));
        game.pressLeftButton(at(0, 0));

        assertThat(game.getState()).isEqualTo(GameState.LOST_BOMB);
        assertThat(stateOf(game, 0, 0)).isEqualTo(CellState.EXPLODED);
    }

    @TmsLink("REQ-031")
    @Test
    @Story("Game completion")
    @DisplayName("Should reveal all remaining bombs after opening a bomb")
    @Description(
            "Verifies that all bombs are revealed after the player "
                    + "opens a bomb and loses the game."
    )
    void openingBombRevealsAllRemainingBombs() {
        Game game = TestBoards.game(
                "*...",
                "....",
                "...*"
        );

        game.pressLeftButton(at(1, 0));
        game.pressLeftButton(at(0, 0));

        assertThat(game.getState()).isEqualTo(GameState.LOST_BOMB);

        assertThat(stateOf(game, 0, 0))
                .isEqualTo(CellState.EXPLODED);

        assertThat(stateOf(game, 3, 2))
                .isEqualTo(CellState.OPENED);
    }

    @TmsLink("REQ-034")
    @TmsLink("REQ-033")
    @Test
    @Story("Game completion")
    @DisplayName("REQ-034 AC-2: Should ignore clicks after the game is over")
    @Description("Verifies that left and right clicks are ignored after the game has ended.")
    void clicksAreIgnoredAfterGameOver() {
        Game game = board2x2();

        game.pressLeftButton(at(1, 1));
        game.pressLeftButton(at(0, 0));

        game.pressLeftButton(at(1, 0));
        game.pressRightButton(at(0, 1));

        assertThat(game.getState()).isEqualTo(GameState.LOST_BOMB);
        assertThat(stateOf(game, 1, 0)).isEqualTo(CellState.CLOSED);
        assertThat(stateOf(game, 0, 1)).isEqualTo(CellState.CLOSED);
    }

    @TmsLink("REQ-008")
    @TmsLink("REQ-031")
    @Test
    @Story("Game completion")
    @DisplayName("REQ-008 AC-3, REQ-031 AC-3: Should mark an incorrectly placed flag after losing")
    @Description("Verifies that an incorrectly placed flag is marked as WRONG_FLAG after losing the game.")
    void wrongFlagIsMarkedAfterLoss() {
        Game game = board2x2();

        game.pressLeftButton(at(1, 1));
        game.pressRightButton(at(1, 0));
        game.pressLeftButton(at(0, 0));

        assertThat(stateOf(game, 1, 0)).isEqualTo(CellState.WRONG_FLAG);
    }

    /** Reproduces BUG-001 (see docs/qa/bugs/BUG-001.md): wrong flags reduce
     * the flag counter when the board is revealed after a loss.
     */
    @TmsLink("REQ-021")
    @Test
    @Tag("Regression")
    @Issue("BUG-001")
    @Story("Game completion")
    @DisplayName("AC-4: Should preserve the remaining bomb count after losing")
    @Description("Verifies that revealing the board after losing does not change the remaining bomb counter."
    )
    void remainingBombsDoNotChangeAfterLoss() {
        Game game = board2x2();

        game.pressLeftButton(at(1, 1));
        game.pressRightButton(at(1, 0));
        int before = game.getRemainingBombs();

        game.pressLeftButton(at(0, 0));

        assertThat(game.getRemainingBombs()).isEqualTo(before);
    }

    // timeout

    @TmsLink("REQ-023")
    @TmsLink("REQ-032")
    @Test
    @Story("Timeout handling")
    @DisplayName("Should ignore timeout before the first click")
    @Description("Verifies that a timeout occurring before the first click is ignored.")
    void timeoutBeforeFirstClickIsIgnored() {
        Game game = board2x2();

        game.timeout();

        assertThat(game.getState()).isEqualTo(GameState.PLAYING);
    }

    @TmsLink("REQ-032")
    @Test
    @Story("Timeout handling")
    @DisplayName("Should end the game and reveal bombs when timeout occurs")
    @Description("Verifies that a timeout after the game starts ends the game and reveals bombs.")
    void timeoutAfterStartEndsGameAndRevealsBombs() {
        Game game = board2x2();

        game.pressLeftButton(at(1, 1));
        game.timeout();

        assertThat(game.getState()).isEqualTo(GameState.TIMEOUT);
        assertThat(stateOf(game, 0, 0)).isEqualTo(CellState.OPENED);
    }

    @TmsLink("REQ-032")
    @Test
    @Story("Timeout handling")
    @DisplayName("Should mark incorrectly placed flags after timeout")
    @Description(
            "Verifies that incorrectly placed flags are marked "
                    + "as WRONG_FLAG when the game ends due to timeout."
    )
    void wrongFlagIsMarkedAfterTimeout() {
        Game game = board2x2();

        game.pressLeftButton(at(1, 1));
        game.pressRightButton(at(1, 0));

        game.timeout();

        assertThat(game.getState()).isEqualTo(GameState.TIMEOUT);

        assertThat(stateOf(game, 1, 0))
                .isEqualTo(CellState.WRONG_FLAG);

        assertThat(stateOf(game, 0, 0))
                .isEqualTo(CellState.OPENED);
    }

    // flags

    @TmsLink("REQ-017")
    @TmsLink("REQ-018")
    @TmsLink("REQ-021")
    @Test
    @Story("Flag management")
    @DisplayName("REQ-018 AC-1, REQ-021 AC-2: Should toggle a flag and update the remaining bomb count")
    @Description("Verifies that right-clicking a closed cell toggles its flag and updates the remaining bomb counter.")
    void rightClickTogglesFlag() {
        Game game = board3x3();

        game.pressRightButton(at(1, 1));

        assertThat(stateOf(game, 1, 1)).isEqualTo(CellState.FLAGGED);
        assertThat(game.getRemainingBombs()).isZero();

        game.pressRightButton(at(1, 1));

        assertThat(stateOf(game, 1, 1)).isEqualTo(CellState.CLOSED);
        assertThat(game.getRemainingBombs()).isEqualTo(1);
    }

    @TmsLink("REQ-021")
    @TmsLink("REQ-019")
    @Test
    @Story("Flag management")
    @DisplayName("REQ-019 AC-1, REQ-021 AC-3: Should prevent placing more flags than the bomb count")
    @Description("Verifies that the number of placed flags cannot exceed the total bomb count.")
    void flagsAreLimitedByBombCount() {
        Game game = board3x3();

        game.pressRightButton(at(1, 1));
        game.pressRightButton(at(2, 2));

        assertThat(stateOf(game, 2, 2)).isEqualTo(CellState.CLOSED);
        assertThat(game.getRemainingBombs()).isZero();
    }

    @TmsLink("REQ-033")
    @Test
    @Story("Game completion")
    @DisplayName("AC-1: Should ignore all input after winning")
    @Description(
            "Verifies that left and right clicks do not modify "
                    + "the board after the player has won."
    )
    void inputIsIgnoredAfterWinning() {
        Game game = board3x3();

        game.pressLeftButton(at(2, 2));

        assertThat(game.getState()).isEqualTo(GameState.WON);

        CellState bombState = stateOf(game, 0, 0);
        int remainingBombs = game.getRemainingBombs();

        game.pressLeftButton(at(0, 0));
        game.pressRightButton(at(0, 0));

        assertThat(game.getState()).isEqualTo(GameState.WON);
        assertThat(stateOf(game, 0, 0)).isEqualTo(bombState);
        assertThat(game.getRemainingBombs()).isEqualTo(remainingBombs);
    }

    @TmsLink("REQ-016")
    @Test
    @Story("Flag management")
    @DisplayName("AC-2: Should ignore left clicks on flagged cells before the game starts")
    @Description("Verifies that clicking a flagged cell with the left button does not start the game.")
    void leftClickOnFlagIsIgnoredBeforeStart() {
        Game game = board3x3();

        game.pressRightButton(at(1, 1));
        game.pressLeftButton(at(1, 1));

        assertThat(game.isStarted()).isFalse();
        assertThat(stateOf(game, 1, 1)).isEqualTo(CellState.FLAGGED);
    }

    @TmsLink("REQ-016")
    @Test
    @Story("Flag management")
    @DisplayName("AC-1: Should ignore left clicks on flagged cells after the game starts")
    @Description("Verifies that clicking a flagged cell with the left button is ignored after the game starts.")
    void leftClickOnFlagIsIgnoredAfterStart() {
        Game game = board2x2();

        game.pressLeftButton(at(1, 1));
        game.pressRightButton(at(0, 0));
        game.pressLeftButton(at(0, 0));

        assertThat(game.getState()).isEqualTo(GameState.PLAYING);
        assertThat(stateOf(game, 0, 0)).isEqualTo(CellState.FLAGGED);
    }

    // chord

    @TmsLink("REQ-014")
    @Test
    @Story("Chord operation")
    @DisplayName("AC-1: Should open neighbours when the chord has matching flags")
    @Description("Verifies that chord activation with the correct number of flags opens neighbouring cells.")
    void chordWithMatchingFlagsOpensNeighbours() {
        Game game = board3x3();

        game.pressLeftButton(at(1, 1));
        game.pressRightButton(at(0, 0));
        game.pressLeftButton(at(1, 1));

        assertThat(stateOf(game, 2, 2)).isEqualTo(CellState.OPENED);
        assertThat(game.getState()).isEqualTo(GameState.WON);
    }

    @TmsLink("REQ-014")
    @Test
    @Story("Chord operation")
    @DisplayName("AC-3: Should do nothing when the chord has too few flags")
    @Description("Verifies that chord activation does nothing when fewer flags than required are placed.")
    void chordWithTooFewFlagsDoesNothing() {
        Game game = board3x3();

        game.pressLeftButton(at(1, 1));
        game.pressLeftButton(at(1, 1));

        assertThat(stateOf(game, 1, 0)).isEqualTo(CellState.CLOSED);
        assertThat(game.getState()).isEqualTo(GameState.PLAYING);
    }

    @TmsLink("REQ-014")
    @TmsLink("REQ-031")
    @Test
    @Story("Chord operation")
    @DisplayName("REQ-014 AC-2: Should lose the game when a chord opens a bomb due to a wrong flag")
    @Description("Verifies that chord activation with an incorrectly placed flag can open a bomb and cause a loss.")
    void chordWithWrongFlagOpensBombAndLoses() {
        Game game = board3x3();

        game.pressLeftButton(at(1, 1));
        game.pressRightButton(at(1, 0));
        game.pressLeftButton(at(1, 1));

        assertThat(game.getState()).isEqualTo(GameState.LOST_BOMB);
    }

    @TmsLink("REQ-014")
    @Test
    @Story("Chord operation")
    @DisplayName("AC-3: Should do nothing when the chord has too many flags")
    @Description("Verifies that chord activation does nothing when more flags than required are placed.")
    void chordWithTooManyFlagsDoesNothing() {
        Game game = TestBoards.game(
                "*...",
                "...*",
                "...."
        );

        game.pressLeftButton(at(1, 0));

        game.pressRightButton(at(0, 1));
        game.pressRightButton(at(2, 1));

        assertThat(stateOf(game, 0, 1))
                .isEqualTo(CellState.FLAGGED);

        assertThat(stateOf(game, 2, 1))
                .isEqualTo(CellState.FLAGGED);

        game.pressLeftButton(at(1, 0));

        assertThat(stateOf(game, 0, 0))
                .isEqualTo(CellState.CLOSED);

        assertThat(game.getState())
                .isEqualTo(GameState.PLAYING);
    }

    @TmsLink("REQ-013")
    @Test
    @Story("Cell opening")
    @DisplayName("Should open a large board using flood fill without stack overflow")
    @Description(
            "Verifies that flood fill opens all reachable safe cells "
                    + "on a 24x24 board without causing StackOverflowError."
    )
    void floodFillOpensLargeBoardWithoutStackOverflow() {

        String[] board = new String[24];

        board[0] = "*" + ".".repeat(23);

        for (int row = 1; row < 24; row++) {
            board[row] = ".".repeat(24);
        }

        Game game = TestBoards.game(board);

        assertThatCode(() ->
                game.pressLeftButton(at(23, 23))
        ).doesNotThrowAnyException();

        assertThat(game.getState()).isEqualTo(GameState.WON);

        assertThat(game.getCell(at(0, 0)).getContent())
                .isEqualTo(CellContent.BOMB);

        assertThat(game.getCell(at(0, 0)).getState())
                .isEqualTo(CellState.CLOSED);

        assertThat(game.getCell(at(23, 23)).getState())
                .isEqualTo(CellState.OPENED);
    }

    @TmsLink("REQ-013")
    @Test
    @Story("Cell opening")
    @DisplayName("AC-1, AC-2, AC-4: Should flood fill a large 24x24 empty board")
    @Description(
            "Verifies that flood fill correctly opens all safe cells "
                    + "on a large 24x24 board without stack overflow."
    )
    void floodFillHandlesLarge24x24Board() {
        Game game = new Game(
                new GameConfig(24, 24, 1),
                new RandomBombPlacement(new Random(1))
        );

        game.pressLeftButton(at(12, 12));

        assertThat(game.getState()).isEqualTo(GameState.WON);

        for (int y = 0; y < 24; y++) {
            for (int x = 0; x < 24; x++) {
                CellState state = stateOf(game, x, y);

                if (game.getCell(at(x, y)).getContent()
                        == CellContent.BOMB) {
                    assertThat(state).isEqualTo(CellState.CLOSED);
                } else {
                    assertThat(state).isEqualTo(CellState.OPENED);
                }
            }
        }
    }

    // invalid input

    @Test
    @Story("Input validation")
    @DisplayName("Should ignore null and out-of-board click coordinates")
    @Description("Verifies that null and out-of-board click coordinates are ignored without starting or changing the game.")
    void nullAndOutOfBoardClicksAreIgnored() {

        Game game = board3x3();

        game.pressLeftButton(null);
        game.pressLeftButton(at(-1, 0));
        game.pressLeftButton(at(3, 3));
        game.pressRightButton(null);
        game.pressRightButton(at(0, -1));

        assertThat(game.isStarted()).isFalse();
        assertThat(game.getState()).isEqualTo(GameState.PLAYING);
        assertThat(game.getRemainingBombs()).isEqualTo(1);
    }

    @Test
    @Story("Input validation")
    @DisplayName("Should throw an exception when requesting a cell outside the board")
    @Description("Verifies that requesting a cell outside the board or using null coordinates throws IndexOutOfBoundsException.")
    void getCellOutsideBoardThrows() {

        Game game = board3x3();

        assertThatThrownBy(() -> game.getCell(at(3, 0)))
                .isInstanceOf(IndexOutOfBoundsException.class);

        assertThatThrownBy(() -> game.getCell(null))
                .isInstanceOf(IndexOutOfBoundsException.class);
    }

    // restart

    @TmsLink("REQ-005")
    @Test
    @Story("Game restart")
    @DisplayName("Should reset the game when starting a new game")
    @Description("Verifies that starting a new game resets the previous game state and restores the initial board.")
    void startBeginsNewGame() {

        Game game = board2x2();

        game.pressLeftButton(at(1, 1));
        game.pressLeftButton(at(0, 0));
        game.start();

        assertThat(game.getState()).isEqualTo(GameState.PLAYING);
        assertThat(game.isStarted()).isFalse();
        assertThat(stateOf(game, 0, 0)).isEqualTo(CellState.CLOSED);
        assertThat(game.getRemainingBombs()).isEqualTo(1);
    }

    @TmsLink("REQ-030")
    @Test
    @Story("Game completion")
    @DisplayName("AC-2: Should win without placing any flags")
    @Description("Verifies that opening all safe cells results in a win without requiring any flags.")
    void winsWithoutPlacingAnyFlags() {

        Game game = board3x3();

        game.pressLeftButton(at(2, 2));

        assertThat(game.getState()).isEqualTo(GameState.WON);
        assertThat(game.getRemainingBombs()).isEqualTo(1);
        assertThat(stateOf(game, 0, 0)).isEqualTo(CellState.CLOSED);
    }

    // random layout

    @TmsLink("REQ-009")
    @TmsLink("REQ-010")
    @ParameterizedTest
    @EnumSource(Difficulty.class)
    @DisplayName("Should keep the first click safe and generate the exact bomb count for every difficulty")
    @Story("Random bomb placement")
    @Description("Verifies for every difficulty that the first click and its neighbouring cells are safe and that the generated board contains exactly the configured number of bombs.")
    void firstClickIsAlwaysSafeAndBombCountIsExact(Difficulty difficulty) {

        int last = difficulty.getSize() - 1;
        int middle = difficulty.getSize() / 2;

        List<Coord> clicks = List.of(
                at(0, 0), at(last, last), at(middle, middle), at(last, 0)
        );

        BoardGeometry geometry =
                new BoardGeometry(difficulty.getSize(), difficulty.getSize());

        for (Coord click : clicks) {

            Game game = new Game(
                    difficulty.createConfig(),
                    new RandomBombPlacement(new Random(1))
            );

            game.pressLeftButton(click);

            assertThat(game.getCell(click).getContent())
                    .isNotEqualTo(CellContent.BOMB);

            for (Coord around : geometry.getCoordsAround(click)) {
                assertThat(game.getCell(around).getContent())
                        .isNotEqualTo(CellContent.BOMB);
            }

            long bombs = geometry.getAllCoords().stream()
                    .filter(c -> game.getCell(c).getContent()
                            == CellContent.BOMB)
                    .count();

            assertThat(bombs).isEqualTo(difficulty.getMines());
        }
    }

    // All game states

    @TmsLink("REQ-032")
    @TmsLink("REQ-034")
    @Test
    @Story("Timeout handling")
    @DisplayName("REQ-034 AC-1, AC-2: Should preserve the WON state after timeout")
    @Description("Verifies that a timeout occurring after winning does not change the WON state.")
    void timeoutAfterWinningDoesNotChangeState() {
        Game game = board3x3();

        game.pressLeftButton(at(2, 2));

        assertThat(game.getState()).isEqualTo(GameState.WON);

        game.timeout();

        assertThat(game.getState()).isEqualTo(GameState.WON);
    }

    @TmsLink("REQ-032")
    @TmsLink("REQ-034")
    @Test
    @Story("Timeout handling")
    @DisplayName("REQ-034 AC-2: Should preserve the LOST_BOMB state after timeout")
    @Description("Verifies that a timeout occurring after losing does not change the LOST_BOMB state.")
    void timeoutAfterLosingDoesNotChangeState() {
        Game game = board2x2();

        game.pressLeftButton(at(1, 1));
        game.pressLeftButton(at(0, 0));

        assertThat(game.getState()).isEqualTo(GameState.LOST_BOMB);

        game.timeout();

        assertThat(game.getState()).isEqualTo(GameState.LOST_BOMB);
    }

    @TmsLink("REQ-005")
    @TmsLink("REQ-032")
    @Test
    @Story("Game restart")
    @DisplayName("Should return to PLAYING state when restarting after timeout")
    @Description("Verifies that restarting after a timeout restores the initial PLAYING state.")
    void restartAfterTimeoutReturnsToPlaying() {
        Game game = board2x2();

        game.pressLeftButton(at(1, 1));
        game.timeout();

        assertThat(game.getState()).isEqualTo(GameState.TIMEOUT);

        game.start();

        assertThat(game.getState()).isEqualTo(GameState.PLAYING);
        assertThat(game.isStarted()).isFalse();
        assertThat(game.getRemainingBombs()).isEqualTo(1);
    }

    @TmsLink("REQ-005")
    @Test
    @Story("Game restart")
    @DisplayName("Should return to PLAYING state when restarting after winning")
    @Description("Verifies that restarting after winning restores the initial PLAYING state.")
    void restartAfterWinningReturnsToPlaying() {
        Game game = board3x3();

        game.pressLeftButton(at(2, 2));

        assertThat(game.getState()).isEqualTo(GameState.WON);

        game.start();

        assertThat(game.getState()).isEqualTo(GameState.PLAYING);
        assertThat(game.isStarted()).isFalse();
        assertThat(game.getRemainingBombs()).isEqualTo(1);
    }

    @TmsLink("REQ-032")
    @Test
    @Story("Timeout handling")
    @DisplayName("Should reveal all bombs when timeout occurs")
    @Description("Verifies that timeout reveals all bombs on the board, including bombs at different coordinates.")
    void timeoutRevealsAllBombs() {
        Game game = TestBoards.game(
                "*...",
                "....",
                "...*"
        );

        game.pressLeftButton(at(1, 0));
        game.timeout();

        assertThat(game.getState()).isEqualTo(GameState.TIMEOUT);

        assertThat(stateOf(game, 0, 0))
                .isEqualTo(CellState.OPENED);

        assertThat(stateOf(game, 3, 2))
                .isEqualTo(CellState.OPENED);
    }
}