package session;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import model.GameState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Unit tests for {@link GameResult}.
 *
 * <p>Verifies game result initialization, validation of finished
 * game states, elapsed time constraints and support for all
 * possible finished game outcomes.
 */
@Epic("Game")
@Feature("Session Management")
@Severity(SeverityLevel.CRITICAL)
@Tag("Unit")
class GameResultTest {

    /** Verifies that a null game state is rejected.
     */
    @Test
    @Story("Result validation")
    @DisplayName("Should reject a null game state")
    @Description(
            "Verifies that creating a GameResult with a null "
                    + "game state throws NullPointerException."
    )
    void shouldThrowExceptionWhenStateIsNull() {
        assertThrows(
                NullPointerException.class,
                () -> new GameResult(null, 10)
        );
    }

    /** Verifies that a result cannot be created for
     * a game that is still in progress.
     */
    @Test
    @Story("Result validation")
    @DisplayName("Should reject a result for a game that is still in progress")
    @Description(
            "Verifies that creating a GameResult with the PLAYING "
                    + "state throws IllegalArgumentException because "
                    + "the game has not finished."
    )
    void shouldThrowExceptionWhenGameIsPlaying() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new GameResult(GameState.PLAYING, 10)
        );
    }

    /** Verifies that negative elapsed time is rejected.
     */
    @TmsLink("REQ-029")
    @Test
    @Story("Elapsed time validation")
    @DisplayName("Should reject negative elapsed time")
    @Description(
            "Verifies that creating a GameResult with negative "
                    + "elapsed seconds throws IllegalArgumentException."
    )
    void shouldThrowExceptionWhenElapsedSecondsIsNegative() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new GameResult(GameState.WON, -1)
        );
    }

    /** Verifies that zero elapsed seconds is a valid value.
     */
    @TmsLink("REQ-029")
    @Test
    @Story("Result initialization")
    @DisplayName("Should allow zero elapsed seconds")
    @Description(
            "Verifies that a GameResult can be created with "
                    + "zero elapsed seconds and correctly preserves "
                    + "the game state and elapsed time."
    )
    void shouldAllowZeroElapsedSeconds() {
        GameResult result = new GameResult(GameState.WON, 0);

        assertEquals(GameState.WON, result.state());
        assertEquals(0, result.elapsedSeconds());
    }

    /** Verifies that all finished game states are accepted.
     */
    @Test
    @Story("Finished game states")
    @DisplayName("Should accept all finished game states")
    @Description(
            "Verifies that GameResult accepts every finished "
                    + "game state except PLAYING without throwing "
                    + "an exception."
    )
    void shouldAllowAllFinishedGameStates() {
        for (GameState state : GameState.values()) {
            if (state != GameState.PLAYING) {
                assertDoesNotThrow(
                        () -> new GameResult(state, 10)
                );
            }
        }
    }
}

