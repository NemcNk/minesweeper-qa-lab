package stats;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Issue;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import model.Difficulty;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Acceptance tests verifying the application's behavior when
 * the statistics JSON file contains partially invalid data.
 * Ensures that invalid statistics entries do not affect
 * valid entries belonging to other difficulty levels.
 */
@Epic("Game")
@Feature("Statistics")
@Story("Acceptance criteria")
@Severity(SeverityLevel.NORMAL)
@Tag("Integration")
class JsonStatsPartialDataAcceptanceTest {

    /** Temporary directory used for test files. */
    @TempDir
    Path dir;

    @TmsLink("REQ-051")
    @Test
    @DisplayName("AC-1, AC-2: an invalid Hard entry leaves the other four levels unchanged")
    void invalidHardEntry() throws IOException {
        Path file = dir.resolve("statistics.json");
        Files.writeString(file, """
                {"version":1,"stats":{
                  "EASY":{"wins":1,"losses":2,"bestTimeSeconds":10},
                  "MEDIUM":{"wins":3,"losses":4,"bestTimeSeconds":20},
                  "HARD":{"wins":"abc","losses":0},
                  "EXPERT":{"wins":5,"losses":6,"bestTimeSeconds":30},
                  "GOD":{"wins":7,"losses":8,"bestTimeSeconds":40}}}
                """);

        JsonStatsRepository repository = new JsonStatsRepository(file);

        assertThat(repository.get(Difficulty.EASY).wins()).isEqualTo(1);
        assertThat(repository.get(Difficulty.MEDIUM).losses()).isEqualTo(4);
        assertThat(repository.get(Difficulty.EXPERT).bestTimeSeconds()).hasValue(30);
        assertThat(repository.get(Difficulty.GOD).wins()).isEqualTo(7);
        assertThat(repository.get(Difficulty.HARD)).isEqualTo(DifficultyStats.EMPTY);
    }

    /** Regression test for BUG-003: a restart without a finished game. */
    @TmsLink("REQ-051")
    @Test
    @Tag("Regression")
    @Issue("BUG-003")
    @DisplayName("AC-1, AC-2: valid levels survive a restart without a finished game")
    void validLevelsSurviveRestart() throws IOException {
        Path file = writePartlyInvalidFile();
        String original = Files.readString(file);

        new JsonStatsRepository(file);
        JsonStatsRepository restarted = new JsonStatsRepository(file);

        assertThat(restarted.get(Difficulty.EASY).losses()).isEqualTo(3);
        assertThat(restarted.get(Difficulty.HARD)).isEqualTo(DifficultyStats.EMPTY);
        assertThat(backups()).hasSize(1);
        assertThat(backups().getFirst()).hasContent(original);
    }

    /** If the backup cannot be made, the only copy must stay untouched. */
    @TmsLink("REQ-051")
    @Test
    @Tag("Regression")
    @Issue("BUG-003")
    @DisplayName("Should keep the original file when the backup cannot be made")
    void failedBackupKeepsOriginalFile() throws IOException {
        Path file = writePartlyInvalidFile();
        String original = Files.readString(file);

        new JsonStatsRepository(
                file,
                System.getLogger("test"),
                (source, target, options) -> {
                    if (target.getFileName().toString().contains(".corrupt.")) {
                        throw new IOException("backup is not possible");
                    }
                    Files.move(source, target, options);
                }
        );

        assertThat(file).hasContent(original);
    }

    /** Writes a file with a valid Easy entry and an invalid Hard entry. */
    private Path writePartlyInvalidFile() throws IOException {
        Path file = dir.resolve("statistics.json");
        Files.writeString(file, """
                {"version":1,"stats":{
                  "EASY":{"wins":0,"losses":3,"bestTimeSeconds":null},
                  "HARD":{"wins":"abc","losses":3,"bestTimeSeconds":null}}}
                """);
        return file;
    }

    /** Returns the backup copies of the damaged file. */
    private List<Path> backups() throws IOException {
        try (Stream<Path> files = Files.list(dir)) {
            return files.filter(path -> path.getFileName().toString()
                    .startsWith("statistics.json.corrupt.")).toList();
        }
    }
}
