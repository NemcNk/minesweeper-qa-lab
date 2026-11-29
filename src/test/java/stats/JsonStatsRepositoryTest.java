package stats;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.nio.file.Files;
import java.nio.file.Path;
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

    @TempDir
    Path dir;

    private final RecordingLogger logger = new RecordingLogger();

    /**
     * Returns the path to the statistics file in the temporary directory.
     *
     * @return statistics file path
     */
    private Path file() {
        return dir.resolve("statistics.json");
    }

    /**
     * Returns the path to the backup of a corrupted statistics file.
     *
     * @return corrupted file backup path
     */
    private Path backup() {
        return dir.resolve("statistics.json.corrupt");
    }

    /**
     * Opens a repository using the temporary statistics file
     * and the recording logger.
     *
     * @return initialized JSON statistics repository
     */
    private JsonStatsRepository open() {
        return new JsonStatsRepository(file(), logger);
    }

    @Test
    @DisplayName("Should return empty statistics when file is missing")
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
    }

    @Test
    @DisplayName("Should restore statistics after repository restart")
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

    @Test
    @DisplayName("Should recover from broken JSON and preserve backup")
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

    @Test
    @DisplayName("Should reject unsupported JSON format versions")
    @Story("Statistics data validation")
    @Description(
            "Verifies that a statistics file with an unsupported "
                    + "format version is treated as corrupted "
                    + "and moved to the backup location."
    )
    void unknownFormatVersionIsTreatedAsDamagedFile() throws IOException {

        Files.writeString(file(), "{\"version\":99,\"stats\":{}}");

        open();

        assertThat(backup()).exists();
    }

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
}

