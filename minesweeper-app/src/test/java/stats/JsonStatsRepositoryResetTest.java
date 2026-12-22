package stats;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import model.Difficulty;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import support.RecordingLogger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.OptionalInt;

import static org.assertj.core.api.Assertions.assertThat;

/** Unit tests for {@link JsonStatsRepository#reset()}.
 *
 * <p>Verifies that resetting the repository clears statistics
 * from memory and persistent storage, preserves repository
 * usability and handles file-related errors correctly.
 *
 * <p>Also verifies temporary file cleanup, damaged file backup
 * preservation and logging of failed save operations.
 */
@Epic("Game")
@Feature("Statistics")
@Severity(SeverityLevel.NORMAL)
@Tag("Unit")
class JsonStatsRepositoryResetTest {

    /** Temporary directory used for repository files during tests. */
    @TempDir
    Path dir;

    /** Test logger that records messages for verification. */
    private final RecordingLogger logger = new RecordingLogger();

    /** Returns the path to the statistics file in the temporary directory.
     *
     * @return statistics file path
     */
    private Path file() {
        return dir.resolve("statistics.json");
    }

    /** Opens a repository using the temporary statistics file
     * and the recording logger.
     *
     * @return initialized JSON statistics repository
     */
    private JsonStatsRepository open() {
        return new JsonStatsRepository(file(), logger);
    }

    private boolean hasCorruptBackup() throws IOException {
        try (var files = Files.list(dir)) {
            return files.anyMatch(path ->
                    path.getFileName().toString()
                            .startsWith("statistics.json.corrupt.")
            );
        }
    }

    @TmsLink("REQ-047")
    @Test
    @DisplayName("Should clear statistics for every difficulty")
    @Story("Statistics reset")
    @Description(
            "Verifies that resetting the repository clears "
                    + "all recorded wins and losses for every "
                    + "available difficulty level in memory."
    )
    void resetClearsEveryDifficulty() {

        JsonStatsRepository repository = open();

        repository.recordWin(Difficulty.EASY, 30);
        repository.recordLoss(Difficulty.EASY);
        repository.recordWin(Difficulty.GOD, 3000);
        repository.recordLoss(Difficulty.HARD);

        repository.reset();

        for (Difficulty difficulty : Difficulty.values()) {
            assertThat(repository.get(difficulty))
                    .isEqualTo(DifficultyStats.EMPTY);
        }
    }

    @TmsLink("REQ-047")
    @TmsLink("REQ-048")
    @Test
    @DisplayName("REQ-047 AC-2, REQ-048 AC-2: Should persist reset results in the statistics file")
    @Story("Statistics persistence")
    @Description(
            "Verifies that resetting the repository is persisted "
                    + "to the JSON file and that a newly opened "
                    + "repository restores empty statistics "
                    + "for every difficulty without logging errors."
    )
    void resetIsStoredInTheFile() {

        JsonStatsRepository repository = open();

        repository.recordWin(Difficulty.EASY, 30);
        repository.recordLoss(Difficulty.MEDIUM);
        repository.reset();

        // A new instance reads the file again, as after an application restart.
        JsonStatsRepository reopened = open();

        for (Difficulty difficulty : Difficulty.values()) {
            assertThat(reopened.get(difficulty))
                    .isEqualTo(DifficultyStats.EMPTY);
        }

        assertThat(logger.lines).isEmpty();
    }

    @TmsLink("REQ-047")
    @Test
    @DisplayName("Should start recording results from zero after reset")
    @Story("Statistics reset")
    @Description(
            "Verifies that wins, losses and best completion time "
                    + "are reset and that subsequent results are "
                    + "recorded independently of previous statistics."
    )
    void resultsAfterResetStartFromZero() {

        JsonStatsRepository repository = open();

        repository.recordWin(Difficulty.EASY, 10);
        repository.recordWin(Difficulty.EASY, 20);
        repository.reset();
        repository.recordLoss(Difficulty.EASY);

        DifficultyStats easy = open().get(Difficulty.EASY);

        assertThat(easy.wins()).isEqualTo(0);
        assertThat(easy.losses()).isEqualTo(1);
        assertThat(easy.bestTimeSeconds()).isEqualTo(OptionalInt.empty());
    }

    @TmsLink("REQ-040")
    @TmsLink("REQ-047")
    @Test
    @DisplayName("Should calculate a new best time after reset")
    @Story("Best completion time")
    @Description(
            "Verifies that resetting the repository removes "
                    + "the previous best completion time and that "
                    + "a subsequent slower win becomes the new best time."
    )
    void bestTimeStartsAgainAfterReset() {

        JsonStatsRepository repository = open();

        repository.recordWin(Difficulty.EASY, 10);
        repository.reset();
        // Slower than the deleted record: it must become the new best time.
        repository.recordWin(Difficulty.EASY, 50);

        assertThat(open().get(Difficulty.EASY).bestTimeSeconds())
                .isEqualTo(OptionalInt.of(50));
    }

    @TmsLink("REQ-047")
    @Test
    @DisplayName("Should write a valid file when resetting an empty repository")
    @Story("Statistics persistence")
    @Description(
            "Verifies that resetting a repository without previous "
                    + "statistics creates a valid JSON file, preserves "
                    + "empty statistics and does not produce log messages."
    )
    void resetWithoutAnyDataWritesAValidFile() throws IOException {

        JsonStatsRepository repository = open();

        repository.reset();

        assertThat(Files.exists(file())).isTrue();
        assertThat(open().get(Difficulty.EASY))
                .isEqualTo(DifficultyStats.EMPTY);
        assertThat(logger.lines).isEmpty();
    }

    @Test
    @DisplayName("Should remove temporary files after reset")
    @Story("Statistics file management")
    @Description(
            "Verifies that resetting the repository leaves no "
                    + "temporary files behind and preserves only "
                    + "the main statistics JSON file."
    )
    void resetLeavesNoTemporaryFilesBehind() throws IOException {

        JsonStatsRepository repository = open();

        repository.recordLoss(Difficulty.EASY);
        repository.reset();

        try (var files = Files.list(dir)) {
            assertThat(files.map(path -> path.getFileName().toString())
                    .toList())
                    .containsExactly("statistics.json");
        }
    }

    @TmsLink("REQ-050")
    @Test
    @DisplayName("Should preserve backup of damaged file after reset")
    @Story("Statistics recovery")
    @Description(
            "Verifies that opening a repository with damaged JSON "
                    + "creates a backup of the corrupted file, logs "
                    + "a warning and allows reset without destroying "
                    + "the backup or producing additional warnings."
    )
    void resetAfterDamagedFileKeepsTheBackup() throws IOException {

        Files.writeString(file(), "{ not json");

        JsonStatsRepository repository = open();

        // Opening moved the damaged file aside and logged a warning.
        assertThat(logger.lines).hasSize(1);

        repository.reset();

        assertThat(hasCorruptBackup()).isTrue();
        assertThat(open().get(Difficulty.EASY))
                .isEqualTo(DifficultyStats.EMPTY);

        // Only the warning from the first opening: the new file is valid.
        assertThat(logger.lines).hasSize(1);
    }

    @TmsLink("REQ-053")
    @Test
    @DisplayName("Should clear memory and log error when reset save fails")
    @Story("Statistics error handling")
    @Description(
            "Verifies that when saving reset statistics fails because "
                    + "the parent path is not a directory, in-memory "
                    + "statistics are still cleared and the error "
                    + "is recorded by the logger."
    )
    void failedSaveDuringResetIsLoggedAndMemoryIsStillCleared()
            throws IOException {

        // The parent "directory" is a regular file, so saving always fails.
        Path blocker = dir.resolve("blocker");
        Files.writeString(blocker, "x");

        JsonStatsRepository repository = new JsonStatsRepository(
                blocker.resolve("statistics.json"), logger
        );

        repository.recordWin(Difficulty.EASY, 5);
        repository.reset();

        assertThat(repository.get(Difficulty.EASY))
                .isEqualTo(DifficultyStats.EMPTY);
        assertThat(logger.lines).hasSize(2);
        assertThat(logger.lines.get(1)).startsWith("ERROR");
    }
}
