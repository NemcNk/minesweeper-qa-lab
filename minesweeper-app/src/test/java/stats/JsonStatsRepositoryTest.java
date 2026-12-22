package stats;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.nio.file.*;
import java.util.OptionalInt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit tests for {@link JsonStatsRepository}.
 *
 * <p>Verifies JSON statistics persistence, restoration,
 * file format stability, data validation and recovery
 * from corrupted or incomplete files.
 *
 * <p>Also checks directory creation, temporary file cleanup,
 * constructor behavior and rejection of invalid statistics.
 */
@Epic("Game")
@Feature("Statistics")
@Severity(SeverityLevel.NORMAL)
@Tag("Unit")
class JsonStatsRepositoryTest {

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

    /** Returns the path to a backup of a corrupted statistics file.
     *
     * <p>Searches for a file whose name starts with
     * {@code statistics.json.corrupt.}.
     *
     * @return path to the corrupted file backup, or the expected backup
     *         path if no backup exists
     * @throws IllegalStateException if the backup directory cannot be listed
     */
    private Path backup() {
        try (var files = Files.list(dir)) {
            return files
                    .filter(path -> path.getFileName().toString()
                            .startsWith("statistics.json.corrupt."))
                    .findFirst()
                    .orElse(dir.resolve("statistics.json.corrupt"));
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Cannot list backup files", e
            );
        }
    }

    /** Opens a repository using the temporary statistics file
     * and the recording logger.
     *
     * @return initialized JSON statistics repository
     */
    private JsonStatsRepository open() {
        return new JsonStatsRepository(file(), logger);
    }

    /** Test implementation of filesystem operations.
     *
     * <p>Simulates a specified number of move failures before
     * allowing the operation to complete successfully.
     */
    private static final class TestFileOperations
            implements StatsFileOperations {

        /** Number of failed move attempts before success. */
        private final int failuresBeforeSuccess;

        /** Exception thrown during simulated failures. */
        private final IOException exception;

        /** Number of move attempts performed. */
        private int attempts;

        /** Creates filesystem operations with simulated failures.
         *
         * @param failuresBeforeSuccess number of failed attempts
         * @param exception exception to throw during failed attempts
         */
        private TestFileOperations(
                int failuresBeforeSuccess,
                IOException exception
        ) {
            this.failuresBeforeSuccess = failuresBeforeSuccess;
            this.exception = exception;
        }

        /** Moves a file or simulates a filesystem failure.
         *
         * @param source source file
         * @param target destination file
         * @param options move options
         * @throws IOException if the configured failure occurs
         */
        @Override
        public void move(
                Path source,
                Path target,
                CopyOption... options
        ) throws IOException {

            attempts++;

            if (attempts <= failuresBeforeSuccess) {
                throw exception;
            }

            Files.move(source, target, options);
        }

        /** Returns the number of attempted move operations.
         *
         * @return number of move attempts
         */
        private int attempts() {
            return attempts;
        }
    }

    @TmsLink("REQ-049")
    @Test
    @DisplayName("AC-1, AC-2: Should start empty without a file and create it on the first write")
    @Story("Statistics initialization")
    @Description(
            "Verifies that a repository without an existing "
                    + "statistics file returns empty statistics "
                    + "and does not create a file during initialization."
    )
    void missingFileGivesEmptyStatsAndCreatesNothing() {

        JsonStatsRepository repository = open();

        assertThat(repository.get(Difficulty.EASY))
                .isEqualTo(DifficultyStats.EMPTY);
        assertThat(file()).doesNotExist();
        for (Difficulty difficulty : Difficulty.values()) {
            assertThat(repository.get(difficulty))
                    .isEqualTo(DifficultyStats.EMPTY);
        }

        repository.recordLoss(Difficulty.EASY);

        assertThat(file()).exists();
    }

    @TmsLink("REQ-048")
    @Test
    @DisplayName("AC-1: Should restore statistics after repository restart")
    @Story("Statistics persistence")
    @Description(
            "Verifies that wins, losses and best completion times "
                    + "persist across repository reconstruction "
                    + "and that difficulties without recorded results "
                    + "remain empty."
    )
    void resultsSurviveRestart() {

        JsonStatsRepository first = open();
        first.recordWin(Difficulty.EASY, 50);
        first.recordLoss(Difficulty.EASY);
        first.recordWin(Difficulty.HARD, 99);

        JsonStatsRepository second = open();

        assertThat(second.get(Difficulty.EASY))
                .isEqualTo(first.get(Difficulty.EASY));
        assertThat(second.get(Difficulty.HARD).bestTimeSeconds())
                .isEqualTo(OptionalInt.of(99));
        assertThat(second.get(Difficulty.MEDIUM))
                .isEqualTo(DifficultyStats.EMPTY);
    }

    @TmsLink("REQ-048")
    @Test
    @DisplayName("Should preserve best time after restart")
    @Story("Best completion time")
    @Description(
            "Verifies that a slower win recorded after repository "
                    + "reconstruction increments the win count "
                    + "without replacing the previously stored "
                    + "best completion time."
    )
    void bestTimeStillImprovesOnlyAfterRestart() {

        open().recordWin(Difficulty.EASY, 50);

        // a slower win after a restart must not replace the stored best time
        open().recordWin(Difficulty.EASY, 70);

        DifficultyStats stats =
                open().get(Difficulty.EASY);

        assertThat(stats.wins()).isEqualTo(2);
        assertThat(stats.bestTimeSeconds()).isEqualTo(OptionalInt.of(50));
    }

    @TmsLink("REQ-048")
    @Test
    @DisplayName("Should maintain a stable JSON file format")
    @Story("Statistics file format")
    @Description(
            "Verifies the JSON file version, statistics structure, "
                    + "win count, loss count and best completion time "
                    + "after recording game results."
    )
    void fileFormatIsStable() throws IOException {

        JsonStatsRepository repository = open();
        repository.recordWin(Difficulty.EASY, 30);
        repository.recordLoss(Difficulty.EASY);

        JsonNode root = new ObjectMapper().readTree(file().toFile());

        assertThat(root.path("version").asInt()).isEqualTo(1);
        assertThat(root.at("/stats/EASY/wins").asInt()).isEqualTo(1);
        assertThat(root.at("/stats/EASY/losses").asInt()).isEqualTo(1);
        assertThat(root.at("/stats/EASY/bestTimeSeconds").asInt())
                .isEqualTo(30);
        assertThat(root.at("/stats/HARD/bestTimeSeconds").isNull()).isTrue();
    }

    @TmsLink("REQ-048")
    @TmsLink("REQ-049")
    @Test
    @DisplayName("Should create missing parent directories")
    @Story("Statistics file management")
    @Description(
            "Verifies that the repository automatically creates "
                    + "missing parent directories when saving "
                    + "statistics to a nested file path."
    )
    void createsMissingParentDirectories() {

        Path nested = dir.resolve("a/b/statistics.json");

        new JsonStatsRepository(nested, logger).recordLoss(Difficulty.GOD);

        assertThat(nested).exists();
    }

    @TmsLink("REQ-048")
    @Test
    @DisplayName("Should leave no temporary files after saving")
    @Story("Statistics file management")
    @Description(
            "Verifies that repeated statistics updates do not leave "
                    + "temporary files in the storage directory "
                    + "and that only the main statistics file remains."
    )
    void noTemporaryFilesAreLeftBehind() throws IOException {

        JsonStatsRepository repository = open();
        repository.recordLoss(Difficulty.EASY);
        repository.recordLoss(Difficulty.EASY);

        try (var files = Files.list(dir)) {
            assertThat(files).containsExactly(file());
        }
    }

    @TmsLink("REQ-050")
    @Test
    @DisplayName("Should treat an empty file as empty statistics")
    @Story("Statistics recovery")
    @Description(
            "Verifies that an empty statistics file is interpreted "
                    + "as containing no data, remains in place "
                    + "and does not produce a corrupted file backup."
    )
    void emptyFileMeansNoDataAndIsLeftInPlace() throws IOException {

        Files.writeString(file(), "");

        JsonStatsRepository repository = open();

        assertThat(repository.get(Difficulty.EASY))
                .isEqualTo(DifficultyStats.EMPTY);
        assertThat(file()).exists();
        assertThat(backup()).doesNotExist();
    }

    @TmsLink("REQ-053")
    @Test
    @DisplayName("Should fall back to regular move when atomic move is unsupported")
    @Story("Statistics file management")
    @Description(
            "Verifies that the repository retries file replacement "
                    + "using a regular move when the filesystem "
                    + "does not support atomic moves, successfully "
                    + "saving and restoring the statistics."
    )
    void atomicMoveFallsBackToRegularMove() {

        TestFileOperations operations = new TestFileOperations(
                1,
                new AtomicMoveNotSupportedException(
                        "source",
                        "target",
                        "Atomic move is unsupported"
                )
        );

        JsonStatsRepository repository =
                new JsonStatsRepository(file(), logger, operations);

        repository.recordLoss(Difficulty.EASY);

        assertThat(operations.attempts()).isEqualTo(2);
        assertThat(file()).exists();

        assertThat(open().get(Difficulty.EASY).losses())
                .isEqualTo(1);
    }

    @TmsLink("REQ-052")
    @Test
    @DisplayName("Should log warning for unsupported format version")
    @Story("Statistics file format validation")
    @Description(
            "Verifies that opening a statistics file with an unsupported "
                    + "format version produces a warning through the logger "
                    + "while preserving the original file."
    )
    void unsupportedVersionIsLogged() throws IOException {

        Files.writeString(file(), """
        {"version":99,"stats":{}}
        """);

        open();

        assertThat(logger.lines)
                .anyMatch(line -> line.startsWith(
                        "WARNING Unsupported statistics format in "
                                + file()
                ));
    }

    @TmsLink("REQ-052")
    @Test
    @DisplayName("Should clear previously loaded statistics for unsupported version")
    @Story("Statistics recovery")
    @Description(
            "Verifies that previously loaded statistics are cleared "
                    + "when the repository encounters an unsupported "
                    + "format version during a subsequent loading operation."
    )
    void unsupportedVersionClearsPreviouslyLoadedStats()
            throws Exception {

        Files.writeString(file(), """
        {"version":1,"stats":{
          "EASY":{"wins":3,"losses":1,"bestTimeSeconds":30}
        }}
        """);

        JsonStatsRepository repository = open();

        assertThat(repository.get(Difficulty.EASY).wins())
                .isEqualTo(3);

        Files.writeString(file(), """
        {"version":99,"stats":{}}
        """);

        var load = JsonStatsRepository.class.getDeclaredMethod("load");
        load.setAccessible(true);
        load.invoke(repository);

        assertThat(repository.get(Difficulty.EASY))
                .isEqualTo(DifficultyStats.EMPTY);
    }

    @TmsLink("REQ-052")
    @Test
    @DisplayName("AC-2: Should log warning when saving unsupported format")
    @Story("Statistics error handling")
    @Description(
            "Verifies that attempting to save statistics when the "
                    + "existing file uses an unsupported format version "
                    + "produces a warning and preserves the original "
                    + "file contents without overwriting them."
    )
    void unsupportedVersionSaveIsLogged() throws IOException {

        String content = """
        {"version":99,"stats":{}}
        """;

        Files.writeString(file(), content);

        JsonStatsRepository repository = open();

        repository.recordLoss(Difficulty.EASY);

        assertThat(logger.lines)
                .anyMatch(line -> line.startsWith(
                        "WARNING Statistics were not saved because "
                                + "the existing file uses an unsupported "
                                + "format: " + file()
                ));

        assertThat(file()).hasContent(content);
    }

    @TmsLink("REQ-053")
    @Test
    @DisplayName("Should log an error when statistics cannot be saved")
    @Story("Statistics file management")
    @Description(
            "Verifies that a failed atomic move and subsequent "
                    + "regular move are logged as a save error, "
                    + "that the exception does not propagate "
                    + "to the caller and that temporary files "
                    + "are deleted."
    )
    void failedMoveIsLoggedAndTemporaryFileIsDeleted()
            throws IOException {

        TestFileOperations operations = new TestFileOperations(
                1,
                new IOException("Simulated move failure")
        );

        JsonStatsRepository repository =
                new JsonStatsRepository(file(), logger, operations);

        repository.recordLoss(Difficulty.EASY);

        assertThat(operations.attempts()).isEqualTo(1);
        assertThat(file()).doesNotExist();

        assertThat(logger.lines)
                .contains(
                        "ERROR Cannot save statistics to " + file()
                );

        try (var files = Files.list(dir)) {
            assertThat(files)
                    .noneMatch(path -> path.getFileName().toString()
                            .endsWith(".tmp"));
        }
    }

    @TmsLink("REQ-050")
    @Test
    @DisplayName("Should reject JSON without format version")
    @Story("Statistics data validation")
    @Description(
            "Verifies that a JSON document without the required "
                    + "version field is treated as corrupted data "
                    + "and moved to a backup location."
    )
    void missingVersionIsTreatedAsDamagedFile() throws IOException {

        Files.writeString(file(), """
            {"stats":{}}
            """);

        JsonStatsRepository repository = open();

        assertThat(repository.get(Difficulty.EASY))
                .isEqualTo(DifficultyStats.EMPTY);

        assertThat(backup()).exists();
    }

    @TmsLink("REQ-050")
    @Test
    @DisplayName("Should reject non-integer format version")
    @Story("Statistics data validation")
    @Description(
            "Verifies that a format version containing a string "
                    + "instead of an integer is treated as corrupted "
                    + "data and moved to a backup location."
    )
    void wrongVersionTypeIsTreatedAsDamagedFile() throws IOException {

        Files.writeString(file(), """
            {"version":"1","stats":{}}
            """);

        JsonStatsRepository repository = open();

        assertThat(repository.get(Difficulty.EASY))
                .isEqualTo(DifficultyStats.EMPTY);

        assertThat(backup()).exists();
    }

    @TmsLink("REQ-050")
    @Test
    @DisplayName("Should reject JSON without statistics object")
    @Story("Statistics data validation")
    @Description(
            "Verifies that a JSON document without the required "
                    + "stats object is treated as corrupted data "
                    + "and moved to a backup location."
    )
    void missingStatsIsTreatedAsDamagedFile() throws IOException {

        Files.writeString(file(), """
            {"version":1}
            """);

        JsonStatsRepository repository = open();

        assertThat(repository.get(Difficulty.EASY))
                .isEqualTo(DifficultyStats.EMPTY);

        assertThat(backup()).exists();
    }

    @TmsLink("REQ-050")
    @Test
    @DisplayName("Should reject non-object statistics field")
    @Story("Statistics data validation")
    @Description(
            "Verifies that a stats field containing an array "
                    + "instead of a JSON object is treated as corrupted "
                    + "data and moved to a backup location."
    )
    void nonObjectStatsIsTreatedAsDamagedFile() throws IOException {

        Files.writeString(file(), """
            {"version":1,"stats":[]}
            """);

        JsonStatsRepository repository = open();

        assertThat(repository.get(Difficulty.EASY))
                .isEqualTo(DifficultyStats.EMPTY);

        assertThat(backup()).exists();
    }

    @TmsLink("REQ-050")
    @Test
    @DisplayName("Should reject non-object difficulty entry")
    @Story("Statistics data validation")
    @Description(
            "Verifies that a difficulty entry containing a numeric "
                    + "value instead of a JSON object is treated "
                    + "as corrupted data and moved to a backup location."
    )
    void nonObjectDifficultyEntryIsTreatedAsDamagedFile()
            throws IOException {

        Files.writeString(file(), """
            {"version":1,"stats":{"EASY":42}}
            """);

        JsonStatsRepository repository = open();

        assertThat(repository.get(Difficulty.EASY))
                .isEqualTo(DifficultyStats.EMPTY);

        assertThat(backup()).exists();
    }

    @TmsLink("REQ-051")
    @Test
    @DisplayName("Should accept missing difficulty entries")
    @Story("Statistics data validation")
    @Description(
            "Verifies that missing difficulty entries are treated "
                    + "as empty statistics without marking the file "
                    + "as corrupted or creating a backup."
    )
    void missingDifficultyEntriesMeanEmptyStatistics()
            throws IOException {

        Files.writeString(file(), """
            {
              "version": 1,
              "stats": {
                "EASY": {
                  "wins": 3,
                  "losses": 1,
                  "bestTimeSeconds": 30
                }
              }
            }
            """);

        JsonStatsRepository repository = open();

        assertThat(repository.get(Difficulty.EASY))
                .isEqualTo(new DifficultyStats(
                        3, 1, OptionalInt.of(30)
                ));

        assertThat(repository.get(Difficulty.MEDIUM))
                .isEqualTo(DifficultyStats.EMPTY);

        assertThat(repository.get(Difficulty.HARD))
                .isEqualTo(DifficultyStats.EMPTY);

        assertThat(backup()).doesNotExist();
    }

    @TmsLink("REQ-050")
    @Test
    @DisplayName("Should retry moving corrupted file when backup already exists")
    @Story("Statistics recovery")
    @Description(
            "Verifies that the repository retries moving a corrupted "
                    + "statistics file when the generated backup name "
                    + "already exists and successfully creates "
                    + "a backup using another name."
    )
    void existingBackupNameCausesRetry() throws IOException {

        Files.writeString(file(), "{broken json");

        TestFileOperations operations = new TestFileOperations(
                1,
                new FileAlreadyExistsException("backup")
        );

        JsonStatsRepository repository =
                new JsonStatsRepository(file(), logger, operations);

        assertThat(repository.get(Difficulty.EASY))
                .isEqualTo(DifficultyStats.EMPTY);

        assertThat(operations.attempts()).isEqualTo(2);
        assertThat(file()).doesNotExist();

        try (var files = Files.list(dir)) {
            assertThat(files
                    .filter(path -> path.getFileName().toString()
                            .startsWith("statistics.json.corrupt."))
                    .count())
                    .isEqualTo(1);
        }
    }

    @TmsLink("REQ-050")
    @Test
    @DisplayName("Should log an error when corrupted file cannot be moved")
    @Story("Statistics recovery")
    @Description(
            "Verifies that a failed attempt to move a corrupted "
                    + "statistics file is logged as a warning, "
                    + "does not interrupt repository initialization "
                    + "and leaves the original file in place."
    )
    void failedCorruptFileMoveIsLogged() throws IOException {

        Files.writeString(file(), "{broken json");

        TestFileOperations operations = new TestFileOperations(
                Integer.MAX_VALUE,
                new IOException("Simulated backup failure")
        );

        JsonStatsRepository repository =
                new JsonStatsRepository(file(), logger, operations);

        assertThat(repository.get(Difficulty.EASY))
                .isEqualTo(DifficultyStats.EMPTY);

        assertThat(file()).hasContent("{broken json");

        assertThat(operations.attempts()).isEqualTo(1);

        assertThat(logger.lines)
                .contains(
                        "WARNING Cannot move the damaged file aside: "
                                + file()
                );
    }

    @TmsLink("REQ-050")
    @Test
    @DisplayName("AC-1, AC-2, AC-3: Should recover from broken JSON and preserve backup")
    @Story("Statistics recovery")
    @Description(
            "Verifies that invalid JSON results in empty statistics, "
                    + "the damaged file is moved to a backup location "
                    + "and the repository can subsequently save "
                    + "and restore new statistics."
    )
    void brokenJsonStartsEmptyAndKeepsBackup() throws IOException {

        Files.writeString(file(), "{not json");

        JsonStatsRepository repository = open();

        assertThat(repository.get(Difficulty.EASY))
                .isEqualTo(DifficultyStats.EMPTY);
        assertThat(backup()).hasContent("{not json");
        assertThat(file()).doesNotExist();

        // the repository keeps working and writes a fresh valid file
        repository.recordLoss(Difficulty.EASY);

        assertThat(open()
                .get(Difficulty.EASY).losses()).isEqualTo(1);
    }

    @TmsLink("REQ-050")
    @Test
    @DisplayName("Should treat negative statistics values as corrupted data")
    @Story("Statistics data validation")
    @Description(
            "Verifies that negative win counts are rejected "
                    + "during file loading, resulting in empty "
                    + "statistics and preservation of the damaged file."
    )
    void negativeValuesAreTreatedAsDamagedFile() throws IOException {

        Files.writeString(file(), """
                {"version":1,"stats":{"EASY":
                {"wins":-1,"losses":0,"bestTimeSeconds":null}}}
                """);

        assertThat(open().get(Difficulty.EASY))
                .isEqualTo(DifficultyStats.EMPTY);
        assertThat(backup()).exists();
    }

    @TmsLink("REQ-050")
    @Test
    @DisplayName("Should reject statistics fields with incorrect types")
    @Story("Statistics data validation")
    @Description(
            "Verifies that a statistics field containing a value "
                    + "of an unexpected JSON type causes the file "
                    + "to be treated as corrupted and backed up."
    )
    void wrongFieldTypeIsTreatedAsDamagedFile() throws IOException {

        Files.writeString(file(), """
                {"version":1,"stats":{"EASY":{"wins":"many","losses":0}}}
                """);

        assertThat(open().get(Difficulty.EASY))
                .isEqualTo(DifficultyStats.EMPTY);
        assertThat(backup()).exists();
    }

    @TmsLink("REQ-052")
    @Test
    @DisplayName("Should preserve unsupported future format versions")
    @Story("Statistics file format validation")
    @Description(
            "Verifies that a future JSON format version is preserved "
                    + "without moving the file to corrupted backups."
    )
    void unknownFormatVersionIsPreserved() throws IOException {

        String content = "{\"version\":99,\"stats\":{}}";
        Files.writeString(file(), content);

        open();

        assertThat(file()).hasContent(content);
        assertThat(backup()).doesNotExist();
    }

    @TmsLink("REQ-050")
    @Test
    @DisplayName("Should reject JSON root that is not an object")
    @Story("Statistics data validation")
    @Description(
            "Verifies that a JSON document whose root element "
                    + "is an array instead of an object is treated "
                    + "as a corrupted statistics file."
    )
    void rootThatIsNotAnObjectIsTreatedAsDamagedFile() throws IOException {

        Files.writeString(file(), "[1, 2, 3]");

        open();

        assertThat(backup()).exists();
    }

    @TmsLink("REQ-039")
    @Test
    @DisplayName("Should reject invalid win without writing to file")
    @Story("Statistics data validation")
    @Description(
            "Verifies that attempting to record a win with "
                    + "a negative completion time throws "
                    + "IllegalArgumentException, does not create "
                    + "a statistics file and does not modify statistics."
    )
    void rejectedWinWritesNothing() {

        JsonStatsRepository repository = open();

        assertThatThrownBy(() -> repository.recordWin(Difficulty.EASY, -1))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(file()).doesNotExist();
        assertThat(repository.get(Difficulty.EASY))
                .isEqualTo(DifficultyStats.EMPTY);
    }

    @Test
    @DisplayName("Should support public constructor with default logger")
    @Story("Statistics repository initialization")
    @Description(
            "Verifies that the public repository constructor "
                    + "without an explicit logger correctly saves "
                    + "and restores statistics using its default logger."
    )
    void publicConstructorWorksWithDefaultLogger() {

        new JsonStatsRepository(file()).recordLoss(Difficulty.EASY);

        assertThat(new JsonStatsRepository(file())
                .get(Difficulty.EASY).losses()).isEqualTo(1);
    }

    @TmsLink("REQ-039")
    @Test
    @DisplayName("Should interpret missing best time as no best time")
    @Story("Statistics data validation")
    @Description(
            "Verifies backward-compatible loading of statistics "
                    + "when the bestTimeSeconds field is absent, "
                    + "preserving wins and losses without creating "
                    + "a corrupted file backup."
    )
    void missingBestTimeMeansNoBestTime() throws IOException {

        Files.writeString(file(), """
            {
              "version": 1,
              "stats": {
                "EASY": {
                  "wins": 3,
                  "losses": 1
                }
              }
            }
            """);

        JsonStatsRepository repository = open();

        assertThat(repository.get(Difficulty.EASY))
                .isEqualTo(new DifficultyStats(
                        3, 1, OptionalInt.empty()
                ));

        assertThat(backup()).doesNotExist();
    }

    @TmsLink("REQ-050")
    @Test
    @DisplayName("Should reject statistics entry with missing wins")
    @Story("Statistics data validation")
    @Description(
            "Verifies that a statistics entry without the required "
                    + "wins field is treated as corrupted and "
                    + "moved to the backup location."
    )
    void missingWinsIsTreatedAsDamagedFile() throws IOException {

        Files.writeString(file(), """
            {
              "version": 1,
              "stats": {
                "EASY": {
                  "losses": 1,
                  "bestTimeSeconds": null
                }
              }
            }
            """);

        assertThat(open().get(Difficulty.EASY))
                .isEqualTo(DifficultyStats.EMPTY);

        assertThat(backup()).exists();
    }

    @TmsLink("REQ-050")
    @Test
    @DisplayName("Should reject statistics entry with missing losses")
    @Story("Statistics data validation")
    @Description(
            "Verifies that a statistics entry without the required "
                    + "losses field is treated as corrupted and "
                    + "moved to the backup location."
    )
    void missingLossesIsTreatedAsDamagedFile() throws IOException {

        Files.writeString(file(), """
            {
              "version": 1,
              "stats": {
                "EASY": {
                  "wins": 3,
                  "bestTimeSeconds": 30
                }
              }
            }
            """);

        assertThat(open().get(Difficulty.EASY))
                .isEqualTo(DifficultyStats.EMPTY);

        assertThat(backup()).exists();
    }

    @TmsLink("REQ-050")
    @Test
    @DisplayName("Should reject best time with incorrect JSON type")
    @Story("Statistics data validation")
    @Description(
            "Verifies that a bestTimeSeconds field containing "
                    + "a string instead of a valid numeric value "
                    + "causes the statistics file to be rejected "
                    + "and backed up."
    )
    void wrongBestTimeTypeIsTreatedAsDamagedFile() throws IOException {

        Files.writeString(file(), """
            {
              "version": 1,
              "stats": {
                "EASY": {
                  "wins": 3,
                  "losses": 1,
                  "bestTimeSeconds": "fast"
                }
              }
            }
            """);

        assertThat(open().get(Difficulty.EASY))
                .isEqualTo(DifficultyStats.EMPTY);

        assertThat(backup()).exists();
    }

    @TmsLink("REQ-050")
    @Test
    @DisplayName("Should reject negative best completion time")
    @Story("Statistics data validation")
    @Description(
            "Verifies that a negative bestTimeSeconds value "
                    + "is treated as invalid statistics data "
                    + "and causes the file to be backed up."
    )
    void negativeBestTimeIsTreatedAsDamagedFile() throws IOException {

        Files.writeString(file(), """
            {
              "version": 1,
              "stats": {
                "EASY": {
                  "wins": 3,
                  "losses": 1,
                  "bestTimeSeconds": -10
                }
              }
            }
            """);

        assertThat(open().get(Difficulty.EASY))
                .isEqualTo(DifficultyStats.EMPTY);

        assertThat(backup()).exists();
    }

    @TmsLink("REQ-039")
    @Test
    @DisplayName("Should interpret null best time as no best time")
    @Story("Statistics data validation")
    @Description(
            "Verifies that an explicitly null bestTimeSeconds field "
                    + "is interpreted as no recorded best time, "
                    + "while valid wins and losses are preserved "
                    + "without creating a backup."
    )
    void nullBestTimeMeansNoBestTime() throws IOException {

        Files.writeString(file(), """
            {
              "version": 1,
              "stats": {
                "EASY": {
                  "wins": 2,
                  "losses": 4,
                  "bestTimeSeconds": null
                }
              }
            }
            """);

        assertThat(open().get(Difficulty.EASY))
                .isEqualTo(new DifficultyStats(
                        2, 4, OptionalInt.empty()
                ));

        assertThat(backup()).doesNotExist();
    }

    @TmsLink("REQ-050")
    @Test
    @DisplayName("AC-2: Should preserve previous corrupted file backups")
    @Story("Statistics recovery")
    @Description(
            "Verifies that moving another corrupted statistics file "
                    + "does not overwrite an existing backup."
    )
    void corruptBackupDoesNotOverwritePreviousBackup() throws IOException {

        Path previousBackup = dir.resolve(
                "statistics.json.corrupt.20260101-120000-000"
        );

        Files.writeString(previousBackup, "previous damaged data");
        Files.writeString(file(), "{new broken json");

        open();

        assertThat(previousBackup)
                .hasContent("previous damaged data");

        try (var files = Files.list(dir)) {
            assertThat(files
                    .filter(path -> path.getFileName().toString()
                            .startsWith("statistics.json.corrupt."))
                    .count())
                    .isEqualTo(2);
        }
    }

    @TmsLink("REQ-052")
    @Test
    @DisplayName("AC-1: Should not overwrite unsupported future format")
    @Story("Statistics file format validation")
    @Description(
            "Verifies that recording results does not overwrite "
                    + "a statistics file using an unsupported "
                    + "future format version."
    )
    void unsupportedVersionCannotBeOverwritten() throws IOException {

        String content = """
            {"version":99,"stats":{}}
            """;

        Files.writeString(file(), content);

        JsonStatsRepository repository = open();

        repository.recordLoss(Difficulty.EASY);
        repository.reset();

        assertThat(file()).hasContent(content);
        assertThat(backup()).doesNotExist();
    }

    @TmsLink("REQ-050")
    @Test
    @DisplayName("Should reject best time without recorded wins")
    @Story("Statistics data validation")
    @Description(
            "Verifies that a best completion time with zero wins "
                    + "is rejected as inconsistent statistics."
    )
    void bestTimeWithoutWinsIsTreatedAsDamagedFile() throws IOException {

        Files.writeString(file(), """
            {
              "version": 1,
              "stats": {
                "EASY": {
                  "wins": 0,
                  "losses": 2,
                  "bestTimeSeconds": 30
                }
              }
            }
            """);

        assertThat(open().get(Difficulty.EASY))
                .isEqualTo(DifficultyStats.EMPTY);

        assertThat(backup()).exists();
    }

    @TmsLink("REQ-050")
    @Test
    @DisplayName("Should retry multiple existing backup names")
    @Story("Statistics recovery")
    @Description(
            "Verifies that the repository retries moving a corrupted "
                    + "statistics file when several generated backup "
                    + "names already exist and eventually creates "
                    + "a backup using another available name."
    )
    void multipleExistingBackupNamesCauseRetry() throws IOException {

        Files.writeString(file(), "{broken json");

        TestFileOperations operations = new TestFileOperations(
                3,
                new FileAlreadyExistsException("backup")
        );

        JsonStatsRepository repository =
                new JsonStatsRepository(file(), logger, operations);

        assertThat(repository.get(Difficulty.EASY))
                .isEqualTo(DifficultyStats.EMPTY);

        assertThat(operations.attempts()).isEqualTo(4);
        assertThat(file()).doesNotExist();
    }

    @TmsLink("REQ-050")
    @Test
    @DisplayName("Should use unsuffixed name for first backup")
    @Story("Statistics recovery")
    @Description(
            "Verifies that the first corrupted statistics file backup "
                    + "uses the timestamped base name without an additional "
                    + "numeric suffix when no backup with that name exists."
    )
    void firstBackupUsesBaseName() throws IOException {

        Files.writeString(file(), "{broken json");

        class RecordingOperations implements StatsFileOperations {

            private Path target;

            @Override
            public void move(
                    Path source,
                    Path destination,
                    CopyOption... options
            ) throws IOException {
                target = destination;
                Files.move(source, destination, options);
            }
        }

        RecordingOperations operations = new RecordingOperations();

        new JsonStatsRepository(file(), logger, operations);

        assertThat(operations.target.getFileName().toString())
                .matches("statistics\\.json\\.corrupt\\.\\d{8}-\\d{6}-\\d{3}");
    }
}

