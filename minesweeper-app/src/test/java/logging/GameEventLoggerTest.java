package logging;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import model.Coord;
import model.Difficulty;
import model.GameState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import support.RecordingLogger;

import static org.assertj.core.api.Assertions.assertThat;

/** Unit tests for {@link GameEventLogger}.
 *
 * <p>Verifies logging of game lifecycle events and flag operations,
 * including their severity levels and message formatting.
 */
@Epic("Game")
@Feature("Event Logging")
@Severity(SeverityLevel.NORMAL)
@Tag("Unit")
class GameEventLoggerTest {

    private final RecordingLogger recorder = new RecordingLogger();
    private final GameEventLogger logger =
            new GameEventLogger(recorder, Difficulty.EASY);

    /** Verifies that starting a game is logged at INFO level
     * with the selected difficulty and first click coordinates.
     */
    @TmsLink("REQ-066")
    @Test
    @Story("Game lifecycle logging")
    @DisplayName("Should log game start at INFO level")
    @Description(
            "Verifies that a game start event produces exactly "
                    + "one INFO log message containing the difficulty "
                    + "and first click coordinates."
    )
    void startIsLoggedAtInfo() {

        logger.gameStarted(new Coord(3, 4));

        assertThat(recorder.lines).containsExactly(
                "INFO Game started: difficulty=EASY, firstClick=(3, 4)"
        );
    }

    /** Verifies that placing and removing flags are logged
     * at DEBUG level with the corresponding cell coordinates.
     */
    @TmsLink("REQ-066")
    @Test
    @Story("Flag operation logging")
    @DisplayName("Should log flag placement and removal at DEBUG level")
    @Description(
            "Verifies that flag placement and removal produce "
                    + "the corresponding DEBUG log messages "
                    + "with the correct cell coordinates."
    )
    void flagsAreLoggedAtDebug() {

        logger.flagToggled(new Coord(0, 1), true);
        logger.flagToggled(new Coord(0, 1), false);

        assertThat(recorder.lines).containsExactly(
                "DEBUG Flag placed: difficulty=EASY, cell=(0, 1)",
                "DEBUG Flag removed: difficulty=EASY, cell=(0, 1)"
        );
    }

    /** Verifies that finishing a game is logged at INFO level
     * with the final game state.
     */
    @TmsLink("REQ-066")
    @Test
    @Story("Game lifecycle logging")
    @DisplayName("Should log game completion at INFO level")
    @Description(
            "Verifies that a game finish event produces exactly "
                    + "one INFO log message containing the difficulty "
                    + "and final game result."
    )
    void finishIsLoggedAtInfo() {

        logger.gameFinished(GameState.LOST_BOMB);

        assertThat(recorder.lines).containsExactly(
                "INFO Game finished: difficulty=EASY, result=LOST_BOMB"
        );
    }
}

