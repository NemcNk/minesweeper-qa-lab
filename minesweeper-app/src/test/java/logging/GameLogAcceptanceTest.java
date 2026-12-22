package logging;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import core.Game;
import model.Coord;
import model.Difficulty;
import support.RecordingLogger;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Acceptance tests verifying that game events are correctly logged
 * during a game session.
 * Tests cover logging of game start, flag placement, flag removal,
 * and game completion events.
 */
@Epic("Game")
@Feature("Logging")
@Story("Acceptance criteria")
@Severity(SeverityLevel.NORMAL)
@Tag("Integration")
class GameLogAcceptanceTest {

    @TmsLink("REQ-066")
    @Test
    @DisplayName("AC-1: first move, flag placed, flag removed and completion give four entries")
    void fourEntries() {
        RecordingLogger recorder = new RecordingLogger();
        Game game = new Game(Difficulty.EASY.createConfig(),
                new GameEventLogger(recorder, Difficulty.EASY));

        game.pressLeftButton(new Coord(0, 0));
        Coord closed = firstClosed(game);
        game.pressRightButton(closed);
        game.pressRightButton(closed);
        game.timeout();

        assertThat(recorder.lines).hasSize(4);
        assertThat(recorder.lines.get(0)).contains("Game started", "EASY", "(0, 0)");
        assertThat(recorder.lines.get(1)).contains("Flag placed");
        assertThat(recorder.lines.get(2)).contains("Flag removed");
        assertThat(recorder.lines.get(3)).contains("Game finished", "TIMEOUT");
    }

    /**
     * Finds and returns the first closed cell in the game field.
     * The search is performed row by row, from top to bottom and from left to right.
     *
     * @param game the game whose field is searched
     * @return the coordinates of the first cell with the {@code CLOSED} state
     * @throws IllegalStateException if no closed cell is found
     */
    private static Coord firstClosed(Game game) {
        for (int y = 0; y < game.getRows(); y++) {
            for (int x = 0; x < game.getColumns(); x++) {
                Coord coord = new Coord(x, y);
                if (game.getCell(coord).getState() == model.CellState.CLOSED) {
                    return coord;
                }
            }
        }
        throw new IllegalStateException("No closed cell");
    }
}
