package stats;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import model.Difficulty;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import support.RecordingLogger;

import java.io.IOException;
import java.nio.file.CopyOption;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.OptionalInt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit tests for failure handling in {@link JsonStatsRepository}.
 *
 * <p>Verifies error reporting, corrupted file recovery,
 * persistence behavior and repository stability when
 * filesystem operations fail.
 *
 * <p>Ensures that storage failures do not cause the game
 * to crash and that valid statistics remain accessible
 * whenever possible.
 */
@Epic("Game")
@Feature("Statistics")
@Severity(SeverityLevel.NORMAL)
@Tag("Unit")
class JsonStatsRepositoryRobustnessTest {

    @TempDir
    Path dir;

    private final RecordingLogger recorder = new RecordingLogger();

    /**
     * Returns the path to the statistics file in the temporary directory.
     *
     * @return statistics file path
     */
    private Path file() {
        return dir.resolve("statistics.json");
    }

    private static final class FailingMoveOperations
            implements StatsFileOperations {

        @Override
        public void move(
                Path source,
                Path target,
                CopyOption... options
        ) throws IOException {
            throw new FileSystemException(
                    source.toString(),
                    target.toString(),
                    "Simulated move failure"
            );
        }
    }

    @Test
    @DisplayName("Should locate default statistics file inside user home")
    @Story("Statistics file configuration")
    @Description(
            "Verifies that the default statistics file is located "
                    + "inside the user's home directory, in the "
                    + ".minesweeper-qa-lab directory, with the expected "
                    + "file name."
    )
    void defaultFileIsInsideUserHome() {

        Path path = JsonStatsRepository.defaultFile();

        assertThat(path.getFileName().toString())
                .isEqualTo("statistics.json");
        assertThat(path.getParent().getFileName().toString())
                .isEqualTo(".minesweeper-qa-lab");
        assertThat(path.startsWith(Path.of(System.getProperty("user.home"))))
                .isTrue();;
    }

    @Test
    @DisplayName("Should reject path without parent directory")
    @Story("Statistics file configuration")
    @Description(
            "Verifies that creating a repository with a filesystem "
                    + "root path, which has no parent directory, "
                    + "throws IllegalArgumentException."
    )
    void pathWithoutParentIsRejected() {

        Path root = dir.toAbsolutePath().getRoot();

        assertThatThrownBy(() -> new JsonStatsRepository(root, recorder))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Should report damaged statistics file as warning")
    @Story("Statistics error handling")
    @Description(
            "Verifies that opening a repository containing invalid "
                    + "JSON reports a warning through the logger "
                    + "instead of terminating the application."
    )
    void damagedFileIsReportedAsWarning() throws IOException {

        Files.writeString(file(), "{not json");

        new JsonStatsRepository(file(), recorder);

        assertThat(recorder.lines).hasSize(1);
        assertThat(recorder.lines.get(0))
                .startsWith("WARNING Cannot read statistics from");
    }

    @Test
    @DisplayName("Should not log errors when reading a valid file")
    @Story("Statistics persistence")
    @Description(
            "Verifies that a valid statistics file can be written "
                    + "and subsequently reopened without producing "
                    + "warning or error log messages."
    )
    void validFileLogsNothing() {

        new JsonStatsRepository(file(), recorder).recordLoss(Difficulty.EASY);
        new JsonStatsRepository(file(), recorder);

        assertThat(recorder.lines).isEmpty();
    }

    @Test
    @DisplayName("Should discard partially loaded statistics after read failure")
    @Story("Statistics recovery")
    @Description(
            "Verifies that when one difficulty entry contains invalid "
                    + "data, previously parsed entries are not retained "
                    + "as partially loaded statistics."
    )
    void partiallyReadFileDoesNotLeaveHalfLoadedStats() throws IOException {

        // EASY is valid, MEDIUM is damaged: nothing must be kept
        Files.writeString(file(), """
                {"version":1,"stats":{
                "EASY":{"wins":5,"losses":1,"bestTimeSeconds":20},
                "MEDIUM":{"wins":"x","losses":0}}}
                """);

        JsonStatsRepository repository =
                new JsonStatsRepository(file(), recorder);

        assertThat(repository.get(Difficulty.EASY))
                .isEqualTo(DifficultyStats.EMPTY);
    }

    @Test
    @DisplayName("Should preserve valid statistics for other difficulties")
    @Story("Statistics recovery")
    @Description(
            "Verifies that valid statistics stored for a difficulty "
                    + "are correctly restored, including win count, "
                    + "loss count and best completion time."
    )
    void validEntriesOfAnotherDifficultyAreKept() throws IOException {

        Files.writeString(file(), """
                {"version":1,"stats":{
                "HARD":{"wins":2,"losses":3,"bestTimeSeconds":77}}}
                """);

        DifficultyStats hard = new JsonStatsRepository(file(), recorder)
                .get(Difficulty.HARD);

        assertThat(hard.wins()).isEqualTo(2);
        assertThat(hard.losses()).isEqualTo(3);
        assertThat(hard.bestTimeSeconds()).isEqualTo(OptionalInt.of(77));
    }

    @Test
    @DisplayName("Should log failed save without throwing exception")
    @Story("Statistics error handling")
    @Description(
            "Verifies that a filesystem failure during statistics "
                    + "saving is logged without throwing an exception "
                    + "and that the recorded result remains available "
                    + "in memory for the current session."
    )
    void failedSaveIsLoggedAndDoesNotThrow() throws IOException {

        // "blocker" is a regular file, so its "directory" cannot be created
        Path blocker = dir.resolve("blocker");
        Files.writeString(blocker, "x");

        JsonStatsRepository repository = new JsonStatsRepository(
                blocker.resolve("statistics.json"), recorder);

        repository.recordLoss(Difficulty.EASY);

        // the result is still available in memory for this session
        assertThat(repository.get(Difficulty.EASY).losses()).isEqualTo(1);
        assertThat(recorder.lines).hasSize(1);
        assertThat(recorder.lines.get(0))
                .startsWith("ERROR Cannot save statistics to");
    }

    @Test
    @DisplayName("Should log failure to move damaged file without throwing exception")
    @Story("Statistics recovery")
    @Description(
            "Verifies that a failure to move a damaged statistics file "
                    + "is logged without throwing an exception."
    )
    void failureToMoveDamagedFileAsideIsLoggedAndDoesNotThrow()
            throws IOException {

        Files.writeString(file(), "{not json");

        JsonStatsRepository repository = new JsonStatsRepository(
                file(),
                recorder,
                new FailingMoveOperations()
        );

        assertThat(repository.get(Difficulty.EASY))
                .isEqualTo(DifficultyStats.EMPTY);

        assertThat(recorder.lines).hasSize(2);
        assertThat(recorder.lines.get(0))
                .startsWith("WARNING Cannot read statistics from");
        assertThat(recorder.lines.get(1))
                .startsWith("WARNING Cannot move the damaged file aside");

        assertThat(file()).exists();
    }
}

