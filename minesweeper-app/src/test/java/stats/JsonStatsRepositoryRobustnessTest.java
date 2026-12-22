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
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.CopyOption;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.OptionalInt;
import java.util.stream.Stream;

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

    /** Temporary directory used for repository files during tests. */
    @TempDir
    Path dir;

    /** Test logger that records messages for verification. */
    private final RecordingLogger recorder = new RecordingLogger();

    /** Returns the path to the statistics file in the temporary directory.
     *
     * @return statistics file path
     */
    private Path file() {
        return dir.resolve("statistics.json");
    }

    /** Checks whether a backup of the corrupted statistics file exists.
     *
     * @return true if at least one corrupted backup exists
     * @throws IOException if directory contents cannot be read
     */
    private boolean hasCorruptBackup() throws IOException {

        try (Stream<Path> files = Files.list(dir)) {
            return files.anyMatch(path ->
                    path.getFileName().toString()
                            .startsWith("statistics.json.corrupt.")
            );
        }
    }


    /** Simulates an atomic move failure and records both move attempts.
     *
     * <p>The second attempt delegates to the real filesystem operation.
     */
    private static final class AtomicMoveFallbackOperations
            implements StatsFileOperations {

        private int moveAttempts;

        private CopyOption[] firstMoveOptions;

        private CopyOption[] secondMoveOptions;

        /**
         * Performs a simulated atomic move failure on the first attempt.
         *
         * @param source source file
         * @param target destination file
         * @param options move options
         * @throws IOException if the move fails
         */
        @Override
        public void move(
                Path source,
                Path target,
                CopyOption... options
        ) throws IOException {

            moveAttempts++;

            if (moveAttempts == 1) {
                firstMoveOptions = options.clone();

                throw new AtomicMoveNotSupportedException(
                        source.toString(),
                        target.toString(),
                        "Atomic move is not supported"
                );
            }

            secondMoveOptions = options.clone();
            Files.move(source, target, options);
        }
    }

    /** Captures the temporary file path and simulates a move failure.
     */
    private static final class CapturingFailingMoveOperations
            implements StatsFileOperations {

        private Path temporaryFile;

        /** Captures the source path and throws a simulated filesystem error.
         *
         * @param source source file
         * @param target destination file
         * @param options move options
         * @throws IOException always, to simulate a move failure
         */
        @Override
        public void move(
                Path source,
                Path target,
                CopyOption... options
        ) throws IOException {

            temporaryFile = source;

            throw new FileSystemException(
                    source.toString(),
                    target.toString(),
                    "Simulated move failure"
            );
        }
    }

    /** Simulates a failure for all move operations.
     */
    private static final class FailingMoveOperations
            implements StatsFileOperations {

        /** Throws an exception instead of moving the file.
         *
         * @param source source file
         * @param target destination file
         * @param options move options
         * @throws IOException always, to simulate a move failure
         */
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

    @TmsLink("REQ-048")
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
                .isTrue();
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

    @TmsLink("REQ-050")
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

        new JsonStatsRepository(file(), recorder)
                .recordLoss(Difficulty.EASY);

        new JsonStatsRepository(file(), recorder);

        assertThat(recorder.lines).isEmpty();
    }

    @TmsLink("REQ-051")
    @Test
    @DisplayName("Should restore valid entries when another entry is corrupted")
    @Story("Statistics recovery")
    @Description(
            "Verifies that valid difficulty statistics are restored "
                    + "even when another difficulty entry contains "
                    + "invalid data. The corrupted original file "
                    + "must be preserved as a backup."
    )
    void partiallyDamagedFileRestoresValidEntries() throws IOException {

        Files.writeString(file(), """
                {"version":1,"stats":{
                "EASY":{"wins":5,"losses":1,"bestTimeSeconds":20},
                "MEDIUM":{"wins":"x","losses":0},
                "HARD":{"wins":10,"losses":3,"bestTimeSeconds":45}}}
                """);

        JsonStatsRepository repository =
                new JsonStatsRepository(file(), recorder);

        DifficultyStats easy = repository.get(Difficulty.EASY);
        DifficultyStats medium = repository.get(Difficulty.MEDIUM);
        DifficultyStats hard = repository.get(Difficulty.HARD);

        assertThat(easy.wins()).isEqualTo(5);
        assertThat(easy.losses()).isEqualTo(1);
        assertThat(easy.bestTimeSeconds())
                .isEqualTo(OptionalInt.of(20));

        assertThat(medium).isEqualTo(DifficultyStats.EMPTY);

        assertThat(hard.wins()).isEqualTo(10);
        assertThat(hard.losses()).isEqualTo(3);
        assertThat(hard.bestTimeSeconds())
                .isEqualTo(OptionalInt.of(45));

        assertThat(hasCorruptBackup()).isTrue();

        assertThat(recorder.lines).hasSize(1);
        assertThat(recorder.lines.get(0))
                .startsWith(
                        "WARNING Skipping invalid statistics entry for MEDIUM"
                );
    }

    @TmsLink("REQ-050")
    @TmsLink("REQ-051")
    @Test
    @DisplayName("Should return empty statistics when all entries are corrupted")
    @Story("Statistics recovery")
    @Description(
            "Verifies that when all difficulty entries contain invalid "
                    + "data, the repository starts with empty statistics "
                    + "and preserves the original file as a backup."
    )
    void allDamagedEntriesProduceEmptyStatistics() throws IOException {

        Files.writeString(file(), """
                {"version":1,"stats":{
                "EASY":{"wins":"invalid","losses":0},
                "MEDIUM":{"wins":2,"losses":"invalid"},
                "HARD":{"wins":-1,"losses":0}}}
                """);

        JsonStatsRepository repository =
                new JsonStatsRepository(file(), recorder);

        for (Difficulty difficulty : Difficulty.values()) {
            assertThat(repository.get(difficulty))
                    .isEqualTo(DifficultyStats.EMPTY);
        }

        assertThat(hasCorruptBackup()).isTrue();

        assertThat(recorder.lines).hasSize(3);
    }

    @TmsLink("REQ-051")
    @Test
    @DisplayName("Should allow missing difficulty entries without recovery")
    @Story("Statistics recovery")
    @Description(
            "Verifies that missing difficulty entries are treated "
                    + "as empty statistics rather than corrupted data "
                    + "and do not trigger backup creation."
    )
    void missingDifficultyEntryDoesNotTriggerRecovery()
            throws IOException {

        Files.writeString(file(), """
                {"version":1,"stats":{
                "EASY":{"wins":5,"losses":1,"bestTimeSeconds":20}}}
                """);

        JsonStatsRepository repository =
                new JsonStatsRepository(file(), recorder);

        assertThat(repository.get(Difficulty.EASY).wins())
                .isEqualTo(5);

        assertThat(repository.get(Difficulty.MEDIUM))
                .isEqualTo(DifficultyStats.EMPTY);

        assertThat(repository.get(Difficulty.HARD))
                .isEqualTo(DifficultyStats.EMPTY);

        assertThat(hasCorruptBackup()).isFalse();
        assertThat(recorder.lines).isEmpty();
    }

    @TmsLink("REQ-051")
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

    @TmsLink("REQ-053")
    @Test
    @DisplayName("AC-2: Should log failed save without throwing exception")
    @Story("Statistics error handling")
    @Description(
            "Verifies that a filesystem failure during statistics "
                    + "saving is logged without throwing an exception "
                    + "and that the recorded result remains available "
                    + "in memory for the current session."
    )
    void failedSaveIsLoggedAndDoesNotThrow() throws IOException {

        Path blocker = dir.resolve("blocker");
        Files.writeString(blocker, "x");

        JsonStatsRepository repository = new JsonStatsRepository(
                blocker.resolve("statistics.json"), recorder);

        repository.recordLoss(Difficulty.EASY);

        assertThat(repository.get(Difficulty.EASY).losses()).isEqualTo(1);
        assertThat(recorder.lines).hasSize(1);
        assertThat(recorder.lines.get(0))
                .startsWith("ERROR Cannot save statistics to");
    }

    @TmsLink("REQ-053")
    @Test
    @DisplayName("Should fall back to regular move when atomic move is unsupported")
    @Story("Statistics persistence")
    @Description(
            "Verifies that the repository retries file replacement "
                    + "using REPLACE_EXISTING when the filesystem does "
                    + "not support atomic moves. Also verifies that "
                    + "the existing statistics file is successfully replaced."
    )
    void unsupportedAtomicMoveFallsBackToRegularMove()
            throws IOException {

        Files.writeString(file(), """
                {"version":1,"stats":{
                "EASY":{"wins":2,"losses":0,"bestTimeSeconds":30}}}
                """);

        AtomicMoveFallbackOperations operations =
                new AtomicMoveFallbackOperations();

        JsonStatsRepository repository = new JsonStatsRepository(
                file(),
                recorder,
                operations
        );

        repository.recordLoss(Difficulty.EASY);

        assertThat(operations.moveAttempts).isEqualTo(2);

        assertThat(operations.firstMoveOptions)
                .contains(StandardCopyOption.ATOMIC_MOVE);

        assertThat(operations.secondMoveOptions)
                .contains(StandardCopyOption.REPLACE_EXISTING);

        assertThat(file()).exists();

        JsonStatsRepository restored =
                new JsonStatsRepository(file(), recorder);

        assertThat(restored.get(Difficulty.EASY).wins()).isEqualTo(2);
        assertThat(restored.get(Difficulty.EASY).losses()).isEqualTo(1);
        assertThat(restored.get(Difficulty.EASY).bestTimeSeconds())
                .isEqualTo(OptionalInt.of(30));

        assertThat(recorder.lines).isEmpty();
    }

    @TmsLink("REQ-053")
    @Test
    @DisplayName("Should delete temporary file when move operation fails")
    @Story("Statistics error handling")
    @Description(
            "Verifies that the temporary statistics file is deleted "
                    + "when replacing the target file fails. Also "
                    + "verifies that the failure is logged and does "
                    + "not interrupt the current game session."
    )
    void temporaryFileIsDeletedWhenMoveFails() {

        CapturingFailingMoveOperations operations =
                new CapturingFailingMoveOperations();

        JsonStatsRepository repository = new JsonStatsRepository(
                file(),
                recorder,
                operations
        );

        repository.recordLoss(Difficulty.EASY);

        assertThat(operations.temporaryFile).isNotNull();
        assertThat(operations.temporaryFile).doesNotExist();

        assertThat(repository.get(Difficulty.EASY).losses())
                .isEqualTo(1);

        assertThat(recorder.lines).hasSize(1);
        assertThat(recorder.lines.get(0))
                .startsWith("ERROR Cannot save statistics to");

        assertThat(file()).doesNotExist();
    }

    @TmsLink("REQ-050")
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


