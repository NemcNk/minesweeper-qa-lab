package core;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;

import model.Coord;
import model.GameState;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static core.TestBoards.at;
import static org.assertj.core.api.Assertions.assertThat;

/** Unit tests for {@link GameEventListener} notifications.
 *
 * <p>Verifies that game lifecycle events, flag changes,
 * victory, defeat and timeout are reported correctly.*/
@Epic("Game")
@Feature("Core Engine")
@Severity(SeverityLevel.CRITICAL)
@Tag("Unit")
class GameEventsTest {

    /** Stores events received from the game event listener. */
    private final List<String> events = new ArrayList<>();

    /** Game event listener that records notifications for verification. */
    private final GameEventListener recorder = new GameEventListener() {

        /** Records the event indicating that the game has started.
         *
         * @param firstClick coordinates of the first cell clicked by the player
         */
        @Override
        public void gameStarted(Coord firstClick) {
            events.add("started " + firstClick.getX() + "," + firstClick.getY());
        }

        /** Records a flag toggle event for the specified cell.
         *
         * @param coord coordinates of the cell whose flag state has changed
         * @param flagged {@code true} if the cell is flagged, {@code false} otherwise
         */
        @Override
        public void flagToggled(Coord coord, boolean flagged) {
            events.add((flagged ? "flag " : "unflag ")
                    + coord.getX() + "," + coord.getY());
        }

        /** Records the event indicating that the game has finished.
         *
         * @param result final state of the game
         */
        @Override
        public void gameFinished(GameState result) {
            events.add("finished " + result);
        }
    };

    /** Creates a game with two bombs and no empty cells.
     *
     * <p>Bombs are located at (0,0) and (2,0).
     * Clicking a safe cell opens only that cell.
     *
     * @return game configured with the recording event listener
     */
    private Game game() {
        return TestBoards.game(recorder, "*.*", "...");
    }

    /** Verifies that the game started event is reported only
     * when the first cell is clicked.*/
    @TmsLink("REQ-066")
    @Test
    @Story("Game lifecycle events")
    @DisplayName("Should report game start only for the first click")
    @Description(
            "Verifies that the gameStarted event is reported exactly once "
                    + "when the first cell is opened and is not reported "
                    + "again for subsequent clicks."
    )
    void shouldReportStartOnlyForFirstClick() {
        Game game = game();

        game.pressLeftButton(at(1, 1));
        game.pressLeftButton(at(0, 1));

        assertThat(events).containsExactly("started 1,1");
    }

    /** Verifies that placing and removing a flag are reported.*/
    @TmsLink("REQ-066")
    @Test
    @Story("Flag events")
    @DisplayName("Should report flag placement and removal")
    @Description(
            "Verifies that placing a flag reports a flag event "
                    + "and removing it reports an unflag event."
    )
    void shouldReportFlagPlacementAndRemoval() {
        Game game = game();

        game.pressRightButton(at(1, 0));
        game.pressRightButton(at(1, 0));

        assertThat(events).containsExactly("flag 1,0", "unflag 1,0");
    }

    /** Verifies that flagging an opened cell does not produce an event.
     */
    @TmsLink("REQ-066")
    @Test
    @Story("Flag events")
    @DisplayName("Should not report flag changes on an opened cell")
    @Description(
            "Verifies that attempting to place a flag on an opened cell "
                    + "does not produce a flag event."
    )
    void shouldNotReportFlagOnOpenedCell() {
        Game game = game();

        game.pressLeftButton(at(1, 1));
        game.pressRightButton(at(1, 1));

        assertThat(events).containsExactly("started 1,1");
    }

    /** Verifies that rejected flag placement does not produce an event
     * when the flag limit has been reached.
     */
    @TmsLink("REQ-019")
    @TmsLink("REQ-066")
    @Test
    @Story("Flag events")
    @DisplayName("Should not report flag placement when the limit is reached")
    @Description(
            "Verifies that placing flags beyond the total bomb count "
                    + "is rejected and does not produce an additional event."
    )
    void shouldNotReportFlagOverTheLimit() {
        Game game = game();

        game.pressRightButton(at(0, 0));
        game.pressRightButton(at(2, 0));
        game.pressRightButton(at(1, 0));   // limit = 2 bombs, rejected

        assertThat(events).containsExactly("flag 0,0", "flag 2,0");
    }

    /** Verifies that the loss event is reported exactly once.*/
    @TmsLink("REQ-066")
    @Test
    @Story("Game completion events")
    @DisplayName("Should report game loss exactly once")
    @Description(
            "Verifies that clicking a bomb reports the LOST_BOMB result "
                    + "once and subsequent clicks after game completion "
                    + "do not produce additional events."
    )
    void shouldReportLossOnlyOnce() {
        Game game = game();

        game.pressLeftButton(at(1, 1));
        game.pressLeftButton(at(0, 0));    // bomb
        game.pressLeftButton(at(1, 0));    // ignored: game is over

        assertThat(events)
                .containsExactly("started 1,1", "finished LOST_BOMB");
    }

    /** Verifies that the victory event is reported after game start.
     */
    @TmsLink("REQ-066")
    @Test
    @Story("Game completion events")
    @DisplayName("Should report victory after game start")
    @Description(
            "Verifies that opening the only safe cells through flood fill "
                    + "reports the game start event followed by the WON result."
    )
    void shouldReportWinAfterStart() {
        Game game = TestBoards.game(recorder, "*...");

        game.pressLeftButton(at(3, 0));    // flood fill opens every safe cell

        assertThat(events).containsExactly("started 3,0", "finished WON");
    }

    /** Verifies that timeout is reported exactly once.*/
    @TmsLink("REQ-066")
    @Test
    @Story("Game completion events")
    @DisplayName("Should report timeout exactly once")
    @Description(
            "Verifies that triggering timeout multiple times "
                    + "produces only one TIMEOUT completion event."
    )
    void shouldReportTimeoutOnlyOnce() {
        Game game = game();

        game.pressLeftButton(at(1, 1));
        game.timeout();
        game.timeout();

        assertThat(events)
                .containsExactly("started 1,1", "finished TIMEOUT");
    }

    /** Verifies that timeout before the first click does not produce events.
     */
    @TmsLink("REQ-066")
    @Test
    @Story("Game completion events")
    @DisplayName("Should not report timeout before the first click")
    @Description(
            "Verifies that triggering timeout before the game starts "
                    + "does not produce any game events."
    )
    void shouldNotReportTimeoutBeforeFirstClick() {
        Game game = game();

        game.timeout();

        assertThat(events).isEmpty();
    }
}

